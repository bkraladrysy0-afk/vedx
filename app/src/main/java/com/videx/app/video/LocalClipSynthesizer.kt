package com.videx.app.video

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import com.videx.app.R
import com.videx.app.data.model.AspectRatioOption
import com.videx.app.data.model.StoryBible
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates real playable H.264 MP4 clips locally for MockMode so the full
 * sequential chain (Last Frame extraction -> Image-to-Video continuity ->
 * Media3 Transformer stitching -> ExoPlayer playback) works smoothly offline.
 */
object LocalClipSynthesizer {

    private const val MIME_AVC = MediaFormat.MIMETYPE_VIDEO_AVC
    private const val FPS = 12
    private const val BITRATE = 1_200_000
    private const val IFRAME_INTERVAL = 2

    suspend fun synthesizeClip(
        context: Context,
        outputFile: File,
        lastFrameOutputFile: File,
        storyBible: StoryBible,
        sceneIndex: Int,
        totalScenes: Int,
        sceneTitle: String,
        aspectRatio: AspectRatioOption,
        durationSec: Int = 10,
        hasWatermark: Boolean = true,
        previousLastFramePath: String? = null,
        versionSeed: Int = 1
    ): Result<Pair<File, File>> = withContext(Dispatchers.Default) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            if (outputFile.exists()) outputFile.delete()

            // Even multiples of 16 keep hardware & software AVC encoders happy on all devices/emulators
            val width = if (aspectRatio == AspectRatioOption.PORTRAIT) 368 else 640
            val height = if (aspectRatio == AspectRatioOption.PORTRAIT) 640 else 368
            val totalFrames = (durationSec * FPS).coerceIn(24, 180)

            val codecInfo = selectAvcEncoder()
                ?: error("لم يتم العثور على مُرمّز فيديو AVC متاح")
            val colorFormat = selectColorFormat(codecInfo)

