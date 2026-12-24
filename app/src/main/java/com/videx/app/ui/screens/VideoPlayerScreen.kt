package com.videx.app.ui.screens

import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.videx.app.data.local.SceneClipEntity
import com.videx.app.ui.VidexViewModel
import com.videx.app.ui.theme.CardSurface
import com.videx.app.ui.theme.CinemaCyan
import com.videx.app.ui.theme.ElevatedSurface
import com.videx.app.ui.theme.HairlineBorder
import com.videx.app.ui.theme.JetBrainsMonoFontFamily
import com.videx.app.ui.theme.ObsidianBg
import com.videx.app.ui.theme.SolarGold
import com.videx.app.ui.theme.SolarGoldContainer
import com.videx.app.ui.theme.TextMuted
import com.videx.app.ui.theme.TextPrimary
import com.videx.app.ui.theme.TextSecondary
import com.videx.app.video.StoryBibleEngine
import java.io.File

@Composable
fun VideoPlayerScreen(
    projectId: String,
    isPremium: Boolean,
    viewModel: VidexViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val project by viewModel.observeProject(projectId).collectAsStateWithLifecycle()
    val scenes by viewModel.observeScenes(projectId).collectAsStateWithLifecycle()
    val currentProject = project

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        if (currentProject == null) {
            Text(
                text = "جارٍ تحميل الفيديو...",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                modifier = Modifier.align(Alignment.Center)
            )
            return@Box
        }

        val videoFile = File(currentProject.outputVideoPath)
        val hasVideoFile = videoFile.exists() && videoFile.length() > 0L

        val exoPlayer = remember(currentProject.outputVideoPath) {
            ExoPlayer.Builder(context).build().apply {
                if (hasVideoFile) {
                    setMediaItem(MediaItem.fromUri(Uri.fromFile(videoFile)))
                    repeatMode = Player.REPEAT_MODE_ALL
                    prepare()
                    playWhenReady = true
                }
            }
        }

        DisposableEffect(exoPlayer) {
            onDispose {
                exoPlayer.release()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("player_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = currentProject.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Video Player Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(if (currentProject.aspectRatio == "9:16") 9f / 14f else 16f / 9f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(CardSurface),
                contentAlignment = Alignment.Center
            ) {
                if (hasVideoFile) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = exoPlayer
                                useController = true
                                layoutParams = FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "ملف الفيديو غير متاح حالياً",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                if (currentProject.hasWatermark) {
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Videx",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Export & Share Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.saveVideoToGallery(currentProject) },
                    enabled = hasVideoFile,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaCyan,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("save_to_gallery_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حفظ في الاستوديو", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = { viewModel.shareVideo(currentProject) },
                    enabled = hasVideoFile,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CinemaCyan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("share_video_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = CinemaCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مشاركة", color = CinemaCyan, style = MaterialTheme.typography.labelLarge)
                }
            }

            // Story Bible Continuity Card
            if (currentProject.storyBibleJson.isNotBlank()) {
                val bible = remember(currentProject.storyBibleJson) {
                    StoryBibleEngine.fromJson(currentProject.storyBibleJson)
                }
                Surface(
                    color = CardSurface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "هوية القصة الثابتة (Story Bible)",
                            style = MaterialTheme.typography.titleSmall,
                            color = CinemaCyan
                        )
                        Text(
                            text = "الشخصيات: ${bible.characters}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "الملابس: ${bible.wardrobe}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "الإضاءة: ${bible.lighting}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Single Scene Regeneration List (Premium Feature!)
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "المشاهد المتصلة (${scenes.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        if (!isPremium) {
                            Surface(color = SolarGoldContainer, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "إعادة المشهد: بريميوم",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolarGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    scenes.forEach { scene ->
                        SceneRegenerateRow(
                            scene = scene,
                            isPremium = isPremium,
                            onRegenerate = {
                                viewModel.regenerateSingleScene(projectId, scene.sceneIndex)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SceneRegenerateRow(
    scene: SceneClipEntity,
    isPremium: Boolean,
    onRegenerate: () -> Unit
) {
    Surface(
        color = ElevatedSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = scene.titleAr,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Text(
                    text = "${scene.durationSec}ث • ${scene.cameraMovement} • v${scene.version}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = onRegenerate,
                modifier = Modifier.testTag("regen_scene_${scene.sceneIndex}")
            ) {
                Icon(
                    imageVector = if (isPremium) Icons.Rounded.AutoFixHigh else Icons.Rounded.Lock,
                    contentDescription = "Regenerate scene",
                    tint = if (isPremium) SolarGold else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
