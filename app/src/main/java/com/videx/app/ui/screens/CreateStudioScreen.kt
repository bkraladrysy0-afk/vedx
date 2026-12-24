package com.videx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CropLandscape
import androidx.compose.material.icons.rounded.CropPortrait
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.videx.app.R
import com.videx.app.data.model.AspectRatioOption
import com.videx.app.data.model.ResolutionOption
import com.videx.app.data.model.VidexPlans
import com.videx.app.ui.StudioFormState
import com.videx.app.ui.theme.CardSurface
import com.videx.app.ui.theme.CinemaCyan
import com.videx.app.ui.theme.CinemaCyanContainer
import com.videx.app.ui.theme.ElevatedSurface
import com.videx.app.ui.theme.HairlineBorder
import com.videx.app.ui.theme.JetBrainsMonoFontFamily
import com.videx.app.ui.theme.ObsidianBg
import com.videx.app.ui.theme.SolarGold
import com.videx.app.ui.theme.SolarGoldContainer
import com.videx.app.ui.theme.TextMuted
import com.videx.app.ui.theme.TextPrimary
import com.videx.app.ui.theme.TextSecondary

private val promptInspirationSamples = listOf(
    "رحّالة بمعطف داكن يعبر مدرجات جبلية وقت الغروب تحت سماء ذهبية",
    "مغامرة بحرية في ساحل سقطرى الفيروزي بين أشجار دم الأخوين",
    "مدينة مستقبلية ممطرة ليلاً تتألق بأضواء النيون السماوية"
)

