package com.videx.app.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.videx.app.R
import com.videx.app.data.model.AccountState
import com.videx.app.ui.components.TierBadge
import com.videx.app.ui.theme.CardSurface
import com.videx.app.ui.theme.CinemaCyan
import com.videx.app.ui.theme.CinemaCyanContainer
import com.videx.app.ui.theme.ElevatedSurface
import com.videx.app.ui.theme.EmeraldContainer
import com.videx.app.ui.theme.EmeraldSuccess
import com.videx.app.ui.theme.HairlineBorder
import com.videx.app.ui.theme.JetBrainsMonoFontFamily
import com.videx.app.ui.theme.ObsidianBg
import com.videx.app.ui.theme.RoseError
import com.videx.app.ui.theme.SolarGold
import com.videx.app.ui.theme.SolarGoldContainer
import com.videx.app.ui.theme.TextMuted
import com.videx.app.ui.theme.TextPrimary
import com.videx.app.ui.theme.TextSecondary
import com.videx.app.util.PhoneNormalizer

@Composable
fun SettingsPremiumScreen(
    accountState: AccountState,
    hasSmsPermissions: Boolean,
    onRequestSmsPermissions: () -> Unit,
    onScanSmsHistory: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            // Account Header Card
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(
                    1.dp,
                    if (accountState.isPremium) SolarGold.copy(alpha = 0.55f) else HairlineBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhoneAndroid,
                                contentDescription = null,
                                tint = CinemaCyan,
                                modifier = Modifier.size(26.dp)
                            )
                            Column {
                                Text(
                                    text = "الحساب المسجل",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Text(
                                    text = PhoneNormalizer.formatDisplay(accountState.phoneE164),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                        TierBadge(isPremium = accountState.isPremium)
                    }

                    if (accountState.lastSyncStatus.isNotBlank()) {
                        Surface(
                            color = ElevatedSurface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = accountState.lastSyncStatus,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (accountState.isPremium) EmeraldSuccess else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Automatic SMS Activation Card — STRICTLY NO MANUAL INPUT FIELD!
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, CinemaCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sms,
                            contentDescription = null,
                            tint = if (accountState.isPremium) SolarGold else CinemaCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "التفعيل التلقائي عبر رسائل SMS",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    Text(
                        text = if (accountState.isPremium) {
                            "اشتراك البريميوم مفعّل ومحفوظ تلقائياً برقم هاتفك وبنظام النسخ الاحتياطي لاستعادته بعد إعادة التثبيت."
                        } else {
                            "يتم تفعيل باقة بريميوم تلقائياً وفورياً عند وصول رسالة التفعيل من رقم المطور المرجعي (717183824) — بدون أي إدخال يدوي."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Surface(
                        color = if (hasSmsPermissions) EmeraldContainer else SolarGoldContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (hasSmsPermissions) Icons.Rounded.CheckCircle else Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = if (hasSmsPermissions) EmeraldSuccess else SolarGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (hasSmsPermissions) {
                                    "مستقبل رسائل التفعيل نشط ومستعد"
                                } else {
                                    "يلزم إذن SMS لتلقي التفعيل التلقائي واستعادته"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (hasSmsPermissions) EmeraldSuccess else SolarGold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!hasSmsPermissions) {
                            Button(
                                onClick = onRequestSmsPermissions,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CinemaCyan,
                                    contentColor = ObsidianBg
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("grant_sms_permission_button")
                            ) {
                                Text("تفعيل الإذن التلقائي", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        OutlinedButton(
                            onClick = onScanSmsHistory,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("scan_sms_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MarkEmailRead,
                                contentDescription = null,
                                tint = SolarGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "فحص الرسائل السابقة",
                                style = MaterialTheme.typography.labelMedium,
                                color = SolarGold
                            )
                        }
                    }
                }
            }

            // Plan Comparison Card
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = SolarGold
                        )
                        Text(
                            text = "مقارنة الخطط",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    PlanFeatureRow("المدة المتاحة", "20–30 ثانية", "1–2 دقيقة (6–12 مشهد)")
                    PlanFeatureRow("الدقة", "720p قياسية", "1080p عالية")
                    PlanFeatureRow("العلامة المائية", "Videx خفيفة", "بدون علامة مائية")
                    PlanFeatureRow("الأولوية والاستكمال", "عادي", "أولوية + حفظ تلقائي")
                    PlanFeatureRow("تعديل مشهد واحد", "غير متاح", "متاح دون إعادة الكل")
                    PlanFeatureRow("موسيقى وانتقالات", "غير متاح", "متاح بالكامل")
                }
            }

            // Developer & App Info Card (explicitly required below Settings/Premium)
            Surface(
                color = ElevatedSurface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("developer_info_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeveloperMode,
                            contentDescription = null,
                            tint = CinemaCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "معلومات التطبيق والمطور",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }
                    HorizontalDivider(color = HairlineBorder)
                    InfoPairRow("اسم التطبيق", "فيدكس (Videx)")
                    InfoPairRow("المطور", stringResource(R.string.developer_name))
                    InfoPairRow("رقم المطور المرجعي", stringResource(R.string.developer_phone_display))
                    Text(
                        text = "الصيغ المقبولة: ${stringResource(R.string.developer_phone_formats)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            OutlinedButton(
                onClick = onLogout,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RoseError.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("logout_phone_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = RoseError,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("تغيير رقم الهاتف المسجل", color = RoseError)
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun PlanFeatureRow(feature: String, freeValue: String, premiumValue: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = feature,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                modifier = Modifier.weight(1.1f)
            )
            Text(
                text = freeValue,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.weight(0.9f)
            )
            Text(
                text = premiumValue,
                style = MaterialTheme.typography.labelSmall,
                color = SolarGold,
                modifier = Modifier.weight(1.1f)
            )
        }
        HorizontalDivider(color = HairlineBorder.copy(alpha = 0.5f))
    }
}

@Composable
private fun InfoPairRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
    }
}
