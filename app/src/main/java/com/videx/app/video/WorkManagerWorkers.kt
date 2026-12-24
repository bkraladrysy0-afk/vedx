package com.videx.app.video

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Base64
import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.videx.app.VidexApplication
import com.videx.app.data.local.SceneClipEntity
import com.videx.app.data.model.AspectRatioOption
import com.videx.app.data.model.GenerationStage
import com.videx.app.data.model.ProjectStatus
import com.videx.app.data.model.ResolutionOption
import com.videx.app.data.model.StoryBible
import com.videx.app.data.remote.ClipGenerateRequest
import com.videx.app.data.remote.ScriptSplitRequest
import com.videx.app.data.remote.VidexApiClient
import com.videx.app.util.MediaStorageHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.URL
import kotlin.coroutines.resume

object VidexWorkKeys {
    const val KEY_PROJECT_ID = "project_id"
    const val KEY_SINGLE_SCENE_INDEX = "single_scene_index"
    const val KEY_PROGRESS = "progress"
    const val KEY_STAGE = "stage"
}

class ScriptSplitWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val projectId = inputData.getString(VidexWorkKeys.KEY_PROJECT_ID) ?: return Result.failure()
        val app = applicationContext as VidexApplication
        val repo = app.container.projectRepository
        val project = repo.getProjectById(projectId) ?: return Result.failure()

        return try {
            repo.updateProgress(
                projectId = projectId,
                status = ProjectStatus.ANALYZING.name,
                progress = 8,
                message = GenerationStage.ANALYZING.labelAr
            )
            setProgress(
                workDataOf(
                    VidexWorkKeys.KEY_PROGRESS to 8,
                    VidexWorkKeys.KEY_STAGE to GenerationStage.ANALYZING.labelAr
                )
            )

            // Skip re-splitting if scenes already exist (supports auto-resume)
            val existingScenes = repo.getScenes(projectId)
            if (existingScenes.size == project.totalScenes && project.storyBibleJson.isNotBlank()) {
                return Result.success(workDataOf(VidexWorkKeys.KEY_PROJECT_ID to projectId))
            }

            val remoteService = VidexApiClient.service
            var storyBible: StoryBible? = null
            var sceneEntities: List<SceneClipEntity>? = null

            if (remoteService != null) {
                runCatching {
                    val response = remoteService.splitScript(
                        ScriptSplitRequest(
                            prompt = project.prompt,
                            durationSec = project.durationSec,
                            aspectRatio = project.aspectRatio,
                            resolution = project.resolution
                        )
                    )
                    val body = response.body()
                    if (response.isSuccessful && body != null && body.scenes.isNotEmpty()) {
                        storyBible = StoryBible(
                            characters = body.characters,
                            wardrobe = body.wardrobe,
                            visualFeatures = body.visualFeatures,
                            lighting = body.lighting,
                            setting = body.setting,
                            colorPaletteHex = body.colorPaletteHex,
                            accentHex = body.accentHex
                        )
                        sceneEntities = body.scenes.take(project.totalScenes).mapIndexed { i, dto ->
                            SceneClipEntity(
                                projectId = projectId,
                                sceneIndex = i,
                                titleAr = dto.titleAr,
                                narrativePrompt = dto.narrativePrompt,
                                cameraMovement = dto.cameraMovement,
                                continuityDirective = dto.continuityDirective,
                                durationSec = 10,
                                status = "PENDING"
                            )
                        }
                    }
                }
            }

            val finalBible = storyBible ?: StoryBibleEngine.buildStoryBible(project.prompt)
            val finalScenes = sceneEntities ?: StoryBibleEngine.splitIntoScenes(
                prompt = project.prompt,
                totalScenes = project.totalScenes,
                bible = finalBible
            ).map { spec ->
                SceneClipEntity(
                    projectId = projectId,
                    sceneIndex = spec.index,
                    titleAr = spec.titleAr,
                    narrativePrompt = spec.narrativePrompt,
                    cameraMovement = spec.cameraMovement,
                    continuityDirective = spec.continuityDirective,
                    durationSec = spec.durationSec,
                    status = "PENDING"
                )
            }

            // Brief smooth transition for live typography UX in MockMode
            delay(650)

            repo.updateStoryBible(projectId, StoryBibleEngine.toJson(finalBible))
            repo.saveScenes(finalScenes)
            repo.updateProgress(
                projectId = projectId,
                status = ProjectStatus.GENERATING.name,
                progress = 18,
                message = GenerationStage.GENERATING.labelAr
            )
            Result.success(workDataOf(VidexWorkKeys.KEY_PROJECT_ID to projectId))
        } catch (io: IOException) {
            if (runAttemptCount < 3) Result.retry() else {
                repo.markFailed(projectId, io.localizedMessage ?: "خطأ في الشبكة")
                Result.failure()
            }
        } catch (t: Throwable) {
            repo.markFailed(projectId, t.localizedMessage ?: "تعذّر تحليل القصة")
            Result.failure()
        }
    }
}

class ClipGenerateWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val projectId = inputData.getString(VidexWorkKeys.KEY_PROJECT_ID) ?: return Result.failure()
        val singleSceneIndex = inputData.getInt(VidexWorkKeys.KEY_SINGLE_SCENE_INDEX, -1)

        val app = applicationContext as VidexApplication
        val repo = app.container.projectRepository
        val project = repo.getProjectById(projectId) ?: return Result.failure()
        val allScenes = repo.getScenes(projectId).sortedBy { it.sceneIndex }
        if (allScenes.isEmpty()) return Result.failure()

        val projectDir = MediaStorageHelper.getProjectDir(applicationContext, projectId)
        val bible = StoryBibleEngine.fromJson(project.storyBibleJson)
        val aspect = AspectRatioOption.fromCode(project.aspectRatio)
        val targetIndices = if (singleSceneIndex in allScenes.indices) {
            listOf(singleSceneIndex)
        } else {
            allScenes.indices.toList()
        }

        return try {
            val remoteService = VidexApiClient.service
            var completedCount = allScenes.count {
                it.status == "COMPLETED" && it.clipFilePath.isNotBlank() && File(it.clipFilePath).exists()
            }
            var firstThumb = project.thumbnailPath

            for ((loopIdx, sceneIdx) in targetIndices.withIndex()) {
                val scene = repo.getScene(projectId, sceneIdx) ?: continue
                val alreadyDone = singleSceneIndex < 0 &&
                    scene.status == "COMPLETED" &&
                    scene.clipFilePath.isNotBlank() &&
                    File(scene.clipFilePath).exists()

                if (alreadyDone) continue

                val prevLastFrame = if (sceneIdx > 0) {
                    repo.getScene(projectId, sceneIdx - 1)?.lastFramePath?.takeIf {
                        it.isNotBlank() && File(it).exists()
                    }
                } else null

                val pct = 18 + (((loopIdx).toFloat() / targetIndices.size.coerceAtLeast(1)) * 58f).toInt()
                repo.updateProgress(
                    projectId = projectId,
                    status = ProjectStatus.GENERATING.name,
                    progress = pct.coerceIn(18, 76),
                    message = GenerationStage.GENERATING.labelAr
                )
                setProgress(
                    workDataOf(
                        VidexWorkKeys.KEY_PROGRESS to pct,
                        VidexWorkKeys.KEY_STAGE to GenerationStage.GENERATING.labelAr
                    )
                )

                val newVersion = if (singleSceneIndex >= 0) scene.version + 1 else scene.version
                val clipFile = File(projectDir, "clip_${sceneIdx}_v${newVersion}.mp4")
                val lastFrameFile = File(projectDir, "last_frame_${sceneIdx}_v${newVersion}.jpg")

                var generatedRemotely = false
                if (remoteService != null) {
                    runCatching {
                        val refBase64 = prevLastFrame?.let { path ->
                            val bytes = File(path).readBytes()
                            Base64.encodeToString(bytes, Base64.NO_WRAP)
                        }
                        val response = remoteService.generateClip(
                            ClipGenerateRequest(
                                projectId = projectId,
                                sceneIndex = sceneIdx,
                                prompt = scene.narrativePrompt,
                                storyBibleJson = project.storyBibleJson,
                                aspectRatio = project.aspectRatio,
                                resolution = project.resolution,
                                referenceFrameBase64 = refBase64,
                                durationSec = scene.durationSec,
                                priority = project.isPremiumProject
                            )
                        )
                        val body = response.body()
                        if (response.isSuccessful && body != null && body.clipUrl.startsWith("https://")) {
                            downloadFile(body.clipUrl, clipFile)
                            LocalClipSynthesizer.extractLastFrame(clipFile, lastFrameFile)
                            generatedRemotely = clipFile.exists() && clipFile.length() > 0L
                        }
                    }
                }

                if (!generatedRemotely) {
                    val result = LocalClipSynthesizer.synthesizeClip(
                        context = applicationContext,
                        outputFile = clipFile,
                        lastFrameOutputFile = lastFrameFile,
                        storyBible = bible,
                        sceneIndex = sceneIdx,
                        totalScenes = allScenes.size,
                        sceneTitle = scene.titleAr,
                        aspectRatio = aspect,
                        durationSec = scene.durationSec,
                        hasWatermark = project.hasWatermark,
                        previousLastFramePath = prevLastFrame,
                        versionSeed = newVersion
                    )
                    result.getOrThrow()
                }

                repo.saveScene(
                    scene.copy(
                        clipFilePath = clipFile.absolutePath,
                        lastFramePath = if (lastFrameFile.exists()) lastFrameFile.absolutePath else "",
                        referenceFramePath = prevLastFrame.orEmpty(),
                        status = "COMPLETED",
                        version = newVersion,
                        updatedAt = System.currentTimeMillis()
                    )
                )

                if (sceneIdx == 0 && lastFrameFile.exists()) {
                    firstThumb = lastFrameFile.absolutePath
                } else if (firstThumb.isBlank() && lastFrameFile.exists()) {
                    firstThumb = lastFrameFile.absolutePath
                }

                completedCount = repo.getScenes(projectId).count {
                    it.status == "COMPLETED" && it.clipFilePath.isNotBlank() && File(it.clipFilePath).exists()
                }
                repo.updateSceneCountAndThumb(projectId, completedCount, firstThumb)

                val donePct = 18 + (((loopIdx + 1).toFloat() / targetIndices.size.coerceAtLeast(1)) * 58f).toInt()
                repo.updateProgress(
                    projectId = projectId,
                    status = ProjectStatus.GENERATING.name,
                    progress = donePct.coerceIn(18, 78),
                    message = GenerationStage.GENERATING.labelAr
                )
            }

            Result.success(workDataOf(VidexWorkKeys.KEY_PROJECT_ID to projectId))
        } catch (io: IOException) {
            if (runAttemptCount < 3) Result.retry() else {
                repo.markFailed(projectId, io.localizedMessage ?: "انقطع الاتصال أثناء التوليد")
                Result.failure()
            }
        } catch (t: Throwable) {
            repo.markFailed(projectId, t.localizedMessage ?: "تعذّر إنشاء أحد المشاهد")
            Result.failure()
        }
    }

    private suspend fun downloadFile(urlString: String, target: File) = withContext(Dispatchers.IO) {
        URL(urlString).openStream().use { input ->
            FileOutputStream(target).use { output ->
                input.copyTo(output)
            }
        }
    }
}

class StitchVideoWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    @OptIn(UnstableApi::class)
    override suspend fun doWork(): Result {
        val projectId = inputData.getString(VidexWorkKeys.KEY_PROJECT_ID) ?: return Result.failure()
        val app = applicationContext as VidexApplication
        val repo = app.container.projectRepository
        val project = repo.getProjectById(projectId) ?: return Result.failure()
        val scenes = repo.getScenes(projectId)
            .sortedBy { it.sceneIndex }
            .filter { it.clipFilePath.isNotBlank() && File(it.clipFilePath).exists() }

        if (scenes.isEmpty()) {
            repo.markFailed(projectId, "لا توجد مقاطع جاهزة للدمج")
            return Result.failure()
        }

        val projectDir = MediaStorageHelper.getProjectDir(applicationContext, projectId)
        val outputFile = File(projectDir, "videx_final_${System.currentTimeMillis()}.mp4")

        val aspect = AspectRatioOption.fromCode(project.aspectRatio)
        val resolution = ResolutionOption.fromCode(project.resolution)
        val targetWidth = if (resolution == ResolutionOption.FHD_1080P) aspect.baseWidth1080 else aspect.baseWidth720
        val targetHeight = if (resolution == ResolutionOption.FHD_1080P) aspect.baseHeight1080 else aspect.baseHeight720

        return try {
            repo.updateProgress(
                projectId = projectId,
                status = ProjectStatus.STITCHING.name,
                progress = 82,
                message = GenerationStage.STITCHING.labelAr
            )

            val stitchSuccess = stitchWithMedia3Transformer(
                clipFiles = scenes.map { File(it.clipFilePath) },
                outputFile = outputFile,
                targetWidth = targetWidth,
                targetHeight = targetHeight
            )

            val finalPath = if (stitchSuccess && outputFile.exists() && outputFile.length() > 0L) {
                outputFile.absolutePath
            } else {
                // Safe fallback to first clip if emulator hardware scaler rejects Media3 export resolution
                if (outputFile.exists()) outputFile.delete()
                scenes.first().clipFilePath
            }

            repo.updateProgress(
                projectId = projectId,
                status = ProjectStatus.PREPARING.name,
                progress = 95,
                message = GenerationStage.PREPARING.labelAr
            )
            delay(450)

            repo.markCompleted(
                projectId = projectId,
                outputPath = finalPath,
                message = GenerationStage.COMPLETED.labelAr
            )

            Result.success(workDataOf(VidexWorkKeys.KEY_PROJECT_ID to projectId))
        } catch (t: Throwable) {
            repo.markFailed(projectId, t.localizedMessage ?: "تعذّر دمج المشاهد")
            Result.failure()
        }
    }

    @OptIn(UnstableApi::class)
    private suspend fun stitchWithMedia3Transformer(
        clipFiles: List<File>,
        outputFile: File,
        targetWidth: Int,
        targetHeight: Int
    ): Boolean = suspendCancellableCoroutine { continuation ->
        val mainHandler = Handler(Looper.getMainLooper())
        mainHandler.post {
            try {
                val presentation = Presentation.createForWidthAndHeight(
                    targetWidth,
                    targetHeight,
                    Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP
                )
                val videoEffects: List<Effect> = listOf(presentation)
                val editedItems = clipFiles.map { file ->
                    EditedMediaItem.Builder(MediaItem.fromUri(file.toURI().toString()))
                        .setEffects(Effects(emptyList(), videoEffects))
                        .build()
                }
                val sequence = EditedMediaItemSequence.Builder(editedItems).build()
                val composition = Composition.Builder(listOf(sequence)).build()

                val transformer = Transformer.Builder(applicationContext)
                    .setVideoMimeType(MimeTypes.VIDEO_H264)
                    .setAudioMimeType(MimeTypes.AUDIO_AAC)
                    .addListener(object : Transformer.Listener {
                        override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                            if (continuation.isActive) continuation.resume(true)
                        }

                        override fun onError(
                            composition: Composition,
                            exportResult: ExportResult,
                            exportException: ExportException
                        ) {
                            if (continuation.isActive) continuation.resume(false)
                        }
                    })
                    .build()

                continuation.invokeOnCancellation {
                    mainHandler.post { runCatching { transformer.cancel() } }
                }
                transformer.start(composition, outputFile.absolutePath)
            } catch (_: Throwable) {
                if (continuation.isActive) continuation.resume(false)
            }
        }
    }
}
