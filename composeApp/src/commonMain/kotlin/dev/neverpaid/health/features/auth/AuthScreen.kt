package dev.neverpaid.health.features.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.neverpaid.health.core.designsystem.BorderLilac
import dev.neverpaid.health.core.designsystem.CrimsonInk
import dev.neverpaid.health.core.designsystem.CrimsonSubtle
import dev.neverpaid.health.core.designsystem.CtaBg
import dev.neverpaid.health.core.designsystem.CtaFg
import dev.neverpaid.health.core.designsystem.DarkBackground
import dev.neverpaid.health.core.designsystem.DarkSurface
import dev.neverpaid.health.core.designsystem.DudaBrandLogo
import dev.neverpaid.health.core.designsystem.GoogleBrandBlue
import dev.neverpaid.health.core.designsystem.GoogleBrandGreen
import dev.neverpaid.health.core.designsystem.GoogleBrandRed
import dev.neverpaid.health.core.designsystem.GoogleBrandYellow
import dev.neverpaid.health.core.designsystem.GymCard
import dev.neverpaid.health.core.designsystem.GymOutlineButton
import dev.neverpaid.health.core.designsystem.GymPrimaryButton
import dev.neverpaid.health.core.designsystem.GymTextField
import dev.neverpaid.health.core.designsystem.InkWhite
import dev.neverpaid.health.core.designsystem.RoyalWell
import dev.neverpaid.health.core.designsystem.SurfaceWhite
import dev.neverpaid.health.core.designsystem.TextMuted
import dev.neverpaid.health.core.designsystem.TextPrimary
import dev.neverpaid.health.core.designsystem.TextSecondary
import dev.neverpaid.health.core.designsystem.VioletInk
import dev.neverpaid.health.core.i18n.getDudaStrings
import dev.neverpaid.health.core.mvi.CollectEffect
import dev.neverpaid.health.core.platform.PlatformBridge
import dev.neverpaid.health.core.platform.rememberNativeGoogleAuthLauncher

@Composable
fun GoogleLogoIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = w * 0.18f

        drawLine(
            color = GoogleBrandBlue,
            start = Offset(cx, cy),
            end = Offset(w, cy),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )

        val strokeStyle = Stroke(width = stroke)
        val arcRect = Rect(stroke / 2f, stroke / 2f, w - stroke / 2f, h - stroke / 2f)

        drawArc(
            color = GoogleBrandRed,
            startAngle = 205f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = arcRect.topLeft,
            size = arcRect.size,
            style = strokeStyle
        )
        drawArc(
            color = GoogleBrandYellow,
            startAngle = 125f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = arcRect.topLeft,
            size = arcRect.size,
            style = strokeStyle
        )
        drawArc(
            color = GoogleBrandGreen,
            startAngle = 40f,
            sweepAngle = 85f,
            useCenter = false,
            topLeft = arcRect.topLeft,
            size = arcRect.size,
            style = strokeStyle
        )
        drawArc(
            color = GoogleBrandBlue,
            startAngle = 315f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = arcRect.topLeft,
            size = arcRect.size,
            style = strokeStyle
        )
    }
}

