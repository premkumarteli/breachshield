package com.osint.breachshield.gateway.ui.intro

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osint.breachshield.gateway.R
import com.osint.breachshield.gateway.ui.components.AmbientCyberCanvas
import com.osint.breachshield.gateway.ui.components.GlassCard
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Animated Tactical Brand Splash Screen.
 * Plays a crisp orbital lock-on animation (~1.4s, tap anywhere to advance immediately).
 */
@Composable
fun IntroSplashScreen(
    onFinished: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val haptic = LocalHapticFeedback.current
    val progress = remember { Animatable(0f) }
    var navigated by remember { mutableStateOf(false) }

    fun complete() {
        if (!navigated) {
            navigated = true
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
        )
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        delay(260)
        complete()
    }

    AmbientCyberCanvas(includeHazeSource = false) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { complete() }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier.size(132.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sweep = 360f * progress.value
                        drawCircle(
                            color = semantic.accentCyan.copy(alpha = 0.16f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawArc(
                            color = semantic.accentCyan,
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawCircle(
                            color = semantic.success.copy(alpha = 0.25f * progress.value),
                            radius = size.minDimension * 0.36f,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .graphicsLayer {
                                val s = 0.78f + 0.22f * progress.value
                                scaleX = s
                                scaleY = s
                                alpha = progress.value.coerceIn(0.2f, 1f)
                            }
                            .clip(RoundedCornerShape(22.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_breachshield_logo),
                            contentDescription = "BreachShield emblem",
                            modifier = Modifier.fillMaxSize(),
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = progress.value
                        translationY = (1f - progress.value) * 16f
                    }
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface)) {
                                append("BREACH")
                            }
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                                append("SHIELD")
                            }
                        },
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 2.8.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "OSINT INTELLIGENCE · SIM RELAY GATEWAY",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.2.sp
                    )
                }
            }

            Text(
                text = "TAP TO CONTINUE",
                color = MaterialTheme.colorScheme.outline,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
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
        tag = "01 / BREACH INTELLIGENCE",
        title = "Verify Exposure Without Guesswork",
        description = "Check email addresses and phone numbers against queried breach repositories with OTP ownership verification.",
        icon = AppIconType.ShieldCheck,
        accentIsEmerald = false,
        highlights = listOf("Hash-prefix privacy lookup", "OTP ownership gate", "Source-backed findings")
    ),
    OnboardingSlide(
        tag = "02 / HARDWARE SIM RELAY",
        title = "Real Physical GSM OTP Dispatch",
        description = "Turn registered Android devices into low-latency SMS verification nodes with live WebSocket telemetry.",
        icon = AppIconType.SimCard,
        accentIsEmerald = true,
        highlights = listOf("Persistent foreground daemon", "Live delivery audit stream", "Admin remote diagnostics")
    ),
    OnboardingSlide(
        tag = "03 / ZERO FABRICATION",
        title = "Transparent Posture & Hardening",
        description = "Unavailable telemetry appears honestly as a dash, failed lookups never claim false safety, and release builds enforce HTTPS.",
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
    val haptic = LocalHapticFeedback.current

    val infiniteTransition = rememberInfiniteTransition(label = "onboardingHero")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroScale"
    )
    val sweep by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "heroOrbit"
    )

    AmbientCyberCanvas(includeHazeSource = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface)) { append("BREACH") }
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) { append("SHIELD") }
                    },
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    letterSpacing = 1.4.sp
                )
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onComplete()
                    }
                ) {
                    Text(
                        text = "Skip",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Pager Content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                val slide = Slides[page]
                val accent = if (slide.accentIsEmerald) semantic.success else semantic.accentCyan

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Animated Vector Hero Crest
                    Box(
                        modifier = Modifier.size(164.dp),
                        contentAlignment = Alignment.Center
                    ) {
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
                                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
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

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = slide.tag,
                        color = accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = slide.title,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 30.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = slide.description,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 21.sp
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        padding = PaddingValues(14.dp),
                        hasSheen = false
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            slide.highlights.forEach { bullet ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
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
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Controls: Indicators + Primary CTA
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(Slides.size) { index ->
                        val active = pagerState.currentPage == index
                        val pillWidth by animateDpAsState(
                            targetValue = if (active) 28.dp else 8.dp,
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(0.38f)
                                .height(52.dp)
                        ) {
                            Text("Back", fontWeight = FontWeight.SemiBold)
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
                        shape = RoundedCornerShape(14.dp),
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
