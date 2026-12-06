package com.pixelgram.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.auth.AuthController
import com.pixelgram.app.auth.AuthStep
import com.pixelgram.app.auth.AuthUi
import com.pixelgram.app.td.TdClient
import com.pixelgram.app.ui.components.AmbientTopMeshGlow
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.MotionTokens

@Composable
fun AuthScreen(
    ui: AuthUi,
    auth: AuthController,
    td: TdClient
) {
    val extra = LocalPixelColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        AmbientTopMeshGlow(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = extra.dockSurface,
                contentColor = extra.onDockSurface,
                border = BorderStroke(1.dp, extra.pillOutline),
                shadowElevation = 4.dp
            ) {
                Text(
                    text = "pixelGram · TDLib",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = extra.cardSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                AnimatedContent(
                    targetState = ui.step,
                    transitionSpec = {
                        (fadeIn(MotionTokens.effects()) + scaleIn(MotionTokens.spatial(), initialScale = 0.96f))
                            .togetherWith(fadeOut(MotionTokens.effects()) + scaleOut(MotionTokens.spatial(), targetScale = 0.96f))
                    },
                    label = "authStep"
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (step) {
                            AuthStep.Loading -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
                                    Spacer(Modifier.size(14.dp))
                                    Text("Connecting to Telegram...", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                }
                            }

                            AuthStep.Keys -> {
                                var apiIdText by remember { mutableStateOf("") }
                                var apiHashText by remember { mutableStateOf("") }
                                Text("Telegram API Keys", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Enter your API ID and API Hash from my.telegram.org to initialize TDLib.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = apiIdText,
                                    onValueChange = { apiIdText = it.filter(Char::isDigit) },
                                    label = { Text("API ID") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = apiHashText,
                                    onValueChange = { apiHashText = it.trim() },
                                    label = { Text("API Hash") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        val id = apiIdText.toIntOrNull()
                                        if (id != null && apiHashText.isNotBlank()) {
                                            auth.submitKeys(id, apiHashText)
                                        }
                                    },
                                    enabled = !ui.busy && apiIdText.isNotBlank() && apiHashText.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("Continue")
                                }
                            }

                            AuthStep.Phone -> {
                                var phone by remember { mutableStateOf("+") }
                                Text("Sign in to Telegram", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Enter your phone number with country code.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("Phone number") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { auth.submitPhone(phone.trim()) },
                                    enabled = !ui.busy && phone.length >= 5,
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text(if (ui.busy) "Sending..." else "Next")
                                }
                                TextButton(
                                    onClick = { auth.requestQr() },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text("Sign in with QR link")
                                }
                            }

                            is AuthStep.Code -> {
                                var code by remember { mutableStateOf("") }
                                Text("Verification Code", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Sent to ${step.phone} (${step.details})",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = code,
                                    onValueChange = { code = it.filter(Char::isDigit) },
                                    label = { Text("Code") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { auth.submitCode(code.trim()) },
                                    enabled = !ui.busy && code.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text(if (ui.busy) "Verifying..." else "Verify")
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(onClick = { auth.resendCode() }) { Text("Resend code") }
                                    TextButton(onClick = { auth.backToPhone() }) { Text("Edit number") }
                                }
                            }

                            is AuthStep.Password -> {
                                var pwd by remember { mutableStateOf("") }
                                Text("Two-Step Verification", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                                if (step.hint.isNotBlank()) {
                                    Text("Hint: ${step.hint}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                OutlinedTextField(
                                    value = pwd,
                                    onValueChange = { pwd = it },
                                    label = { Text("Cloud password") },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { auth.submitPassword(pwd) },
                                    enabled = !ui.busy && pwd.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text(if (ui.busy) "Unlocking..." else "Sign in")
                                }
                            }

                            is AuthStep.Qr -> {
                                Text("QR Login", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Open Telegram on another device → Settings → Devices → Link Desktop Device, or open this link:",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(extra.elevatedSurface)
                                        .padding(12.dp)
                                ) {
                                    Text(step.link, fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = { auth.backToPhone() },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Use phone number instead")
                                }
                            }

                            is AuthStep.Unsupported -> {
                                Text("Auth Step Unsupported", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                Text(step.reason, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                OutlinedButton(onClick = { auth.backToPhone() }) { Text("Reset") }
                            }

                            AuthStep.Ready -> Unit
                        }

                        if (!ui.error.isNullOrBlank()) {
                            Text(
                                text = ui.error,
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
