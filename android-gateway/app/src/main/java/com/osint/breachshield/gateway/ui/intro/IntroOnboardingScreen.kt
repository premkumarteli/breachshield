package com.osint.breachshield.gateway.ui.intro

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osint.breachshield.gateway.R
import com.osint.breachshield.gateway.ui.components.AmbientCyberCanvas
import com.osint.breachshield.gateway.ui.components.GlassCard
import com.osint.breachshield.gateway.ui.components.RevolvingWireframeGlobe
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.BreachMotion
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.LocalReducedMotion
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Monochrome Brand Splash Screen:
 * Plays a restrained orbital lock-on sweep (skipped cleanly under reduced-motion settings).
 */
@Composable
fun IntroSplashScreen(
    onFinished: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current
    val progress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    var navigated by remember { mutableStateOf(false) }

    fun complete() {
        if (!navigated) {
            navigated = true
            onFinished()
        }
    }

    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1100, easing = BreachMotion.StandardEasing)
            )
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            delay(220)
        } else {
            delay(380)
        }
        complete()
    }

    AmbientCyberCanvas(
        includeHazeSource = false,
        backdropOverlay = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                RevolvingWireframeGlobe(
                    modifier = Modifier.size(260.dp),
                    showOrbitalRing = true
                )
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { complete() }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(BreachSpacing.xl),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(BreachSpacing.md)
            ) {
                Box(
                    modifier = Modifier.size(132.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sweep = 360f * progress.value
                        drawCircle(
                            color = semantic.hairline,
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                        drawArc(
                            color = semantic.accentCyan,
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Image(
                        painter = painterResource(id = R.drawable.ic_breachshield_logo),
                        contentDescription = "BreachShield emblem",
                        modifier = Modifier
                            .size(72.dp)
                            .graphicsLayer {
                                val s = 0.86f + 0.14f * progress.value
                                scaleX = s
                                scaleY = s
                                alpha = progress.value.coerceIn(0.35f, 1f)
                            },
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = progress.value
                        translationY = (1f - progress.value) * 14f
                    }
                ) {
                    Text(
                        text = "BREACHSHIELD",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 3.2.sp
                    )
                    Spacer(modifier = Modifier.height(BreachSpacing.xs))
                    Text(
                        text = "PRIVACY INTELLIGENCE · SIM RELAY",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Text(
                text = "TAP TO CONTINUE",
                color = MaterialTheme.colorScheme.outline,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = BreachSpacing.md)
            )
        }
    }
}

private data class OnboardingSlide(
    val tag: String,
    val title: String,
    val description: String,
    val icon: AppIconType,
    val accentIsEmerald: Boolean,
    val highlights: List<String>
)

private val Slides = listOf(
    OnboardingSlide(
        tag = "01 / SESSION GOVERNANCE",
        title = "Monitor & Enforce Live Sessions",
        description = "Inspect active verification sessions, terminate anomalous connections immediately, and enforce target blacklists across the platform.",
        icon = AppIconType.Users,
        accentIsEmerald = false,
        highlights = listOf("Live session termination", "Immediate target blacklisting", "Runtime maintenance toggle")
    ),
    OnboardingSlide(
        tag = "02 / HARDWARE SIM RELAY",
        title = "Real Physical GSM OTP Dispatch",
        description = "Turn registered Android devices into low-latency SMS verification nodes with live WebSocket telemetry.",
        icon = AppIconType.SimCard,
        accentIsEmerald = true,
        highlights = listOf("Persistent foreground daemon", "Live delivery audit stream", "Remote PING & queue sync")
    ),
    OnboardingSlide(
        tag = "03 / TRANSPARENT HARDENING",
        title = "Honest Telemetry & Security",
        description = "Unavailable telemetry appears honestly as a dash, biometric locks protect saved admin sessions, and QR pairing connects on Wi-Fi in seconds.",
        icon = AppIconType.ShieldLock,
        accentIsEmerald = false,
        highlights = listOf("Honest inconclusive errors", "SEND_SMS permission gating", "Obsidian & Pearl themes")
    )
)

/**
 * 3-page interactive onboarding walkthrough shown on first launch (and replayable from Hub).
 */
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { Slides.size })
    val scope = rememberCoroutineScope()
    val semantic = LocalSemanticColors.current
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current

    val pulse: Float
    val sweep: Float
    if (reducedMotion) {
        pulse = 1f
        sweep = 35f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "onboardingHero")
        val p by infiniteTransition.animateFloat(
            initialValue = 0.97f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(2400, easing = BreachMotion.StandardEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "heroScale"
        )
        val s by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(16_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "heroOrbit"
        )
        pulse = p
        sweep = s
    }

    AmbientCyberCanvas(showRidgeRelief = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = BreachSpacing.lg, vertical = BreachSpacing.md),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BREACHSHIELD",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    letterSpacing = 2.0.sp
                )
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onComplete()
                    },
                    modifier = Modifier.height(BreachSpacing.minTouchTarget)
                ) {
                    Text(
                        text = "Skip",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                val slide = Slides[page]
                val accent = if (slide.accentIsEmerald) semantic.success else semantic.accentCyan

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = BreachSpacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.size(168.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (page == 0) {
                            RevolvingWireframeGlobe(
                                modifier = Modifier.fillMaxSize(),
                                postureColor = accent,
                                showOrbitalRing = true
                            )
                        } else {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = accent.copy(alpha = 0.14f),
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                                drawArc(
                                    color = accent.copy(alpha = 0.65f),
                                    startAngle = sweep,
                                    sweepAngle = 80f,
                                    useCenter = false,
                                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = accent.copy(alpha = 0.35f),
                                    startAngle = sweep + 180f,
                                    sweepAngle = 60f,
                                    useCenter = false,
                                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .scale(pulse)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.12f))
                                    .border(1.5.dp, accent.copy(alpha = 0.48f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                AppIcon(
                                    icon = slide.icon,
                                    modifier = Modifier.size(40.dp),
                                    tint = accent
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(BreachSpacing.lg))

                    Text(
                        text = slide.tag,
                        color = accent,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(BreachSpacing.xs))
                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(BreachSpacing.sm))
                    Text(
                        text = slide.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(BreachSpacing.lg))

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(BreachRadii.md),
                        padding = PaddingValues(BreachSpacing.md),
                        hasSheen = true
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(BreachSpacing.xs)) {
                            slide.highlights.forEach { bullet ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(BreachSpacing.sm)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(accent.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AppIcon(
                                            icon = AppIconType.Check,
                                            modifier = Modifier.size(12.dp),
                                            tint = accent
                                        )
                                    }
                                    Text(
                                        text = bullet,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(BreachSpacing.md)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(Slides.size) { index ->
                        val active = pagerState.currentPage == index
                        val pillWidth by animateDpAsState(
                            targetValue = if (active) 28.dp else 8.dp,
                            animationSpec = if (reducedMotion) snap() else tween(BreachMotion.FastMs),
                            label = "pagerDotWidth"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(pillWidth)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                )
                        )
                    }
                }

                val isLast = pagerState.currentPage == Slides.lastIndex
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(BreachSpacing.sm)
                ) {
                    if (pagerState.currentPage > 0) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(BreachRadii.md),
                            modifier = Modifier
                                .weight(0.38f)
                                .height(52.dp)
                        ) {
                            Text("Back", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (isLast) {
                                onComplete()
                            } else {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(BreachRadii.md),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        AnimatedContent(
                            targetState = if (isLast) "Enter BreachShield" else "Continue",
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "ctaLabel"
                        ) { label ->
                            Text(
                                text = label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                letterSpacing = 0.4.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
