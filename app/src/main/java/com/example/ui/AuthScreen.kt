package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameGoldSoft
import com.example.ui.theme.GameGreen
import com.example.ui.theme.GameOrange
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.GameRed
import com.example.ui.theme.GameRedSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RailBg

enum class EmailAuthStep {
    ENTER_EMAIL,
    VERIFY_CODE,
    ENTER_NAME
}

/**
 * Priority Email Verification + Random Guest Login Screen.
 * - Left: Raised 3D embossed luxury SYNTAK logo crest ("efek sembul").
 * - Right: Step 1 (Email -> kirim kode/tautan verifikasi), Step 2 (verifikasi), Step 3 (masukkan nama pemain),
 *   plus Option 2: "Login sebagai Tamu" (auto random system name, NO account linking, NO Tournament/MP).
 */
@Composable
fun AuthScreen(
    step: EmailAuthStep,
    pendingEmail: String,
    isLoading: Boolean,
    infoMessage: String?,
    errorMessage: String?,
    emailProviderDisabled: Boolean = false,
    onSendVerification: (String) -> Unit,
    onRetryEmailVerification: (String) -> Unit = onSendVerification,
    onVerifyEmail: (String, String) -> Unit,
    onBackToEmail: () -> Unit,
    onSubmitPlayerName: (String) -> Unit,
    onGoogleSignIn: () -> Unit = {},
    onGuestLogin: () -> Unit
) {
    var emailInput by rememberSaveable(pendingEmail) { mutableStateOf(pendingEmail) }
    var codeInput by rememberSaveable { mutableStateOf("") }
    var nameInput by rememberSaveable { mutableStateOf("") }

    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val imeVisible = imeBottomPx > 0

    // Close keyboard on hardware/gesture Back press while keyboard is open
    BackHandler(enabled = imeVisible) {
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    GameBackdrop(showEmbers = !imeVisible) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(horizontal = if (imeVisible) 18.dp else 24.dp, vertical = if (imeVisible) 6.dp else 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (imeVisible) 560.dp else 880.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (imeVisible) 8.dp else 20.dp, vertical = if (imeVisible) 10.dp else 20.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Clean platinum-shimmer SYNTAK wordmark matching intro & loading screens — HIDDEN while keyboard is up!
                if (!imeVisible) {
                    Column(
                        modifier = Modifier.weight(0.88f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        SyntakWordmark(
                            fontSize = 44.sp,
                            letterSpacing = 10.sp,
                            hairlineWidth = 170.dp
                        )
                    }
                }

                    // Right: Email Verification Flow + Horizontal Equal-Size Action Buttons
                    Column(
                        modifier = Modifier.weight(1.48f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AnimatedContent(
                            targetState = step,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "email_auth_step"
                        ) { currentStep ->
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                when (currentStep) {
                                    EmailAuthStep.ENTER_EMAIL -> {
                                        AuthTitleRow(Icons.Filled.Email, "Login dengan Email")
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
                                            colors = authFieldColors(),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("auth_email_input")
                                        )
                                        if (isLoading) {
                                            CircularProgressIndicator(color = Color(0xFFE2E8F0), modifier = Modifier.size(32.dp))
                                        } else {
                                            // Equal-size horizontal row: Kirim Kode Verifikasi | Login dengan Google
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (emailProviderDisabled) {
                                                    Surface(
                                                        onClick = { onRetryEmailVerification(emailInput) },
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = Color(0xFF1E293B),
                                                        border = BorderStroke(1.dp, GameGoldBright.copy(alpha = 0.65f)),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(48.dp)
                                                            .testTag("auth_retry_email_button")
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.Center,
                                                            modifier = Modifier.padding(horizontal = 8.dp)
                                                        ) {
                                                            Icon(Icons.Filled.MarkEmailRead, null, tint = GameGoldBright, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.size(5.dp))
                                                            Text(
                                                                text = "Coba Kirim Lagi",
                                                                fontSize = 11.5.sp,
                                                                color = GameGoldBright,
                                                                fontWeight = FontWeight.Bold,
                                                                maxLines = 1,
                                                                softWrap = false,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    Surface(
                                                        onClick = { onSendVerification(emailInput) },
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = GameOrange,
                                                        border = BorderStroke(1.dp, GameGoldBright.copy(alpha = 0.6f)),
                                                        shadowElevation = 2.dp,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(48.dp)
                                                            .testTag("auth_send_code_button")
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.Center,
                                                            modifier = Modifier.padding(horizontal = 8.dp)
                                                        ) {
                                                            Icon(Icons.Filled.MarkEmailRead, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.size(5.dp))
                                                            Text(
                                                                text = "Kirim Kode Verifikasi",
                                                                fontSize = 11.5.sp,
                                                                color = Color.White,
                                                                fontWeight = FontWeight.Bold,
                                                                maxLines = 1,
                                                                softWrap = false,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }

                                                GoogleSignInButton(
                                                    text = "Login dengan Google",
                                                    enabled = true,
                                                    onClick = onGoogleSignIn,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("auth_google_signin_button")
                                                )
                                            }
                                        }
                                    }

                                    EmailAuthStep.VERIFY_CODE -> {
                                        AuthTitleRow(Icons.Filled.VerifiedUser, "Verifikasi Email")
                                        Text(
                                            text = "Buka email ($pendingEmail) dan tempel kode/tautan verifikasi yang dikirimkan.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                        OutlinedTextField(
                                            value = codeInput,
                                            onValueChange = { codeInput = it },
                                            label = { Text("Kode / Tautan Verifikasi", style = MaterialTheme.typography.labelSmall) },
                                            placeholder = { Text("Tempel tautan verifikasi...", color = InkMuted) },
                                            leadingIcon = { Icon(Icons.Filled.VerifiedUser, null, tint = GameGoldBright, modifier = Modifier.size(18.dp)) },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                            keyboardActions = KeyboardActions(onDone = {
                                                focusManager.clearFocus()
                                                keyboardController?.hide()
                                            }),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = authFieldColors(),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("auth_code_input")
                                        )
                                        if (isLoading) {
                                            CircularProgressIndicator(color = GameOrangeBright, modifier = Modifier.size(32.dp))
                                        } else {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OrangeGradientButton(
                                                    text = "Verifikasi",
                                                    onClick = { onVerifyEmail(pendingEmail, codeInput) },
                                                    icon = Icons.Filled.VerifiedUser,
                                                    height = 46.dp,
                                                    modifier = Modifier
                                                        .weight(1.2f)
                                                        .testTag("auth_verify_button")
                                                )
                                                Surface(
                                                    onClick = { onSendVerification(pendingEmail) },
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = CardWhite,
                                                    border = BorderStroke(1.dp, CardStroke),
                                                    modifier = Modifier.weight(0.8f).height(46.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text("Kirim Ulang", style = MaterialTheme.typography.labelMedium, color = GameGoldBright, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                        TextButton(onClick = onBackToEmail) {
                                            Text("Ganti Alamat Email", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                        }
                                    }

                                    EmailAuthStep.ENTER_NAME -> {
                                        AuthTitleRow(Icons.Filled.Badge, "Masukkan Nama Pemain")
                                        Text(
                                            text = "Verifikasi berhasil! Pilih nama yang akan tampil di arena SYNTAK.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                        OutlinedTextField(
                                            value = nameInput,
                                            onValueChange = { if (it.length <= 20) nameInput = it },
                                            label = { Text("Nama Pemain", style = MaterialTheme.typography.labelSmall) },
                                            placeholder = { Text("Contoh: GarudaMuda", color = InkMuted) },
                                            leadingIcon = { Icon(Icons.Filled.Badge, null, tint = GameGoldBright, modifier = Modifier.size(18.dp)) },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                            keyboardActions = KeyboardActions(onDone = {
                                                focusManager.clearFocus()
                                                keyboardController?.hide()
                                            }),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = authFieldColors(),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("auth_name_input")
                                        )
                                        if (isLoading) {
                                            CircularProgressIndicator(color = GameOrangeBright, modifier = Modifier.size(32.dp))
                                        } else {
                                            OrangeGradientButton(
                                                text = "Mulai Bermain",
                                                onClick = { onSubmitPlayerName(nameInput) },
                                                icon = Icons.Filled.Badge,
                                                height = 48.dp,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("auth_save_name_button")
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (!infoMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GameGreen.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, GameGreen.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = infoMessage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GameGreen,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GameRedSoft,
                                border = BorderStroke(1.dp, GameRed.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GameRed,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }

                }
            }

            // Guest Login anchored cleanly at bottom-right corner
            if (step != EmailAuthStep.ENTER_NAME && !imeVisible) {
                Surface(
                    onClick = onGuestLogin,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(50),
                    color = CardWhite.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color(0xFF94A3B8).copy(alpha = 0.55f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .minimumInteractiveComponentSize()
                        .height(40.dp)
                        .testTag("guest_login_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonOutline,
                            contentDescription = "Login Tamu",
                            tint = Color(0xFFE2E8F0),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Login Tamu",
                            fontSize = 11.5.sp,
                            color = Color(0xFFE2E8F0),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthTitleRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = GameOrangeBright, modifier = Modifier.size(21.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = InkPrimary,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun GoogleSignInButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFDADCE0)),
        shadowElevation = 2.dp,
        modifier = modifier.height(48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            GoogleGIcon(modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = text,
                fontSize = 11.5.sp,
                color = Color(0xFF1F1F1F),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun GoogleGIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.20f
        val pad = strokeW * 0.55f
        val arcSize = Size(w - pad * 2f, h - pad * 2f)
        val topLeft = Offset(pad, pad)

        // Blue top-right arc + horizontal crossbar
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -10f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 145f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        // Red top arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 215f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        // Blue horizontal bar extending into center
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(w * 0.50f, h * 0.50f),
            end = Offset(w - pad * 0.1f, h * 0.50f),
            strokeWidth = strokeW,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GameOrangeBright,
    unfocusedBorderColor = CardStroke,
    focusedContainerColor = RailBg.copy(alpha = 0.85f),
    unfocusedContainerColor = RailBg.copy(alpha = 0.65f),
    focusedTextColor = InkPrimary,
    unfocusedTextColor = InkPrimary,
    focusedLabelColor = GameGoldBright,
    unfocusedLabelColor = InkSecondary
)
