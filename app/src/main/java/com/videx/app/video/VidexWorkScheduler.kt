package com.videx.app.video

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

class VidexWorkScheduler(private val context: Context) {

    private val workManager: WorkManager
        get() = WorkManager.getInstance(context)

    fun enqueueFullGeneration(projectId: String, isPriority: Boolean): String {
        val uniqueName = "videx_gen_$projectId"
        val inputData = workDataOf(VidexWorkKeys.KEY_PROJECT_ID to projectId)

        val splitReq = OneTimeWorkRequestBuilder<ScriptSplitWorker>()
            .setInputData(inputData)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .apply {
                if (isPriority) setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            }
            .build()

        val clipReq = OneTimeWorkRequestBuilder<ClipGenerateWorker>()
            .setInputData(inputData)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .build()

        val stitchReq = OneTimeWorkRequestBuilder<StitchVideoWorker>()
            .setInputData(inputData)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .build()

        workManager
            .beginUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, splitReq)
            .then(clipReq)
            .then(stitchReq)
            .enqueue()

        return uniqueName
    }

    fun enqueueRegenerateSingleScene(projectId: String, sceneIndex: Int, isPriority: Boolean): String {
        val uniqueName = "videx_regen_${projectId}_$sceneIndex"
        val clipReq = OneTimeWorkRequestBuilder<ClipGenerateWorker>()
            .setInputData(
                workDataOf(
                    VidexWorkKeys.KEY_PROJECT_ID to projectId,
                    VidexWorkKeys.KEY_SINGLE_SCENE_INDEX to sceneIndex
                )
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .apply {
                if (isPriority) setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            }
            .build()

        val stitchReq = OneTimeWorkRequestBuilder<StitchVideoWorker>()
            .setInputData(workDataOf(VidexWorkKeys.KEY_PROJECT_ID to projectId))
            .build()

        workManager
            .beginUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, clipReq)
            .then(stitchReq)
            .enqueue()

        return uniqueName
    }
}
