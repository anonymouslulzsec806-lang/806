package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ActFilter
import com.example.model.SetlistNumber
import com.example.ui.components.ArtDecoSectionHeader
import com.example.ui.theme.LocalShowgirlColors
import com.example.viewmodel.ShowgirlUiState

@Composable
fun SetlistScreen(
    uiState: ShowgirlUiState,
    onSelectActFilter: (ActFilter) -> Unit,
    onOpenStageCue: (SetlistNumber) -> Unit,
    onCloseStageCue: () -> Unit,
    onToggleMetronome: () -> Unit,
    onStepCueNumber: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeCue = uiState.activeCueNumber
    if (activeCue != null) {
        BackHandler { onCloseStageCue() }
        StageCueDetailView(
            number = activeCue,
            isPlaying = uiState.isMetronomePlaying,
            beatIndex = uiState.beatIndex,
            onBack = onCloseStageCue,
            onToggleMetronome = onToggleMetronome,
            onPrevious = { onStepCueNumber(-1) },
            onNext = { onStepCueNumber(1) },
            modifier = modifier,
        )
        return
    }

    val stageColors = LocalShowgirlColors.current
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ArtDecoSectionHeader(
                    title = "Tonight's Revue Setlist",
                    badge = "${uiState.filteredSetlist.size} Numbers",
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap any musical number to enter Live Stage Cue Mode with tempo beat-sync, spotlight wash, and blocking marks.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ActFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = filter == uiState.selectedActFilter,
                            onClick = { onSelectActFilter(filter) },
                            label = {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = stageColors.tangerine,
                                selectedLabelColor = stageColors.velvetDeep,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                labelColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            modifier = Modifier.testTag("act_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
            }

            items(uiState.filteredSetlist, key = { it.id }) { number ->
                SetlistNumberCard(
                    number = number,
                    onClick = { onOpenStageCue(number) },
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun SetlistNumberCard(
    number: SetlistNumber,
    onClick: () -> Unit,
) {
    val stageColors = LocalShowgirlColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("setlist_card_${number.id}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, number.gel.color.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = number.gel.color.copy(alpha = 0.18f),
                border = BorderStroke(1.5.dp, number.gel.color),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "%02d".format(number.order),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = number.gel.color,
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = number.act.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = stageColors.marqueeGold,
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${number.bpm} BPM",
                        style = MaterialTheme.typography.labelSmall,
                        color = stageColors.spotlightMint,
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = number.durationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = number.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${number.costumeTag}  •  ${number.gel.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Open stage cue for ${number.title}",
                tint = stageColors.tangerine,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun StageCueDetailView(
    number: SetlistNumber,
    isPlaying: Boolean,
    beatIndex: Int,
    onBack: () -> Unit,
    onToggleMetronome: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stageColors = LocalShowgirlColors.current
    val beamTransition = rememberInfiniteTransition(label = "spotlightSweep")
    val sweepOffset by beamTransition.animateFloat(
        initialValue = -0.2f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "beamOffset",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(stageColors.velvetDeep),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Sweeping stage spotlight beams behind cue card
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topLeftOrigin = Offset(size.width * (0.25f + sweepOffset), 0f)
            val topRightOrigin = Offset(size.width * (0.75f - sweepOffset), 0f)
            val leftBeam = Path().apply {
                moveTo(topLeftOrigin.x, 0f)
                lineTo(size.width * 0.05f, size.height * 0.72f)
                lineTo(size.width * 0.65f, size.height * 0.72f)
                close()
            }
            val rightBeam = Path().apply {
                moveTo(topRightOrigin.x, 0f)
                lineTo(size.width * 0.35f, size.height * 0.72f)
                lineTo(size.width * 0.95f, size.height * 0.72f)
                close()
            }
            drawPath(
                path = leftBeam,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        number.gel.color.copy(alpha = if (isPlaying) 0.28f else 0.16f),
                        Color.Transparent,
                    ),
                ),
            )
            drawPath(
                path = rightBeam,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        stageColors.spotlightMint.copy(alpha = if (isPlaying) 0.2f else 0.1f),
                        Color.Transparent,
                    ),
                ),
            )
        }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("cue_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to setlist",
                            tint = stageColors.champagneCream,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = number.gel.color.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, number.gel.color),
                    ) {
                        Text(
                            text = "ACT #${number.order} • ${number.act.label.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = number.gel.color,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                    Row {
                        IconButton(
                            onClick = onPrevious,
                            modifier = Modifier.testTag("cue_prev_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.NavigateBefore,
                                contentDescription = "Previous song cue",
                                tint = stageColors.champagneCream,
                            )
                        }
                        IconButton(
                            onClick = onNext,
                            modifier = Modifier.testTag("cue_next_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                                contentDescription = "Next song cue",
                                tint = stageColors.champagneCream,
                            )
                        }
                    }
                }
            }

            item {
                Column {
                    Text(
                        text = number.title,
                        style = MaterialTheme.typography.displaySmall,
                        color = stageColors.champagneCream,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${number.costumeTag}  •  ${number.gel.label} Gel  •  ${number.durationLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = stageColors.marqueeGold,
                    )
                }
            }

            // Live 4-Beat Stage Metronome Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, number.gel.color.copy(alpha = 0.65f)),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = number.gel.color,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "ORCHESTRA TEMPO • ${number.bpm} BPM",
                                style = MaterialTheme.typography.labelLarge,
                                color = number.gel.color,
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            for (beat in 0..3) {
                                val isActiveBeat = isPlaying && beatIndex == beat
                                val beatColor by animateColorAsState(
                                    targetValue = when {
                                        isActiveBeat && beat == 0 -> stageColors.tangerine
                                        isActiveBeat -> stageColors.spotlightMint
                                        else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                    },
                                    label = "beatColor_$beat",
                                )
                                Surface(
                                    modifier = Modifier.size(if (isActiveBeat) 56.dp else 46.dp),
                                    shape = CircleShape,
                                    color = beatColor,
                                    border = BorderStroke(
                                        width = if (beat == 0) 2.dp else 1.dp,
                                        color = if (isActiveBeat) stageColors.champagneCream else MaterialTheme.colorScheme.outline,
                                    ),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${beat + 1}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isActiveBeat) stageColors.velvetDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = onToggleMetronome,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPlaying) stageColors.cabaretRuby else number.gel.color,
                                contentColor = if (isPlaying) stageColors.champagneCream else stageColors.velvetDeep,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("toggle_metronome_button"),
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPlaying) "Pause Stage Beat" else "Start Stage Beat Cue",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            item {
                CueNoteCard(
                    icon = Icons.Filled.MusicNote,
                    label = "CHOREOGRAPHY CUE",
                    body = number.choreographyCue,
                    accent = stageColors.tangerine,
                )
            }

            item {
                CueNoteCard(
                    icon = Icons.Filled.Visibility,
                    label = "STAGE BLOCKING MARK",
                    body = number.blockingNote,
                    accent = stageColors.spotlightMint,
                )
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, stageColors.marqueeGold.copy(alpha = 0.35f)),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "BACKSTAGE WHISPER",
                            style = MaterialTheme.typography.labelMedium,
                            color = stageColors.marqueeGold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = number.backstageWhisper,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Text(
                        text = "Return to Full Setlist",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun CueNoteCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    body: String,
    accent: Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
