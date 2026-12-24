package com.videx.app.data.repository

import com.videx.app.data.local.SceneClipEntity
import com.videx.app.data.local.VidexDao
import com.videx.app.data.local.VideoProjectEntity
import kotlinx.coroutines.flow.Flow
import java.io.File

class ProjectRepository(private val dao: VidexDao) {
    val allProjects: Flow<List<VideoProjectEntity>> = dao.observeAllProjects()

    fun observeProject(projectId: String): Flow<VideoProjectEntity?> =
        dao.observeProject(projectId)

    fun observeScenes(projectId: String): Flow<List<SceneClipEntity>> =
        dao.observeScenesForProject(projectId)

    suspend fun getProjectById(projectId: String): VideoProjectEntity? =
        dao.getProjectById(projectId)

    suspend fun getScenes(projectId: String): List<SceneClipEntity> =
        dao.getScenesForProject(projectId)

    suspend fun getScene(projectId: String, sceneIndex: Int): SceneClipEntity? =
        dao.getScene(projectId, sceneIndex)

    suspend fun createProject(project: VideoProjectEntity) {
        dao.upsertProject(project)
    }

    suspend fun updateProgress(projectId: String, status: String, progress: Int, message: String) {
        dao.updateProgress(projectId, status, progress, message)
    }

    suspend fun updateStoryBible(projectId: String, json: String) {
        dao.updateStoryBible(projectId, json)
    }

    suspend fun saveScenes(scenes: List<SceneClipEntity>) {
        dao.upsertScenes(scenes)
    }

    suspend fun saveScene(scene: SceneClipEntity) {
        dao.upsertScene(scene)
    }

    suspend fun updateSceneCountAndThumb(projectId: String, count: Int, thumbPath: String) {
        dao.updateSceneCountAndThumb(projectId, count, thumbPath)
    }

    suspend fun markCompleted(projectId: String, outputPath: String, message: String) {
        dao.markCompleted(projectId, outputPath = outputPath, message = message)
    }

    suspend fun markFailed(projectId: String, error: String) {
        dao.markFailed(projectId, errorMessage = error)
    }

    suspend fun deleteProject(projectId: String) {
        val project = dao.getProjectById(projectId)
        val scenes = dao.getScenesForProject(projectId)
        scenes.forEach { scene ->
            runCatching { if (scene.clipFilePath.isNotBlank()) File(scene.clipFilePath).delete() }
            runCatching { if (scene.lastFramePath.isNotBlank()) File(scene.lastFramePath).delete() }
        }
        project?.let {
            runCatching { if (it.outputVideoPath.isNotBlank()) File(it.outputVideoPath).delete() }
            runCatching { if (it.thumbnailPath.isNotBlank()) File(it.thumbnailPath).delete() }
        }
        dao.deleteProjectById(projectId)
    }
}
