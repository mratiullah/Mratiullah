package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.domain.SwipeDirection
import com.example.domain.TouchSimulationEvent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseWarm

@Composable
fun TouchSimulationOverlay(
    event: TouchSimulationEvent?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(300)),
        modifier = modifier.fillMaxSize()
    ) {
        if (event != null) {
            val progress = remember(event.id) { Animatable(0f) }
            LaunchedEffect(event.id) {
                progress.snapTo(0f)
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    when (event) {
                        is TouchSimulationEvent.Tap -> {
                            // Map assumed 1080x2400 coordinate space proportionally into Canvas bounds
                            val cx = ((event.x / 1080f).coerceIn(0.08f, 0.92f)) * size.width
                            val cy = ((event.y / 2400f).coerceIn(0.12f, 0.88f)) * size.height
                            val center = Offset(cx, cy)
                            val radiusOuter = 24f + 68f * progress.value
                            val alpha = (1f - progress.value * 0.6f).coerceIn(0.1f, 1f)

                            drawCircle(
                                color = CyanGlow.copy(alpha = alpha),
                                radius = radiusOuter,
                                center = center,
                                style = Stroke(width = 4f)
                            )
                            drawCircle(
                                color = RoseWarm.copy(alpha = alpha),
                                radius = 16f,
                                center = center
                            )
                            drawLine(
                                color = CyanGlow.copy(alpha = 0.7f),
                                start = Offset(cx - 42f, cy),
                                end = Offset(cx + 42f, cy),
                                strokeWidth = 2.5f
                            )
                            drawLine(
                                color = CyanGlow.copy(alpha = 0.7f),
                                start = Offset(cx, cy - 42f),
                                end = Offset(cx, cy + 42f),
                                strokeWidth = 2.5f
                            )
                        }

                        is TouchSimulationEvent.Swipe -> {
                            val midX = size.width * 0.5f
                            val midY = size.height * 0.5f
                            val span = size.minDimension * 0.34f
                            val (start, end) = when (event.direction) {
                                SwipeDirection.UP -> Offset(midX, midY + span) to Offset(midX, midY - span)
                                SwipeDirection.DOWN -> Offset(midX, midY - span) to Offset(midX, midY + span)
                                SwipeDirection.LEFT -> Offset(midX + span, midY) to Offset(midX - span, midY)
                                SwipeDirection.RIGHT -> Offset(midX - span, midY) to Offset(midX + span, midY)
                            }
                            val currentEnd = Offset(
                                x = start.x + (end.x - start.x) * progress.value,
                                y = start.y + (end.y - start.y) * progress.value
                            )
                            drawLine(
                                color = RoseWarm.copy(alpha = 0.9f),
                                start = start,
                                end = currentEnd,
                                strokeWidth = 10f,
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = CyanGlow,
                                radius = 18f,
                                center = currentEnd
                            )
                        }
                    }
                }

                val label = when (event) {
                    is TouchSimulationEvent.Tap -> "SIMULATED TAP (${event.x.toInt()}, ${event.y.toInt()})"
                    is TouchSimulationEvent.Swipe -> "SIMULATED SWIPE ${event.direction.label.uppercase()}"
                }
                Text(
                    text = "$label • AccessibilityService Bridge",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanGlow,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 96.dp)
                        .background(ObsidianBg.copy(alpha = 0.88f), RoundedCornerShape(50))
                        .border(1.dp, CyanGlow.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}
