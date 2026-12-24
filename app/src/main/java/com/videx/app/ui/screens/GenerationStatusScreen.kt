package com.videx.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.videx.app.data.model.ProjectStatus
import com.videx.app.ui.VidexViewModel
import com.videx.app.ui.components.AnimatedCinemaOrb
import com.videx.app.ui.components.ShimmerLiveHeadline
import com.videx.app.ui.theme.CardSurface
import com.videx.app.ui.theme.CinemaCyan
import com.videx.app.ui.theme.ElevatedSurface
import com.videx.app.ui.theme.EmeraldSuccess
import com.videx.app.ui.theme.HairlineBorder
import com.videx.app.ui.theme.JetBrainsMonoFontFamily
import com.videx.app.ui.theme.ObsidianBg
import com.videx.app.ui.theme.RoseError
import com.videx.app.ui.theme.SolarGold
import com.videx.app.ui.theme.TextPrimary
import com.videx.app.ui.theme.TextSecondary

@Composable
fun GenerationStatusScreen(
    projectId: String,
    viewModel: VidexViewModel,
    onOpenPlayer: (String) -> Unit,
    onBackToLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToLibrary)

    val project by viewModel.observeProject(projectId).collectAsStateWithLifecycle()
    val scenes by viewModel.observeScenes(projectId).collectAsStateWithLifecycle()

    val currentProgress = project?.progressPercent ?: 6
    val animatedProgress by animateFloatAsState(
        targetValue = (currentProgress / 100f).coerceIn(0f, 1f),
        label = "gen_progress"
    )
    val status = project?.status ?: ProjectStatus.ANALYZING.name
    val isCompleted = status == ProjectStatus.COMPLETED.name
    val isFailed = status == ProjectStatus.FAILED.name
    val stagePhrase = project?.stageMessage?.ifBlank { "جارٍ تحليل القصة..." } ?: "جارٍ تحليل القصة..."

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianBg, CardSurface.copy(alpha = 0.6f), ObsidianBg)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Completed",
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(92.dp)
                )
            } else if (isFailed) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = "Failed",
                    tint = RoseError,
                    modifier = Modifier.size(88.dp)
                )
            } else {
                AnimatedCinemaOrb(progressPercent = currentProgress)
            }

            // Live animated typography headline — zero technical clutter!
            AnimatedContent(
                targetState = stagePhrase,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "stage_phrase"
            ) { label ->
                if (!isCompleted && !isFailed) {
                    ShimmerLiveHeadline(text = label)
                } else {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (isCompleted) EmeraldSuccess else RoseError,
                        textAlign = TextAlign.Center
                    )
                }
            }

            project?.title?.let { title ->
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            // Sleek progress bar card
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { if (isCompleted) 1f else animatedProgress },
                        color = when {
                            isCompleted -> EmeraldSuccess
                            isFailed -> RoseError
                            else -> CinemaCyan
                        },
                        trackColor = ElevatedSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val total = project?.totalScenes ?: scenes.size.coerceAtLeast(1)
                        val done = scenes.count { it.status == "COMPLETED" }
                        Text(
                            text = "المشاهد المكتملة: $done / $total",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "${if (isCompleted) 100 else currentProgress}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isCompleted) EmeraldSuccess else CinemaCyan
                        )
                    }

                    // Minimal scene dots indicator
                    if (scenes.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            scenes.forEach { scene ->
                                val dotColor = when (scene.status) {
                                    "COMPLETED" -> if (isCompleted) EmeraldSuccess else SolarGold
                                    else -> ElevatedSurface
                                }
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                            }
                        }
                    }
                }
            }

            if (isFailed && !project?.errorMessage.isNullOrBlank()) {
                Text(
                    text = project?.errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = RoseError,
                    textAlign = TextAlign.Center
                )
            } else if (!isCompleted) {
                Text(
                    text = "تستمر المعالجة تلقائياً في الخلفية حتى لو أغلقت الشاشة، ويمكنك متابعة النتيجة من مكتبة المشاريع.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isCompleted) {
                    Button(
                        onClick = { onOpenPlayer(projectId) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaCyan,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("watch_generated_video_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("مشاهدة الفيديو وتصديره", style = MaterialTheme.typography.titleSmall)
                    }
                } else if (isFailed) {
                    Button(
                        onClick = { project?.let { viewModel.resumeProject(it) } },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SolarGold,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("retry_generation_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("استكمال المحاولة", style = MaterialTheme.typography.titleSmall)
                    }
                }

                OutlinedButton(
                    onClick = onBackToLibrary,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("back_to_library_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VideoLibrary,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("الذهاب إلى مشاريعي", color = TextPrimary)
                }
            }
        }
    }
}
