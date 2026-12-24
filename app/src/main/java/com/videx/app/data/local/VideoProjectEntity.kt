package com.videx.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "video_projects")
data class VideoProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val prompt: String,
    val durationSec: Int,
    val totalScenes: Int,
    val completedScenes: Int = 0,
    val resolution: String,
    val aspectRatio: String,
    val hasWatermark: Boolean,
    val isPremiumProject: Boolean,
    val enableBackgroundMusic: Boolean = false,
    val enableVoiceover: Boolean = false,
    val enableSmoothTransitions: Boolean = false,
    val storyBibleJson: String = "",
    val status: String,
    val progressPercent: Int = 0,
    val stageMessage: String = "جارٍ التحضير...",
    val outputVideoPath: String = "",
    val thumbnailPath: String = "",
    val workChainId: String = "",
    val errorMessage: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "scene_clips",
    foreignKeys = [
        ForeignKey(
            entity = VideoProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId"), Index(value = ["projectId", "sceneIndex"], unique = true)]
)
data class SceneClipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: String,
    val sceneIndex: Int,
    val titleAr: String,
    val narrativePrompt: String,
    val cameraMovement: String,
    val continuityDirective: String,
    val durationSec: Int = 10,
    val clipFilePath: String = "",
    val lastFramePath: String = "",
    val referenceFramePath: String = "",
    val status: String = "PENDING",
    val version: Int = 1,
    val updatedAt: Long = System.currentTimeMillis()
)