@Composable
fun AuthRoute(
    viewModel: AuthViewModel,
    onNavigateToHome: () -> Unit,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            AuthUiEffect.NavigateToHome -> onNavigateToHome()
            is AuthUiEffect.ShowToast -> PlatformBridge.showToast(effect.message)
        }
    }

    val googleAuthLauncher = rememberNativeGoogleAuthLauncher(
        onSuccess = { idToken ->
            viewModel.onAction(AuthUiAction.OnGoogleTokenCaptured(idToken))
        },
        onError = { error ->
            viewModel.onAction(AuthUiAction.OnGoogleAuthError(error))
        }
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground
    ) { innerPadding ->
        AuthScreen(
            state = state,
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onNavigateBack = onNavigateBack,
            onAction = viewModel::onAction,
            onTriggerGoogleSignIn = { googleAuthLauncher.signIn() },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun AuthScreen(
    state: AuthUiState,
    onAction: (AuthUiAction) -> Unit,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onNavigateBack: (() -> Unit)? = null,
    onTriggerGoogleSignIn: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val clipboardManager = LocalClipboardManager.current
    val lang = state.selectedLanguage.lowercase()
    val strings = remember(lang) { getDudaStrings(lang) }
    var showTokenSection by remember { mutableStateOf(state.tokenInput.isNotBlank()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Compact 320dp-safe top bar: Back (optional) + Brand + compact language pills + theme toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (onNavigateBack != null) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceWhite)
                            .border(1.dp, BorderLilac, RoundedCornerShape(10.dp))
                            .clickable(onClick = onNavigateBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.back,
                            tint = TextPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                DudaBrandLogo(compact = true)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceWhite)
                        .border(1.dp, BorderLilac, RoundedCornerShape(10.dp))
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf("ru" to "RU", "uz" to "UZ", "en" to "EN").forEach { (code, label) ->
                        val selected = lang == code
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) CtaBg else SurfaceWhite)
                                .clickable { onAction(AuthUiAction.OnSelectLanguage(code)) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) CtaFg else TextSecondary
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceWhite)
                        .border(1.dp, BorderLilac, RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleTheme),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = strings.profileThemeLabel,
                        tint = TextPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Clean Obsidian / Paper Typography Hero (no dark block in Light Mode!)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = strings.appName,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = VioletInk
            )
            Text(
                text = strings.authHeroHeadline,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 35.sp,
                letterSpacing = (-0.9).sp,
                color = TextPrimary
            )
            Text(
                text = strings.authHeroSubtext,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = TextSecondary
            )
        }

        // Primary CTAs: Google Sign-In + Guest Mode
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                onClick = onTriggerGoogleSignIn,
                enabled = !state.isLoading,
                shape = RoundedCornerShape(14.dp),
                color = CtaBg,
                contentColor = CtaFg,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            color = CtaFg,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(InkWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            GoogleLogoIcon(modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.authContinueGoogle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = CtaFg
                    )
                }
            }

            GymOutlineButton(
                text = strings.authContinueGuest,
                enabled = !state.isLoading,
                fillWidth = true,
                onClick = { onAction(AuthUiAction.OnContinueAsGuest) }
            )
        }

        if (state.errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CrimsonSubtle)
                    .padding(14.dp)
            ) {
                Text(
                    text = state.errorMessage,
                    color = CrimsonInk,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 18.sp
                )
            }
        }

        // Collapsible fallback: Browser / Token sign-in
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showTokenSection = !showTokenSection }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Key,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = strings.authOtherOptions,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
            }

            AnimatedVisibility(visible = showTokenSection) {
                GymCard(
                    modifier = Modifier.padding(top = 8.dp),
                    backgroundColor = DarkSurface
                ) {
                    GymTextField(
                        value = state.tokenInput,
                        onValueChange = { onAction(AuthUiAction.OnTokenInputChanged(it)) },
                        placeholder = strings.authPasteTokenHint,
                        singleLine = true,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    val clip = clipboardManager.getText()?.text.orEmpty()
                                    if (clip.isNotBlank()) {
                                        onAction(AuthUiAction.OnPasteTokenFromClipboard(clip))
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentPaste,
                                    contentDescription = strings.authPasteTokenHint,
                                    tint = VioletInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GymPrimaryButton(
                            text = strings.authSignInToken,
                            enabled = !state.isLoading,
                            modifier = Modifier.weight(1f),
                            onClick = { onAction(AuthUiAction.OnSubmitTokenClick) }
                        )
                        GymOutlineButton(
                            text = strings.authSignInBrowser,
                            enabled = !state.isLoading,
                            modifier = Modifier.weight(1f),
                            onClick = { onAction(AuthUiAction.OnOpenBrowserLogin) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
