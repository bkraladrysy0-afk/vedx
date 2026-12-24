package com.videx.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.videx.app.R
import com.videx.app.ui.theme.CinemaCyan
import com.videx.app.ui.theme.CinemaCyanContainer
import com.videx.app.ui.theme.DeepSurface
import com.videx.app.ui.theme.ElevatedSurface
import com.videx.app.ui.theme.HairlineBorder
import com.videx.app.ui.theme.JetBrainsMonoFontFamily
import com.videx.app.ui.theme.ObsidianBg
import com.videx.app.ui.theme.SolarGold
import com.videx.app.ui.theme.SolarGoldContainer
import com.videx.app.ui.theme.TextPrimary
import com.videx.app.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VidexTopBar(
    isPremium: Boolean,
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DeepSurface.copy(alpha = 0.94f),
        tonalElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(listOf(CinemaCyan, Color(0xFF2563EB)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MovieFilter,
                            contentDescription = "Videx",
                            tint = ObsidianBg,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_brand_display),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TierBadge(isPremium = isPremium)
                    IconButton(
                        onClick = onAboutClick,
                        modifier = Modifier.testTag("about_app_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = stringResource(R.string.about_app_title),
                            tint = TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = HairlineBorder, thickness = 0.8.dp)
        }
    }
}

@Composable
fun TierBadge(isPremium: Boolean, modifier: Modifier = Modifier) {
    val bg = if (isPremium) SolarGoldContainer else CinemaCyanContainer
    val fg = if (isPremium) SolarGold else CinemaCyan
    val border = if (isPremium) SolarGold.copy(alpha = 0.55f) else CinemaCyan.copy(alpha = 0.4f)

    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, border),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (isPremium) Icons.Rounded.WorkspacePremium else Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (isPremium) stringResource(R.string.tier_premium) else stringResource(R.string.tier_free),
                style = MaterialTheme.typography.labelMedium,
                color = fg
            )
        }
    }
}

@Composable
fun AnimatedCinemaOrb(
    progressPercent: Int,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "cinema_orb")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_angle"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )

    Box(modifier = modifier.size(190.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(190.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.41f

            // Ambient radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CinemaCyan.copy(alpha = 0.24f),
                        SolarGold.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius * 1.35f * pulse
                ),
                radius = radius * 1.35f * pulse,
                center = center
            )

            // Track ring
            drawCircle(
                color = ElevatedSurface,
                radius = radius,
                center = center,
                style = Stroke(width = 10.dp.toPx())
            )

            // Progress arc
            val sweep = (progressPercent.coerceIn(0, 100) / 100f) * 360f
            drawArc(
                brush = Brush.sweepGradient(listOf(CinemaCyan, SolarGold, CinemaCyan)),
                startAngle = -90f,
                sweepAngle = sweep.coerceAtLeast(18f),
                useCenter = false,
                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
            )

            // Orbiting light spark
            val rad = Math.toRadians(angle.toDouble())
            val sparkPos = Offset(
                x = center.x + (radius * 1.18f * cos(rad)).toFloat(),
                y = center.y + (radius * 1.18f * sin(rad)).toFloat()
            )
            drawCircle(color = SolarGold, radius = 4.dp.toPx(), center = sparkPos)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$progressPercent%",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = TextPrimary
            )
            Text(
                text = "VIDEX ENGINE",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 1.5.sp,
                color = CinemaCyan
            )
        }
    }
}

@Composable
fun ShimmerLiveHeadline(
    text: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "shimmer_text")
    val shift by transition.animateFloat(
        initialValue = -200f,
        targetValue = 700f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    val brush = Brush.linearGradient(
        colors = listOf(TextPrimary, CinemaCyan, SolarGold, TextPrimary),
        start = Offset(shift, 0f),
        end = Offset(shift + 280f, 0f)
    )
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall.copy(brush = brush),
        modifier = modifier
    )
}

@Composable
fun AboutVidexDialog(
    isPremium: Boolean,
    phoneDisplay: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = if (isPremium) SolarGold else CinemaCyan,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "عن تطبيق فيدكس | Videx",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AboutInfoRow("اسم التطبيق", "فيدكس (Videx)")
                AboutInfoRow("المطور", "بكر الإدريسي")
                AboutInfoRow("رقم التفعيل المرجعي", "717183824")
                Text(
                    text = "الصيغ المقبولة: 717183824 أو 967717183824 أو +967717183824",
                    style = MaterialTheme.typography.bodySmall,
                    color = CinemaCyan
                )
                HorizontalDivider(color = HairlineBorder)
                AboutInfoRow("الحساب المسجل", phoneDisplay.ifBlank { "غير مسجل" })
                AboutInfoRow("الباقة الحالية", if (isPremium) "بريميوم (مفعّلة)" else "مجاني")
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("about_dialog_close_button")
            ) {
                Text("حسناً", color = CinemaCyan)
            }
        }
    )
}

@Composable
private fun AboutInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary
        )
    }
}
