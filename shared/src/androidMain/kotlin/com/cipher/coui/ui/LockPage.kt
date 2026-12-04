package com.cipher.coui.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Surface
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TextFieldMode
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Unlock
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LockPage(
    language: String,
    biometricAvailable: Boolean,
    onVerifyPassword: (String) -> Boolean,
    onUnlocked: () -> Unit,
    onBiometric: () -> Unit,
    autoBiometric: Boolean,
    onAutoBiometricStarted: () -> Unit,
) {
    var password by remember { mutableStateOf(TextFieldValue()) }
    var error by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(autoBiometric, biometricAvailable) {
        if (autoBiometric && biometricAvailable) {
            onAutoBiometricStarted()
            onBiometric()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = COUITheme.colorScheme.backgroundWithCard,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CipherAppIconBadge(modifier = Modifier.size(72.dp))

                Spacer(Modifier.height(18.dp))

                Text(
                    text = s("app", language),
                    style = COUITheme.textStyles.headlineL,
                    color = COUITheme.colorScheme.labelPrimary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = s("unlock_hint", language),
                    style = COUITheme.textStyles.bodyM,
                    color = COUITheme.colorScheme.labelSecondary,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(28.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    insideMargin = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        TextField(
                            value = password,
                            onValueChange = { password = it; error = false },
                            modifier = Modifier.fillMaxWidth(),
                            label = s("master", language),
                            singleLine = true,
                            showPasswordToggle = true,
                            backgroundMode = TextFieldMode.Line,
                        )
                        if (error) {
                            Text(
                                text = s("unlock_error", language),
                                style = COUITheme.textStyles.bodyS,
                                color = COUITheme.colorScheme.error,
                            )
                        }
                        Button(
                            onClick = {
                                if (checking) return@Button
                                checking = true
                                val value = password.text
                                scope.launch {
                                    val valid = withContext(Dispatchers.IO) {
                                        runCatching { onVerifyPassword(value) }.getOrDefault(false)
                                    }
                                    checking = false
                                    if (valid) {
                                        password = TextFieldValue()
                                        onUnlocked()
                                    } else {
                                        error = true
                                    }
                                }
                            },
                            enabled = !checking,
                            modifier = Modifier.fillMaxWidth(),
                            minHeight = 48.dp,
                            colors = ButtonDefaults.buttonColorsPrimary(),
                            pressScaleEnabled = true,
                        ) {
                            Text(s("unlock", language))
                        }

                        if (biometricAvailable) {
                            Button(
                                onClick = onBiometric,
                                modifier = Modifier.fillMaxWidth(),
                                minHeight = 46.dp,
                                colors = ButtonDefaults.buttonColors(),
                                pressScaleEnabled = true,
                            ) {
                                Icon(
                                    COUIIcons.Unlock,
                                    null,
                                    modifier = Modifier.size(18.dp),
                                    tint = COUITheme.colorScheme.labelPrimary,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    s("auth", language),
                                    color = COUITheme.colorScheme.labelPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CipherAppIconBadge(modifier: Modifier = Modifier) {
    val gradient = remember {
        Brush.linearGradient(
            colors = listOf(Color(0xFF0A6CFF), Color(0xFF1B80FF), Color(0xFF3D9BFF)),
        )
    }
    Box(
        modifier = modifier
            .clip(SquircleShape(22.dp, COUIRoundCorner.Large.Weight))
            .background(gradient),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Shackle
            val shackleLeft = w * 0.34f
            val shackleRight = w * 0.66f
            val shackleTop = h * 0.21f
            val shackleBottom = h * 0.44f
            val shacklePath = Path().apply {
                moveTo(shackleLeft, shackleBottom)
                lineTo(shackleLeft, shackleTop + (shackleRight - shackleLeft) * 0.48f)
                cubicTo(
                    shackleLeft, shackleTop,
                    shackleRight, shackleTop,
                    shackleRight, shackleTop + (shackleRight - shackleLeft) * 0.48f,
                )
                lineTo(shackleRight, shackleBottom)
            }
            drawPath(
                path = shacklePath,
                color = Color.White,
                style = Stroke(width = w * 0.068f, cap = StrokeCap.Round),
            )
            // Lock body
            val bodyLeft = w * 0.24f
            val bodyTop = h * 0.42f
            val bodyW = w * 0.52f
            val bodyH = h * 0.36f
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
            )
            // Keyhole
            val holeCx = w * 0.50f
            val holeCy = bodyTop + bodyH * 0.44f
            drawCircle(
                color = Color(0xFF0A6CFF),
                radius = w * 0.052f,
                center = Offset(holeCx, holeCy),
            )
            drawRoundRect(
                color = Color(0xFF0A6CFF),
                topLeft = Offset(holeCx - w * 0.024f, holeCy),
                size = Size(w * 0.048f, bodyH * 0.32f),
                cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
            )
        }
    }
}

@Composable
fun DataRecoveryNotice(language: String, detail: String) {
    val title = when (language) {
        "en" -> "Vault could not be opened"
        "zh-TW" -> "無法讀取本機密碼庫"
        else -> "无法读取本地密码库"
    }
    val body = when (language) {
        "en" -> "The encrypted data was not modified. Do not clear app data or reinstall until the original Android Keystore key is available."
        "zh-TW" -> "加密資料未被修改。請勿清除應用程式資料或解除安裝，直到原 Android Keystore 金鑰恢復可用。"
        else -> "加密数据未被修改。请勿清除应用数据或卸载应用，直到原 Android Keystore 密钥恢复可用。"
    }
    Box(
        Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = PaddingValues(20.dp),
        ) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(title, style = COUITheme.textStyles.headlineM, color = COUITheme.colorScheme.error)
                Text(body)
                if (detail.isNotBlank()) Text(detail, color = COUITheme.colorScheme.labelSecondary, style = COUITheme.textStyles.bodyS)
            }
        }
    }
}