@Composable
fun CreateStudioScreen(
    formState: StudioFormState,
    isPremium: Boolean,
    isMockMode: Boolean,
    onPromptChange: (String) -> Unit,
    onDurationSelect: (Int) -> Unit,
    onAspectSelect: (AspectRatioOption) -> Unit,
    onResolutionSelect: (ResolutionOption) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleVoiceover: (Boolean) -> Unit,
    onToggleTransitions: (Boolean) -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_videx_hero_1798121201916)
    } else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Atmospheric Hero Banner Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                color = CardSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.5f)
                ) {
                    AsyncImage(
                        model = R.drawable.img_videx_hero_1798121201916,
                        contentDescription = "Videx Studio Banner",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ObsidianBg.copy(alpha = 0.2f),
                                        ObsidianBg.copy(alpha = 0.78f),
                                        ObsidianBg.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isPremium) SolarGoldContainer else CinemaCyanContainer
                            ) {
                                Text(
                                    text = if (isPremium) "دقة 1080p • بدون علامة مائية" else "مجاني • 20–30ث • 720p",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isPremium) SolarGold else CinemaCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (isMockMode) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ElevatedSurface.copy(alpha = 0.88f)
                                ) {
                                    Text(
                                        text = "وضع محلي",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "حوّل فكرتك إلى قصة متصلة",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "ثبات كامل للملامح والإضاءة عبر جميع المشاهد في الخلفية",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Story Prompt Card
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = CinemaCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.story_prompt_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }

                    OutlinedTextField(
                        value = formState.prompt,
                        onValueChange = onPromptChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.story_prompt_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        },
                        minLines = 3,
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CinemaCyan,
                            unfocusedBorderColor = HairlineBorder,
                            cursorColor = CinemaCyan,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_prompt_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        promptInspirationSamples.forEachIndexed { idx, sample ->
                            Surface(
                                onClick = { onPromptChange(sample) },
                                shape = RoundedCornerShape(12.dp),
                                color = ElevatedSurface,
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.testTag("inspiration_chip_$idx")
                            ) {
                                Text(
                                    text = "إلهام ${idx + 1}: ${sample.take(20)}…",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Duration Selector
            SectionCard(title = "مدة الفيديو (10 ثوانٍ لكل مشهد متصل)") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VidexPlans.ALL_DURATIONS.forEach { option ->
                        val locked = option.isPremiumOnly && !isPremium
                        val selected = formState.selectedDurationSec == option.seconds
                        FilterChip(
                            selected = selected,
                            onClick = { onDurationSelect(option.seconds) },
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (locked) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = SolarGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = option.labelAr,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (option.isPremiumOnly) SolarGoldContainer else CinemaCyanContainer,
                                selectedLabelColor = if (option.isPremiumOnly) SolarGold else CinemaCyan,
                                containerColor = ElevatedSurface,
                                labelColor = if (locked) TextMuted else TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = if (locked) SolarGold.copy(alpha = 0.25f) else HairlineBorder,
                                selectedBorderColor = if (option.isPremiumOnly) SolarGold else CinemaCyan
                            ),
                            modifier = Modifier.testTag("duration_chip_${option.seconds}")
                        )
                    }
                }
                Text(
                    text = "عدد المشاهد المتصلة: ${formState.selectedDurationSec / 10} مقاطع",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            // Aspect Ratio & Resolution
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionCard(
                    title = "نسبة الأبعاد",
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AspectRatioOption.entries.forEach { ratio ->
                            val selected = formState.selectedAspectRatio == ratio
                            SelectableOptionRow(
                                label = ratio.labelAr,
                                icon = if (ratio == AspectRatioOption.PORTRAIT)
                                    Icons.Rounded.CropPortrait else Icons.Rounded.CropLandscape,
                                selected = selected,
                                locked = false,
                                onClick = { onAspectSelect(ratio) },
                                tag = "aspect_option_${ratio.code}"
                            )
                        }
                    }
                }

                SectionCard(
                    title = "الدقة",
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ResolutionOption.entries.forEach { res ->
                            val locked = res.isPremiumOnly && !isPremium
                            val selected = formState.selectedResolution == res
                            SelectableOptionRow(
                                label = res.labelAr,
                                icon = Icons.Rounded.HighQuality,
                                selected = selected,
                                locked = locked,
                                onClick = { onResolutionSelect(res) },
                                tag = "resolution_option_${res.code}"
                            )
                        }
                    }
                }
            }

            // Premium Creative Enhancers
            SectionCard(title = "تحسينات بريميوم السينمائية") {
                PremiumToggleRow(
                    icon = Icons.Rounded.MusicNote,
                    title = "موسيقى خلفية سينمائية",
                    checked = isPremium && formState.enableBackgroundMusic,
                    locked = !isPremium,
                    onCheckedChange = onToggleMusic,
                    tag = "toggle_music"
                )
                PremiumToggleRow(
                    icon = Icons.Rounded.RecordVoiceOver,
                    title = "تعليق صوتي ذكي متزامن",
                    checked = isPremium && formState.enableVoiceover,
                    locked = !isPremium,
                    onCheckedChange = onToggleVoiceover,
                    tag = "toggle_voiceover"
                )
                PremiumToggleRow(
                    icon = Icons.Rounded.Tune,
                    title = "انتقالات سلسة بين المشاهد",
                    checked = isPremium && formState.enableSmoothTransitions,
                    locked = !isPremium,
                    onCheckedChange = onToggleTransitions,
                    tag = "toggle_transitions"
                )
            }

            // Primary CTA
            Button(
                onClick = onCreateClick,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CinemaCyan,
                    contentColor = ObsidianBg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("create_video_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MovieCreation,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.create_video_cta),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        color = CardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            content()
        }
    }
}

@Composable
private fun SelectableOptionRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    locked: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    val bg = when {
        selected && !locked -> CinemaCyanContainer
        selected && locked -> SolarGoldContainer
        else -> ElevatedSurface
    }
    val borderColor = when {
        selected -> CinemaCyan
        locked -> SolarGold.copy(alpha = 0.28f)
        else -> HairlineBorder
    }
    val tint = when {
        locked -> SolarGold
        selected -> CinemaCyan
        else -> TextSecondary
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (locked) Icons.Rounded.Lock else icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) TextPrimary else TextSecondary
            )
        }
    }
}

@Composable
private fun PremiumToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    locked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (locked) SolarGoldContainer else CinemaCyanContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (locked) Icons.Rounded.Lock else icon,
                    contentDescription = null,
                    tint = if (locked) SolarGold else CinemaCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (locked) TextSecondary else TextPrimary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBg,
                checkedTrackColor = SolarGold,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = ElevatedSurface
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
