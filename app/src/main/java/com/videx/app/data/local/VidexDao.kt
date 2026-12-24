package com.videx.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VidexDao {
    @Query("SELECT * FROM video_projects ORDER BY updatedAt DESC")
    fun observeAllProjects(): Flow<List<VideoProjectEntity>>

    @Query("SELECT * FROM video_projects WHERE id = :projectId LIMIT 1")
    fun observeProject(projectId: String): Flow<VideoProjectEntity?>

    @Query("SELECT * FROM video_projects WHERE id = :projectId LIMIT 1")
    suspend fun getProjectById(projectId: String): VideoProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: VideoProjectEntity)

    @Query(
        "UPDATE video_projects SET status = :status, progressPercent = :progress, " +
            "stageMessage = :message, updatedAt = :updatedAt WHERE id = :projectId"
    )
    suspend fun updateProgress(
        projectId: String,
        status: String,
        progress: Int,
        message: String,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query(
        "UPDATE video_projects SET storyBibleJson = :storyBibleJson, updatedAt = :updatedAt " +
            "WHERE id = :projectId"
    )
    suspend fun updateStoryBible(
        projectId: String,
        storyBibleJson: String,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query(
        "UPDATE video_projects SET completedScenes = :completedScenes, thumbnailPath = :thumbnailPath, " +
            "updatedAt = :updatedAt WHERE id = :projectId"
    )
    suspend fun updateSceneCountAndThumb(
        projectId: String,
        completedScenes: Int,
        thumbnailPath: String,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query(
        "UPDATE video_projects SET status = :status, progressPercent = 100, " +
            "stageMessage = :message, outputVideoPath = :outputPath, errorMessage = '', " +
            "updatedAt = :updatedAt WHERE id = :projectId"
    )
    suspend fun markCompleted(
        projectId: String,
        outputPath: String,
        status: String = "COMPLETED",
        message: String = "تم تجهيز الفيديو بنجاح",
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query(
        "UPDATE video_projects SET status = 'FAILED', errorMessage = :errorMessage, " +
            "stageMessage = :stageMessage, updatedAt = :updatedAt WHERE id = :projectId"
    )
    suspend fun markFailed(
        projectId: String,
        errorMessage: String,
        stageMessage: String = "تعذّر إكمال الإنشاء، يمكنك إعادة المحاولة",
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM video_projects WHERE id = :projectId")
    suspend fun deleteProjectById(projectId: String)

    @Query("SELECT * FROM scene_clips WHERE projectId = :projectId ORDER BY sceneIndex ASC")
    fun observeScenesForProject(projectId: String): Flow<List<SceneClipEntity>>

    @Query("SELECT * FROM scene_clips WHERE projectId = :projectId ORDER BY sceneIndex ASC")
    suspend fun getScenesForProject(projectId: String): List<SceneClipEntity>

    @Query("SELECT * FROM scene_clips WHERE projectId = :projectId AND sceneIndex = :sceneIndex LIMIT 1")
    suspend fun getScene(projectId: String, sceneIndex: Int): SceneClipEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScenes(scenes: List<SceneClipEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScene(scene: SceneClipEntity)

    @Query("DELETE FROM scene_clips WHERE projectId = :projectId")
    suspend fun deleteScenesForProject(projectId: String)
}
