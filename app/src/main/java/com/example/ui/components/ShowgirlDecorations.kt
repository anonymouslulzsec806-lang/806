package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.BreathPhase
import com.example.ui.theme.LocalShowgirlColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ShowgirlDrawableImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale,
    )
}

@Composable
fun ShowgirlTopBar(
    subtitle: String,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenWarmUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stageColors = LocalShowgirlColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = stageColors.marqueeGold,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = subtitle.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = stageColors.marqueeGold,
                )
            }
            Text(
                text = "The Life of a Showgirl",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onOpenWarmUp,
                modifier = Modifier.testTag("open_warmup_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Air,
                    contentDescription = "Open vocal and stage breath warm-up",
                    tint = stageColors.spotlightMint,
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("toggle_sound_button"),
            ) {
                Icon(
                    imageVector = if (soundEnabled) {
                        Icons.AutoMirrored.Filled.VolumeUp
                    } else {
                        Icons.AutoMirrored.Filled.VolumeOff
                    },
                    contentDescription = if (soundEnabled) "Mute stage audio cues" else "Enable stage audio cues",
                    tint = if (soundEnabled) stageColors.marqueeGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun MarqueeHeroCard(
    @DrawableRes imageRes: Int,
    eyebrow: String,
    headline: String,
    caption: String,
    modifier: Modifier = Modifier,
) {
    val stageColors = LocalShowgirlColors.current
    val transition = rememberInfiniteTransition(label = "marqueeBulbs")
    val pulsePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bulbPhase",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.5.dp, stageColors.marqueeGold.copy(alpha = 0.5f)),
        tonalElevation = 4.dp,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            ShowgirlDrawableImage(
                drawableRes = imageRes,
                contentDescription = headline,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.large),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                stageColors.velvetDeep.copy(alpha = 0.12f),
                                stageColors.velvetDeep.copy(alpha = 0.55f),
                                stageColors.velvetDeep.copy(alpha = 0.94f),
                            ),
                        ),
                    ),
            )
            // Animated marquee bulbs along top and bottom borders
            Canvas(modifier = Modifier.matchParentSize()) {
                val bulbCount = 14
                val marginX = 24.dp.toPx()
                val usableWidth = (size.width - marginX * 2).coerceAtLeast(1f)
                val topY = 10.dp.toPx()
                val bottomY = size.height - 10.dp.toPx()
                for (i in 0 until bulbCount) {
                    val x = marginX + (usableWidth * i / (bulbCount - 1).coerceAtLeast(1))
                    val lit = ((i + pulsePhase.toInt()) % 2 == 0)
                    val color = if (lit) stageColors.marqueeGold else stageColors.tangerine.copy(alpha = 0.35f)
                    val radius = if (lit) 3.4.dp.toPx() else 2.2.dp.toPx()
                    drawCircle(color = color, radius = radius, center = Offset(x, topY))
                    drawCircle(color = color.copy(alpha = 0.5f), radius = radius, center = Offset(x, bottomY))
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = stageColors.tangerine.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, stageColors.tangerine),
                ) {
                    Text(
                        text = eyebrow.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = stageColors.marqueeGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineMedium,
                    color = stageColors.champagneCream,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun ArtDecoSectionHeader(
    title: String,
    badge: String? = null,
    modifier: Modifier = Modifier,
) {
    val stageColors = LocalShowgirlColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = stageColors.marqueeGold.copy(alpha = 0.35f),
        )
        if (badge != null) {
            Text(
                text = badge.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = stageColors.spotlightMint,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackstageWarmUpSheet(
    isRunning: Boolean,
    phase: BreathPhase,
    secondsLeft: Int,
    cyclesCompleted: Int,
    onTogglePacer: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val stageColors = LocalShowgirlColors.current

    val targetScale = when {
        !isRunning -> 0.62f
        phase == BreathPhase.INHALE -> 1.0f
        phase == BreathPhase.HOLD -> 0.96f
        else -> 0.56f
    }
    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 90f),
        label = "breathSunburstScale",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "STAGE BREATH & VOCAL POISE",
                        style = MaterialTheme.typography.labelMedium,
                        color = stageColors.marqueeGold,
                    )
                    Text(
                        text = "4-4-6 Dressing Room Calm",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_warmup_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close warm-up sheet",
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Animated Art Deco Sunburst Breath Pacer
            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = size.minDimension / 2f
                    val burstRadius = maxRadius * animatedScale

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                stageColors.tangerine.copy(alpha = 0.42f),
                                stageColors.spotlightMint.copy(alpha = 0.14f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = burstRadius,
                        ),
                        radius = burstRadius,
                        center = center,
                    )

                    val rayCount = 16
                    for (i in 0 until rayCount) {
                        val angle = (i * (360f / rayCount)) * (Math.PI / 180.0)
                        val inner = burstRadius * 0.54f
                        val outer = burstRadius * 0.94f
                        drawLine(
                            color = if (i % 2 == 0) {
                                stageColors.marqueeGold.copy(alpha = 0.7f)
                            } else {
                                stageColors.spotlightMint.copy(alpha = 0.45f)
                            },
                            start = Offset(
                                center.x + (cos(angle) * inner).toFloat(),
                                center.y + (sin(angle) * inner).toFloat(),
                            ),
                            end = Offset(
                                center.x + (cos(angle) * outer).toFloat(),
                                center.y + (sin(angle) * outer).toFloat(),
                            ),
                            strokeWidth = if (i % 2 == 0) 3.dp.toPx() else 1.5.dp.toPx(),
                        )
                    }

                    drawCircle(
                        color = stageColors.velvetDeep,
                        radius = maxRadius * 0.44f,
                        center = center,
                    )
                    drawCircle(
                        color = stageColors.marqueeGold,
                        radius = maxRadius * 0.44f,
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()),
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isRunning) "${secondsLeft}s" else "READY",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                        color = stageColors.marqueeGold,
                    )
                    Text(
                        text = if (isRunning) phase.label else "Tap Start",
                        style = MaterialTheme.typography.labelLarge,
                        color = stageColors.champagneCream,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isRunning) phase.prompt else "Center your breath before hitting the apron. Completed cycles: $cyclesCompleted",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp),
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onTogglePacer,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    contentColor = if (isRunning) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("toggle_breath_pacer_button"),
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isRunning) "Stop Breath Pacer" else "Begin Stage Breath",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