            val format = MediaFormat.createVideoFormat(MIME_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, colorFormat)
                setInteger(MediaFormat.KEY_BIT_RATE, BITRATE)
                setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, IFRAME_INTERVAL)
            }

            val encoder = MediaCodec.createByCodecName(codecInfo.name)
            val muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var trackIndex = -1
            var muxerStarted = false

            // Load reference last frame from previous clip (or bundled scenic preview for scene 0)
            val baseBackdrop = loadScaledBackdrop(context, previousLastFramePath, width, height)
            val sceneBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(sceneBitmap)
            val pixels = IntArray(width * height)
            val yuvBuffer = ByteArray(width * height * 3 / 2)

            val bgBaseColor = runCatching { Color.parseColor(storyBible.colorPaletteHex) }
                .getOrDefault(Color.parseColor("#0D1526"))
            val accentColor = runCatching { Color.parseColor(storyBible.accentHex) }
                .getOrDefault(Color.parseColor("#00E5FF"))
            val goldColor = Color.parseColor("#FFB020")

            val bufferInfo = MediaCodec.BufferInfo()

            try {
                encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                encoder.start()

                for (frameIdx in 0 until totalFrames) {
                    val progress = frameIdx.toFloat() / (totalFrames - 1).coerceAtLeast(1)
                    drawCinematicFrame(
                        canvas = canvas,
                        width = width,
                        height = height,
                        baseBackdrop = baseBackdrop,
                        bgBaseColor = bgBaseColor,
                        accentColor = accentColor,
                        goldColor = goldColor,
                        sceneIndex = sceneIndex,
                        totalScenes = totalScenes,
                        sceneTitle = sceneTitle,
                        frameProgress = progress,
                        hasWatermark = hasWatermark,
                        versionSeed = versionSeed
                    )

                    sceneBitmap.getPixels(pixels, 0, width, 0, 0, width, height)
                    val isSemiPlanar = (colorFormat == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar)
                    argbToYuv420(pixels, width, height, yuvBuffer, semiPlanar = isSemiPlanar)

                    val inputIdx = encoder.dequeueInputBuffer(10_000)
                    if (inputIdx >= 0) {
                        val inputBuffer = encoder.getInputBuffer(inputIdx)
                        if (inputBuffer != null) {
                            inputBuffer.clear()
                            val copyLen = minOf(yuvBuffer.size, inputBuffer.remaining())
                            inputBuffer.put(yuvBuffer, 0, copyLen)
                            val ptsUs = frameIdx * 1_000_000L / FPS
                            encoder.queueInputBuffer(inputIdx, 0, copyLen, ptsUs, 0)
                        }
                    }

                    drainEncoder(encoder, muxer, bufferInfo, endOfStream = false, onTrackAdded = { idx ->
                        trackIndex = idx
                        muxerStarted = true
                    }, getMuxerStarted = { muxerStarted }, getTrackIndex = { trackIndex })
                }

                // Signal end of stream
                val eosInputIdx = encoder.dequeueInputBuffer(10_000)
                if (eosInputIdx >= 0) {
                    encoder.queueInputBuffer(
                        eosInputIdx,
                        0,
                        0,
                        totalFrames * 1_000_000L / FPS,
                        MediaCodec.BUFFER_FLAG_END_OF_STREAM
                    )
                }
                drainEncoder(encoder, muxer, bufferInfo, endOfStream = true, onTrackAdded = { idx ->
                    trackIndex = idx
                    muxerStarted = true
                }, getMuxerStarted = { muxerStarted }, getTrackIndex = { trackIndex })
            } finally {
                runCatching { encoder.stop() }
                runCatching { encoder.release() }
                if (muxerStarted) {
                    runCatching { muxer.stop() }
                }
                runCatching { muxer.release() }
                baseBackdrop?.recycle()
                sceneBitmap.recycle()
            }

            // Extract real last frame from the produced MP4 (used as reference for next scene!)
            extractLastFrame(outputFile, lastFrameOutputFile)

            Pair(outputFile, lastFrameOutputFile)
        }
    }

    fun extractLastFrame(videoFile: File, outJpeg: File): Boolean {
        outJpeg.parentFile?.mkdirs()
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(videoFile.absolutePath)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 1000L
            val frameUs = (durationMs - 150L).coerceAtLeast(0L) * 1000L
            val bitmap = retriever.getFrameAtTime(frameUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(0L)
            if (bitmap != null) {
                FileOutputStream(outJpeg).use { fos ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 88, fos)
                }
                bitmap.recycle()
                true
            } else {
                false
            }
        } catch (_: Throwable) {
            false
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun loadScaledBackdrop(
        context: Context,
        previousLastFramePath: String?,
        width: Int,
        height: Int
    ): Bitmap? {
        val raw = when {
            !previousLastFramePath.isNullOrBlank() && File(previousLastFramePath).exists() ->
                BitmapFactory.decodeFile(previousLastFramePath)
            else -> BitmapFactory.decodeResource(context.resources, R.drawable.img_scene_preview_1798121201902)
        } ?: return null

        val scaled = Bitmap.createScaledBitmap(raw, width, height, true)
        if (scaled !== raw) raw.recycle()
        return scaled
    }

    private fun drawCinematicFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        baseBackdrop: Bitmap?,
        bgBaseColor: Int,
        accentColor: Int,
        goldColor: Int,
        sceneIndex: Int,
        totalScenes: Int,
        sceneTitle: String,
        frameProgress: Float,
        hasWatermark: Boolean,
        versionSeed: Int
    ) {
        val globalPhase = ((sceneIndex + frameProgress) / totalScenes.coerceAtLeast(1)).coerceIn(0f, 1f)
        val w = width.toFloat()
        val h = height.toFloat()

        // Atmospheric gradient sky shifting subtly over the whole story
        val topColor = blendColor(bgBaseColor, Color.parseColor("#080A0F"), 0.35f + globalPhase * 0.25f)
        val midColor = blendColor(accentColor, bgBaseColor, 0.78f - sin(globalPhase * PI).toFloat() * 0.14f)
        val bottomColor = Color.parseColor("#090C12")

        val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(topColor, midColor, bottomColor),
                floatArrayOf(0f, 0.58f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, skyPaint)

        // Blend scaled backdrop image with gentle Ken Burns zoom/pan for visual continuity
        if (baseBackdrop != null) {
            val zoom = 1.04f + frameProgress * 0.08f
            val panX = (sin((sceneIndex * 1.1 + frameProgress * 1.4 + versionSeed * 0.4)) * w * 0.025).toFloat()
            val panY = (cos((sceneIndex * 0.7 + frameProgress * 1.0)) * h * 0.015).toFloat()
            val dstW = w * zoom
            val dstH = h * zoom
            val left = (w - dstW) / 2f + panX
            val top = (h - dstH) / 2f + panY
            val imgPaint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
                alpha = if (sceneIndex == 0) 190 else 168
            }
            canvas.drawBitmap(baseBackdrop, null, RectF(left, top, left + dstW, top + dstH), imgPaint)
        }

        // Smooth dark vignette overlay for luxury film look
        val vignette = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h,
                intArrayOf(Color.argb(115, 6, 8, 13), Color.argb(45, 6, 8, 13), Color.argb(175, 6, 8, 13)),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, vignette)

        // Glowing sun / light orb moving smoothly across the story arc
        val orbX = w * (0.18f + globalPhase * 0.64f)
        val orbY = h * (0.38f - sin(globalPhase * PI).toFloat() * 0.12f)
        val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = blendColor(goldColor, accentColor, globalPhase * 0.45f)
            alpha = 90
        }
        canvas.drawCircle(orbX, orbY, minOf(w, h) * 0.22f, orbPaint)
        orbPaint.alpha = 180
        canvas.drawCircle(orbX, orbY, minOf(w, h) * 0.055f, orbPaint)

        // Subtle moving film bokeh dust particles
        val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 10) {
            val px = ((i * 97 + frameProgress * 55f + sceneIndex * 31f + versionSeed * 19f) % w)
            val py = h * (0.2f + (i * 0.07f) % 0.62f) + sin(frameProgress * PI * 2 + i).toFloat() * 8f
            particlePaint.color = if (i % 2 == 0) accentColor else goldColor
            particlePaint.alpha = 85 + (i % 3) * 35
            canvas.drawCircle(px, py, 2.5f + (i % 3) * 1.4f, particlePaint)
        }

        // Stylized silhouette ribbon wave at bottom for subtle motion continuity
        val wavePath = Path().apply {
            moveTo(0f, h)
            val baseY = h * 0.80f
            val step = w / 8f
            var x = 0f
            while (x <= w + step) {
                val y = baseY + sin((x / w * PI * 2) + globalPhase * PI * 2 + versionSeed * 0.5).toFloat() * 14f
                lineTo(x, y)
                x += step
            }
            lineTo(w, h)
            close()
        }
        val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(150, 8, 12, 20)
        }
        canvas.drawPath(wavePath, wavePaint)

        // Top subtle progress pill & scene counter
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = minOf(w, h) * 0.046f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
            setShadowLayer(6f, 0f, 2f, Color.BLACK)
        }
        val pillText = "VIDEX • مشهد ${sceneIndex + 1} / $totalScenes"
        canvas.drawText(pillText, w / 2f, h * 0.13f, textPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(225, 225, 238, 250)
            textSize = minOf(w, h) * 0.036f
            textAlign = Paint.Align.CENTER
            setShadowLayer(4f, 0f, 2f, Color.BLACK)
        }
        canvas.drawText(sceneTitle.take(36), w / 2f, h * 0.88f, subPaint)

        // Bottom thin timeline bar
        val barMargin = w * 0.12f
        val barY = h * 0.93f
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(90, 255, 255, 255)
            strokeWidth = 4f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(barMargin, barY, w - barMargin, barY, barPaint)
        barPaint.color = accentColor
        canvas.drawLine(barMargin, barY, barMargin + (w - 2 * barMargin) * globalPhase, barY, barPaint)

        // Subtle watermark for Free tier ONLY
        if (hasWatermark) {
            val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(145, 255, 255, 255)
                textSize = minOf(w, h) * 0.044f
                textAlign = Paint.Align.RIGHT
                isFakeBoldText = true
                setShadowLayer(4f, 0f, 1f, Color.argb(140, 0, 0, 0))
            }
            canvas.drawText("Videx", w - 18f, 34f, wmPaint)
        }
    }

    private fun blendColor(a: Int, b: Int, ratio: Float): Int {
        val t = ratio.coerceIn(0f, 1f)
        val inv = 1f - t
        return Color.rgb(
            (Color.red(a) * inv + Color.red(b) * t).toInt(),
            (Color.green(a) * inv + Color.green(b) * t).toInt(),
            (Color.blue(a) * inv + Color.blue(b) * t).toInt()
        )
    }

    private fun selectAvcEncoder(): MediaCodecInfo? {
        val list = MediaCodecList(MediaCodecList.REGULAR_CODECS)
        val avcEncoders = list.codecInfos.filter { info ->
            info.isEncoder && info.supportedTypes.any { it.equals(MIME_AVC, ignoreCase = true) }
        }
        // Prefer standard software encoder on unpredictable emulators only if no hardware match, else first
        return avcEncoders.firstOrNull { !it.name.contains("c2.android", ignoreCase = true) }
            ?: avcEncoders.firstOrNull()
    }

    private fun selectColorFormat(info: MediaCodecInfo): Int {
        val caps = info.getCapabilitiesForType(MIME_AVC)
        val supported = caps.colorFormats.toSet()
        return when {
            MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar in supported ->
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar
            MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar in supported ->
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar
            else -> MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible
        }
    }

    private fun argbToYuv420(
        argb: IntArray,
        width: Int,
        height: Int,
        yuv: ByteArray,
        semiPlanar: Boolean
    ) {
        val frameSize = width * height
        var yIndex = 0
        var uvIndex = frameSize
        var vIndex = frameSize + frameSize / 4
        var idx = 0

        for (j in 0 until height) {
            for (i in 0 until width) {
                val c = argb[idx++]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF

                val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                yuv[yIndex++] = y.coerceIn(0, 255).toByte()

                if (j % 2 == 0 && i % 2 == 0) {
                    val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                    val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                    if (semiPlanar) {
                        yuv[uvIndex++] = u.coerceIn(0, 255).toByte()
                        yuv[uvIndex++] = v.coerceIn(0, 255).toByte()
                    } else {
                        yuv[uvIndex++] = u.coerceIn(0, 255).toByte()
                        yuv[vIndex++] = v.coerceIn(0, 255).toByte()
                    }
                }
            }
        }
    }

    private fun drainEncoder(
        encoder: MediaCodec,
        muxer: MediaMuxer,
        bufferInfo: MediaCodec.BufferInfo,
        endOfStream: Boolean,
        onTrackAdded: (Int) -> Unit,
        getMuxerStarted: () -> Boolean,
        getTrackIndex: () -> Int
    ) {
        while (true) {
            val outIdx = encoder.dequeueOutputBuffer(bufferInfo, if (endOfStream) 10_000 else 0)
            when {
                outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream) break
                }
                outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    if (!getMuxerStarted()) {
                        val newTrack = muxer.addTrack(encoder.outputFormat)
                        muxer.start()
                        onTrackAdded(newTrack)
                    }
                }
                outIdx >= 0 -> {
                    val encodedData = encoder.getOutputBuffer(outIdx)
                    if (encodedData != null && bufferInfo.size > 0 &&
                        (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 &&
                        getMuxerStarted()
                    ) {
                        encodedData.position(bufferInfo.offset)
                        encodedData.limit(bufferInfo.offset + bufferInfo.size)
                        muxer.writeSampleData(getTrackIndex(), encodedData, bufferInfo)
                    }
                    encoder.releaseOutputBuffer(outIdx, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        break
                    }
                }
            }
        }
    }
}
