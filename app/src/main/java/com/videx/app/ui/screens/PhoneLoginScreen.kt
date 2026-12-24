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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.videx.app.R
import com.videx.app.ui.theme.CardSurface
import com.videx.app.ui.theme.CinemaCyan
import com.videx.app.ui.theme.CinemaCyanContainer
import com.videx.app.ui.theme.HairlineBorder
import com.videx.app.ui.theme.JetBrainsMonoFontFamily
import com.videx.app.ui.theme.ObsidianBg
import com.videx.app.ui.theme.RoseError
import com.videx.app.ui.theme.SolarGold
import com.videx.app.ui.theme.TextMuted
import com.videx.app.ui.theme.TextPrimary
import com.videx.app.ui.theme.TextSecondary
import com.videx.app.util.PhoneNormalizer

@Composable
fun PhoneLoginScreen(
    phoneError: String?,
    onClearError: () -> Unit,
    onSubmitPhone: (String) -> Unit
) {
    var rawPhone by remember { mutableStateOf("") }
    val normalizedPreview = remember(rawPhone) { PhoneNormalizer.toE164Yemen(rawPhone) }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_videx_hero_1798121201916)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Atmospheric hero header image
        AsyncImage(
            model = R.drawable.img_videx_hero_1798121201916,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .align(Alignment.TopCenter)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.25f),
                            ObsidianBg.copy(alpha = 0.72f),
                            ObsidianBg
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(64.dp))

            // Brand Mark
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(listOf(CinemaCyan, Color(0xFF1D4ED8)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MovieFilter,
                    contentDescription = "Videx Logo",
                    tint = ObsidianBg,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.app_brand_display),
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.phone_gate_title),
                style = MaterialTheme.typography.titleMedium,
                color = CinemaCyan
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.phone_gate_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(28.dp))

            Surface(
                color = CardSurface.copy(alpha = 0.96f),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.phone_input_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = rawPhone,
                            onValueChange = {
                                rawPhone = it
                                if (phoneError != null) onClearError()
                            },
                            placeholder = {
                                Text(
                                    text = "+967 7XX XXX XXX",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = TextMuted
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneAndroid,
                                    contentDescription = null,
                                    tint = if (normalizedPreview != null) CinemaCyan else TextSecondary
                                )
                            },
                            singleLine = true,
                            isError = phoneError != null,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { onSubmitPhone(rawPhone) }
                            ),
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = TextPrimary
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CinemaCyan,
                                unfocusedBorderColor = HairlineBorder,
                                errorBorderColor = RoseError,
                                cursorColor = CinemaCyan
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_number_input")
                        )
                    }

                    if (normalizedPreview != null) {
                        Surface(
                            color = CinemaCyanContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "صيغة الحساب الموحدة",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CinemaCyan
                                )
                                Text(
                                    text = normalizedPreview,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    if (phoneError != null) {
                        Text(
                            text = phoneError,
                            style = MaterialTheme.typography.bodySmall,
                            color = RoseError
                        )
                    }

                    Button(
                        onClick = { onSubmitPhone(rawPhone) },
                        enabled = rawPhone.isNotBlank(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaCyan,
                            contentColor = ObsidianBg,
                            disabledContainerColor = HairlineBorder,
                            disabledContentColor = TextMuted
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("phone_login_submit_button")
                    ) {
                        Text(
                            text = stringResource(R.string.phone_save_cta),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = SolarGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "يدعم الأرقام العربية والهندية تلقائياً • لا يُسمح بتجاوز هذه الخطوة لضمان ربط اشتراكك واستعادته.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "تطوير: ${stringResource(R.string.developer_name)} • ${stringResource(R.string.app_name)}",
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
        }
    }
}
