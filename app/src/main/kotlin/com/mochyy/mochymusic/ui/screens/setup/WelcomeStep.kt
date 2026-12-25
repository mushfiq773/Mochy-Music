// Fiqo Music welcome screen: sleek obsidian hero emblem, pulsing sound rings, and clean typography

package com.mochyy.mochymusic.ui.screens.setup

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mochyy.mochymusic.LocalAppContentObscured
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.ui.component.damageBoundary
import com.mochyy.mochymusic.ui.screens.setup.onboarding.OnbTitleTracking
import com.mochyy.mochymusic.ui.screens.setup.welcome.WelcomeColors
import com.mochyy.mochymusic.ui.screens.setup.welcome.WelcomeDots
import com.mochyy.mochymusic.ui.theme.CircleShape
import com.mochyy.mochymusic.ui.theme.RoundedCornerShape
import com.mochyy.mochymusic.ui.utils.AppMotion
import com.mochyy.mochymusic.ui.utils.HighRefreshWhile
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.min
import kotlin.math.sin

private val AccentCyan = Color(0xFF6EE7F9)
private val AccentSilver = Color(0xFFB8C7D9)

@Composable
fun WelcomeStep(isHiding: Boolean, onNext: () -> Unit) {
    val clock = rememberWelcomeClock()
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
    val leave by animateFloatAsState(
        targetValue = if (isHiding) 1f else 0f,
        animationSpec = tween(380, easing = FastOutSlowInEasing),
        label = "welcomeLeave",
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF060910),
                    0.48f to Color(0xFF0C1626),
                    1f to Color(0xFF05070D),
                ),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = stringResource(R.string.next),
                role = Role.Button,
                onClick = onNext,
            )
            .damageBoundary(),
    ) {
        val u = min(maxWidth.value / 393f, maxHeight.value / 820f).coerceIn(0.8f, 1.6f)
        val dotSpacing = (22f * u).dp

        // Subtle studio dot grid
        WelcomeDots(dotSpacing)

        // Ambient radial cyan/platinum glow behind the center emblem
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = enter.value * (1f - leave) },
        ) {
            val t = clock.seconds.floatValue
            val center = Offset(size.width / 2f, size.height * 0.43f)
            val pulse = 0.92f + 0.08f * sin(t * 1.4f)
            val glowRadius = size.minDimension * 0.56f * pulse
            drawCircle(
                brush = Brush.radialGradient(
                    0f to AccentCyan.copy(alpha = 0.17f),
                    0.45f to Color(0xFF1A4B63).copy(alpha = 0.10f),
                    1f to Color.Transparent,
                    center = center,
                    radius = glowRadius,
                ),
                radius = glowRadius,
                center = center,
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp)
                .graphicsLayer {
                    alpha = enter.value * (1f - leave)
                    translationY = (1f - enter.value) * 20.dp.toPx()
                },
        ) {
            // Top subtle pill label
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, AccentCyan.copy(alpha = 0.28f), CircleShape)
                    .padding(horizontal = 16.dp, vertical = 7.dp),
            ) {
                Text(
                    text = stringResource(R.string.welcome_to).uppercase(),
                    color = AccentCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.2.sp,
                )
            }

            // Center hero: pulsing soundwave rings + floating Fiqo Music emblem + animated EQ bars + title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size((240f * u).dp),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val t = clock.seconds.floatValue
                        val c = center
                        val baseR = size.minDimension * 0.29f
                        for (i in 0..2) {
                            val phase = ((t * 0.34f + i * 0.333f) % 1f)
                            val radius = baseR + phase * (size.minDimension * 0.20f)
                            val ringAlpha = (1f - phase) * 0.34f
                            drawCircle(
                                color = if (i % 2 == 0) AccentCyan.copy(alpha = ringAlpha) else AccentSilver.copy(alpha = ringAlpha * 0.8f),
                                radius = radius,
                                center = c,
                                style = Stroke(width = (1.6f * (1f - phase) + 0.6f).dp.toPx()),
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size((136f * u).dp)
                            .graphicsLayer {
                                val t = clock.seconds.floatValue
                                translationY = sin(t * 1.5f) * 4.dp.toPx()
                                val s = 1f + 0.015f * sin(t * 2.1f)
                                scaleX = s
                                scaleY = s
                            }
                            .clip(RoundedCornerShape((34f * u).dp))
                            .background(Color(0xFF0B0F17))
                            .border(
                                width = 1.5.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.45f),
                                        AccentCyan.copy(alpha = 0.45f),
                                        Color.White.copy(alpha = 0.12f),
                                    ),
                                ),
                                shape = RoundedCornerShape((34f * u).dp),
                            )
                            .padding(2.dp),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_fiqo_badge),
                            contentDescription = stringResource(R.string.app_name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape((32f * u).dp)),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Subtle animated 5-bar studio equalizer
                Canvas(
                    modifier = Modifier
                        .width((68f * u).dp)
                        .height((22f * u).dp),
                ) {
                    val t = clock.seconds.floatValue
                    val bars = 5
                    val barW = size.width / (bars * 2f - 1f)
                    for (i in 0 until bars) {
                        val amp = 0.28f + 0.72f * (0.5f + 0.5f * sin(t * (3.1f + i * 0.45f) + i * 1.1f))
                        val h = size.height * amp
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(AccentCyan, AccentSilver.copy(alpha = 0.5f))),
                            topLeft = Offset(i * barW * 2f, (size.height - h) / 2f),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    text = stringResource(R.string.app_name),
                    color = Color.White,
                    fontSize = (42f * u).sp,
                    lineHeight = (46f * u).sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = OnbTitleTracking,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.welcome_lets_listen),
                    color = AccentSilver.copy(alpha = 0.85f),
                    fontSize = (16f * u).sp,
                    lineHeight = (22f * u).sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }

            // Bottom action pill
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF153846),
                                    Color(0xFF1D4E60),
                                ),
                            ),
                        )
                        .border(1.dp, AccentCyan.copy(alpha = 0.45f), CircleShape),
                ) {
                    Text(
                        text = stringResource(R.string.next),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.3.sp,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "→",
                        color = AccentCyan,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.welcome_tap_anywhere),
                    color = Color(0xFF7D8FA3),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private class WelcomeClock {
    val seconds = mutableFloatStateOf(0f)
    var running by mutableStateOf(false)
        private set

    suspend fun run() {
        running = true
        try {
            var last = -1L
            var t = seconds.floatValue
            while (true) {
                withFrameNanos { now ->
                    if (last >= 0L) t += ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                    last = now
                    seconds.floatValue = t
                }
            }
        } finally {
            running = false
        }
    }
}

@Composable
private fun rememberWelcomeClock(): WelcomeClock {
    val clock = remember { WelcomeClock() }
    val obscured = LocalAppContentObscured.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(clock, obscured, lifecycle) {
        combine(snapshotFlow { !obscured.value && AppMotion.enabled }, lifecycle.currentStateFlow) { free, state ->
            free && state.isAtLeast(Lifecycle.State.STARTED)
        }
            .distinctUntilChanged()
            .collectLatest { visible -> if (visible) clock.run() }
    }
    HighRefreshWhile { clock.running }
    return clock
}
