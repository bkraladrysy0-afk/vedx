package com.videx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.videx.app.R
import com.videx.app.data.local.VideoProjectEntity
import com.videx.app.data.model.ProjectStatus
import com.videx.app.ui.theme.CardSurface
import com.videx.app.ui.theme.CinemaCyan
import com.videx.app.ui.theme.CinemaCyanContainer
import com.videx.app.ui.theme.ElevatedSurface
import com.videx.app.ui.theme.EmeraldContainer
import com.videx.app.ui.theme.EmeraldSuccess
import com.videx.app.ui.theme.HairlineBorder
import com.videx.app.ui.theme.JetBrainsMonoFontFamily
import com.videx.app.ui.theme.ObsidianBg
import com.videx.app.ui.theme.RoseContainer
import com.videx.app.ui.theme.RoseError
import com.videx.app.ui.theme.SolarGold
import com.videx.app.ui.theme.SolarGoldContainer
import com.videx.app.ui.theme.TextMuted
import com.videx.app.ui.theme.TextPrimary
import com.videx.app.ui.theme.TextSecondary
import java.io.File

@Composable
fun ProjectsLibraryScreen(
    projects: List<VideoProjectEntity>,
    onCreateNew: () -> Unit,
    onOpenPlayer: (VideoProjectEntity) -> Unit,
    onOpenStatus: (VideoProjectEntity) -> Unit,
    onResume: (VideoProjectEntity) -> Unit,
    onShare: (VideoProjectEntity) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        if (projects.isEmpty()) {
            EmptyLibraryView(onCreateNew = onCreateNew)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "مكتبة مشاريعي",
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${projects.size} مشروع محفوظ محلياً",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            onClick = onCreateNew,
                            color = CinemaCyanContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CinemaCyan.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("library_new_project_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = CinemaCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "جديد",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CinemaCyan
                                )
                            }
                        }
                    }
                }

                items(projects, key = { it.id }) { project ->
                    ProjectCard(
                        project = project,
                        onOpen = {
                            if (project.status == ProjectStatus.COMPLETED.name) {
                                onOpenPlayer(project)
                            } else {
                                onOpenStatus(project)
                            }
                        },
                        onResume = { onResume(project) },
                        onShare = { onShare(project) },
                        onDelete = { onDelete(project.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProjectCard(
    project: VideoProjectEntity,
    onOpen: () -> Unit,
    onResume: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val isDone = project.status == ProjectStatus.COMPLETED.name
    val isFailed = project.status == ProjectStatus.FAILED.name
    val thumbModel: Any = if (project.thumbnailPath.isNotBlank() && File(project.thumbnailPath).exists()) {
        File(project.thumbnailPath)
    } else {
        R.drawable.img_scene_preview_1798121201902
    }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_scene_preview_1798121201902)
    } else null

    Surface(
        onClick = onOpen,
        color = CardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, if (isDone) HairlineBorder else CinemaCyan.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("project_card_${project.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 92.dp, height = 72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ElevatedSurface),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = thumbModel,
                        contentDescription = project.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (isDone) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(50))
                                .background(ObsidianBg.copy(alpha = 0.72f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play",
                                tint = CinemaCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusChip(status = project.status)
                        Text(
                            text = "${project.durationSec}s • ${project.resolution} • ${project.aspectRatio}",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }

            if (!isDone && !isFailed) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { (project.progressPercent / 100f).coerceIn(0.05f, 1f) },
                        color = CinemaCyan,
                        trackColor = ElevatedSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Text(
                        text = "${project.stageMessage} (${project.progressPercent}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaCyan
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (project.hasWatermark) "مع علامة Videx" else "بدون علامة مائية",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (project.hasWatermark) TextMuted else SolarGold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isFailed) {
                        IconButton(
                            onClick = onResume,
                            modifier = Modifier.testTag("resume_project_${project.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Resume",
                                tint = SolarGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (isDone) {
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.testTag("share_project_${project.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share",
                                tint = CinemaCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_project_${project.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete",
                            tint = RoseError,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: String) {
    val (label, bg, fg) = when (status) {
        ProjectStatus.COMPLETED.name -> Triple("جاهز", EmeraldContainer, EmeraldSuccess)
        ProjectStatus.FAILED.name -> Triple("متوقف", RoseContainer, RoseError)
        else -> Triple("قيد الإنشاء", SolarGoldContainer, SolarGold)
    }
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun EmptyLibraryView(onCreateNew: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(CinemaCyanContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MovieCreation,
                contentDescription = null,
                tint = CinemaCyan,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "لا توجد مشاريع بعد",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "ابدأ بكتابة فكرة قصتك الأولى وسيقوم فيدكس بتقسيمها ودمج مشاهدها المتصلة في الخلفية.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(22.dp))
        Button(
            onClick = onCreateNew,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CinemaCyan,
                contentColor = ObsidianBg
            ),
            modifier = Modifier
                .height(52.dp)
                .testTag("empty_library_create_button")
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("إنشاء أول فيديو", style = MaterialTheme.typography.titleSmall)
        }
    }
}
