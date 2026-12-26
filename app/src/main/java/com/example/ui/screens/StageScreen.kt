package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChecklistItem
import com.example.model.CuePhase
import com.example.ui.components.ArtDecoSectionHeader
import com.example.ui.components.MarqueeHeroCard
import com.example.ui.components.ShowgirlDrawableImage
import com.example.ui.theme.LocalShowgirlColors
import com.example.viewmodel.ShowgirlUiState

@Composable
fun StageScreen(
    uiState: ShowgirlUiState,
    onSelectPhase: (CuePhase) -> Unit,
    onToggleCountdown: () -> Unit,
    onToggleChecklist: (String) -> Unit,
    onResetChecklist: () -> Unit,
    onNextQuote: () -> Unit,
    onLaunchQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stageColors = LocalShowgirlColors.current
    val progress by animateFloatAsState(
        targetValue = if (uiState.checklist.isEmpty()) 0f else {
            uiState.checklistDoneCount.toFloat() / uiState.checklist.size
        },
        label = "ritualProgress",
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                MarqueeHeroCard(
                    imageRes = R.drawable.img_showgirl_hero_1798135172357,
                    eyebrow = "Tonight's Revue • Theatre Royal",
                    headline = "Behind the Velvet Curtain",
                    caption = "Every dazzling bow begins in the wings—track tonight's call times, rituals, and showtime cues.",
                )
            }

            // Call-Time & Curtain Runner Card
            item {
                ArtDecoSectionHeader(
                    title = "Stage Manager's Call",
                    badge = uiState.currentPhase.badge,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CuePhase.entries.forEach { phase ->
                                val selected = phase == uiState.currentPhase
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectPhase(phase) },
                                    label = {
                                        Text(
                                            text = phase.title,
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = stageColors.tangerine,
                                        selectedLabelColor = stageColors.velvetDeep,
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        labelColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    modifier = Modifier.testTag("phase_chip_${phase.name.lowercase()}"),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = formatCountdown(uiState.countdownSeconds, uiState.currentPhase),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = stageColors.marqueeGold,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = uiState.currentPhase.guidance,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            if (uiState.currentPhase.defaultMinutes > 0) {
                                Button(
                                    onClick = onToggleCountdown,
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (uiState.isCountdownRunning) {
                                            stageColors.spotlightMint
                                        } else {
                                            stageColors.tangerine
                                        },
                                        contentColor = stageColors.velvetDeep,
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("toggle_countdown_button"),
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isCountdownRunning) {
                                            Icons.Filled.Pause
                                        } else {
                                            Icons.Filled.PlayArrow
                                        },
                                        contentDescription = if (uiState.isCountdownRunning) "Pause call timer" else "Start call timer",
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (uiState.isCountdownRunning) "Hold" else "Run",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = stageColors.spotlightMint.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, stageColors.spotlightMint),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Schedule,
                                            contentDescription = null,
                                            tint = stageColors.spotlightMint,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "ON CUE",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = stageColors.spotlightMint,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Showgirl Insider Quote + Quick Entry to Showgirl Test
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, stageColors.marqueeGold.copy(alpha = 0.35f)),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FormatQuote,
                                    contentDescription = null,
                                    tint = stageColors.tangerine,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "BACKSTAGE TRUTH",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = stageColors.marqueeGold,
                                )
                            }
                            IconButton(
                                onClick = onNextQuote,
                                modifier = Modifier.testTag("next_quote_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Show next backstage truth",
                                    tint = stageColors.spotlightMint,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        AnimatedContent(
                            targetState = uiState.currentQuote,
                            label = "quoteTransition",
                        ) { quote ->
                            Text(
                                text = "“$quote”",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontStyle = FontStyle.Italic,
                                ),
                                color = stageColors.champagneCream,
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = onLaunchQuiz,
                            border = BorderStroke(1.dp, stageColors.tangerine),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = stageColors.tangerine,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("stage_to_quiz_button"),
                        ) {
                            Text(
                                text = "Think You Know the Life of a Showgirl? Take the Test",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            // Backstage Vanity & Rituals Checklist Header + Image
            item {
                ArtDecoSectionHeader(
                    title = "Dressing Room Rituals",
                    badge = "${uiState.checklistDoneCount}/${uiState.checklist.size} Ready",
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            ShowgirlDrawableImage(
                                drawableRes = R.drawable.img_vanity_backstage_1798135172309,
                                contentDescription = "Showgirl dressing room vanity mirror with bulbs and feather fan",
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(MaterialTheme.shapes.medium),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pre-Curtain Prep",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (uiState.checklistDoneCount == uiState.checklist.size) {
                                        "Every pin, lash, and heel is stage-locked."
                                    } else {
                                        "Complete every backstage ritual before Places Call."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = stageColors.spotlightMint,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                )
                            }
                            if (uiState.checklistDoneCount > 0) {
                                IconButton(
                                    onClick = onResetChecklist,
                                    modifier = Modifier.testTag("reset_checklist_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "Reset backstage rituals",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(uiState.checklist, key = { it.id }) { item ->
                RitualChecklistCard(
                    item = item,
                    onToggle = { onToggleChecklist(item.id) },
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun RitualChecklistCard(
    item: ChecklistItem,
    onToggle: () -> Unit,
) {
    val stageColors = LocalShowgirlColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onToggle)
            .testTag("ritual_item_${item.id}"),
        shape = MaterialTheme.shapes.medium,
        color = if (item.isDone) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isDone) {
                stageColors.spotlightMint.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = if (item.isDone) {
                    Icons.Filled.CheckCircle
                } else {
                    Icons.Filled.RadioButtonUnchecked
                },
                contentDescription = if (item.isDone) "Completed ${item.title}" else "Mark ${item.title} complete",
                tint = if (item.isDone) stageColors.spotlightMint else stageColors.marqueeGold,
                modifier = Modifier.size(24.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (item.isDone) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
                Text(
                    text = item.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = stageColors.marqueeGold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

private fun formatCountdown(seconds: Int, phase: CuePhase): String {
    if (phase.defaultMinutes == 0) {
        return if (phase == CuePhase.CURTAIN_UP) "00:00 • LIVE" else "FINALE"
    }
    val mins = seconds / 60
    val secs = seconds % 60
    return "%02d:%02d".format(mins, secs)
}
