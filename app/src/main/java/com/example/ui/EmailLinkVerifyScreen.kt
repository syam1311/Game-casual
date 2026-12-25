package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CardCream
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameGreen
import com.example.ui.theme.GameOrange
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.GameRed
import com.example.ui.theme.GameRedSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RailBg

sealed interface EmailLinkUiState {
    data class Verifying(val email: String) : EmailLinkUiState
    data class NeedsEmail(val link: String, val errorMessage: String? = null) : EmailLinkUiState
    data class Error(val message: String) : EmailLinkUiState
    data class Success(val message: String) : EmailLinkUiState
}

/**
 * Dedicated screen for handling incoming Firebase Email Link Authentication URLs
 * (`isSignInWithEmailLink` + `signInWithEmailLink`).
 */
@Composable
fun EmailLinkVerifyScreen(
    state: EmailLinkUiState,
    defaultEmail: String,
    onConfirmEmailAndVerify: (email: String, link: String) -> Unit,
    onBackToLogin: () -> Unit
) {
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0

    BackHandler(enabled = imeVisible) {
        focusManager.clearFocus()
        keyboardController?.hide()
    }
    BackHandler(enabled = !imeVisible) {
        onBackToLogin()
    }

    GameBackdrop(showEmbers = !imeVisible) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = CardWhite.copy(alpha = 0.96f),
                border = BorderStroke(
                    1.5.dp,
                    Brush.linearGradient(listOf(GameGoldBright.copy(alpha = 0.72f), GameOrange.copy(alpha = 0.6f)))
                ),
                shadowElevation = 20.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .testTag("email_link_verify_screen")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 26.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!imeVisible) {
                        LuxuryLogoCrest(size = 76.dp)
                    }

                    when (state) {
                        is EmailLinkUiState.Verifying -> {
                            CircularProgressIndicator(
                                color = GameGoldBright,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = "Memverifikasi Tautan Email...",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = state.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = GameGoldBright,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }

                        is EmailLinkUiState.NeedsEmail -> {
                            var emailInput by rememberSaveable(defaultEmail) { mutableStateOf(defaultEmail) }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.VerifiedUser, null, tint = GameGoldBright, modifier = Modifier.size(22.dp))
                                Text(
                                    text = "Konfirmasi Email Login",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Text(
                                text = "Masukkan kembali alamat email yang digunakan saat meminta tautan login untuk menyelesaikan verifikasi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it },
                                label = { Text("Alamat Email", style = MaterialTheme.typography.labelSmall) },
                                placeholder = { Text("nama@email.com", color = InkMuted) },
                                leadingIcon = { Icon(Icons.Filled.Email, null, tint = GameOrangeBright, modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                }),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GameOrangeBright,
                                    unfocusedBorderColor = CardStroke,
                                    focusedContainerColor = RailBg.copy(alpha = 0.85f),
                                    unfocusedContainerColor = RailBg.copy(alpha = 0.65f),
                                    focusedTextColor = InkPrimary,
                                    unfocusedTextColor = InkPrimary,
                                    focusedLabelColor = GameGoldBright,
                                    unfocusedLabelColor = InkSecondary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("email_link_confirm_input")
                            )
                            if (!state.errorMessage.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = GameRedSoft,
                                    border = BorderStroke(1.dp, GameRed.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = state.errorMessage,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GameRed,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                            OrangeGradientButton(
                                text = "Verifikasi & Masuk",
                                onClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    onConfirmEmailAndVerify(emailInput, state.link)
                                },
                                icon = Icons.Filled.VerifiedUser,
                                height = 48.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("email_link_confirm_button")
                            )
                            TextButton(onClick = onBackToLogin) {
                                Text("Kembali ke Halaman Login", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            }
                        }

                        is EmailLinkUiState.Error -> {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = GameRed,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "Verifikasi Gagal",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Black
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GameRedSoft,
                                border = BorderStroke(1.dp, GameRed.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GameRed,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            OrangeGradientButton(
                                text = "Kembali ke Login",
                                onClick = onBackToLogin,
                                height = 46.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("email_link_back_button")
                            )
                        }

                        is EmailLinkUiState.Success -> {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = GameGreen,
                                modifier = Modifier.size(42.dp)
                            )
                            Text(
                                text = "Verifikasi Berhasil!",
                                style = MaterialTheme.typography.titleMedium,
                                color = GameGreen,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CardCream,
                                border = BorderStroke(1.dp, CardStroke)
                            ) {
                                Text(
                                    text = "Membuka Arena SYNTAK...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GameGoldBright,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
