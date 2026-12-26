package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ShowgirlCatalog
import com.example.model.SpotlightGel
import com.example.ui.components.ArtDecoSectionHeader
import com.example.ui.components.ShowgirlDrawableImage
import com.example.ui.theme.LocalShowgirlColors
import com.example.viewmodel.ShowgirlUiState

@Composable
fun AtelierScreen(
    uiState: ShowgirlUiState,
    onSelectCostume: (String) -> Unit,
    onSelectGel: (SpotlightGel) -> Unit,
    onOpenQuickChange: () -> Unit,
    onCloseQuickChange: () -> Unit,
    onStartQuickChange: () -> Unit,
    onCompleteQuickChangeStep: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (uiState.isQuickChangeOpen) {
        BackHandler { onCloseQuickChange() }
        QuickChangeBoothView(
            uiState = uiState,
            onBack = onCloseQuickChange,
            onStart = onStartQuickChange,
            onStepTap = onCompleteQuickChangeStep,
            modifier = modifier,
        )
        return
    }

    val stageColors = LocalShowgirlColors.current
    val costume = uiState.selectedCostume
    val animatedGelColor by animateColorAsState(
        targetValue = uiState.selectedGel.color,
        label = "gelTint",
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
                ArtDecoSectionHeader(
                    title = "Costume & Sequins Atelier",
                    badge = "${ShowgirlCatalog.costumes.size} Looks",
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ShowgirlCatalog.costumes.forEach { look ->
                        val selected = look.id == costume.id
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCostume(look.id) },
                            label = {
                                Text(
                                    text = look.title,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = stageColors.tangerine,
                                selectedLabelColor = stageColors.velvetDeep,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                labelColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            modifier = Modifier.testTag("costume_chip_${look.id}"),
                        )
                    }
                }
            }

            // Illuminated Costume Showcase Card tinted by active SpotlightGel
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.5.dp, animatedGelColor.copy(alpha = 0.7f)),
                ) {
                    Column {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            ShowgirlDrawableImage(
                                drawableRes = R.drawable.img_spotlight_finale_1798135173422,
                                contentDescription = "Showgirl grand staircase costume showcase",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                animatedGelColor.copy(alpha = 0.24f),
                                                stageColors.velvetDeep.copy(alpha = 0.45f),
                                                stageColors.velvetDeep.copy(alpha = 0.94f),
                                            ),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(18.dp),
                            ) {
                                Text(
                                    text = costume.eraSubtitle.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = animatedGelColor,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = costume.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = stageColors.champagneCream,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = costume.signatureDetail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        // Spec row: crystals, weight, quick-change target
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AtelierMetricPill(
                                label = "CRYSTALS",
                                value = costume.crystalCount,
                                modifier = Modifier.weight(1f),
                            )
                            AtelierMetricPill(
                                label = "PLUME LOAD",
                                value = costume.plumeWeight,
                                modifier = Modifier.weight(1f),
                            )
                            AtelierMetricPill(
                                label = "BOOTH PAR",
                                value = "${costume.quickChangeTargetSec}s",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Stage Lighting Gel Tester
            item {
                ArtDecoSectionHeader(
                    title = "Spotlight Gel Tester",
                    badge = uiState.selectedGel.label,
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
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            SpotlightGel.entries.forEach { gel ->
                                val selected = gel == uiState.selectedGel
                                Surface(
                                    onClick = { onSelectGel(gel) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) {
                                        gel.color.copy(alpha = 0.2f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) gel.color else MaterialTheme.colorScheme.outline,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 4.dp)
                                        .height(64.dp)
                                        .testTag("gel_swatch_${gel.name.lowercase()}"),
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(gel.color),
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = gel.label.substringBefore(" "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) gel.color else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lightbulb,
                                contentDescription = null,
                                tint = animatedGelColor,
                                modifier = Modifier.size(20.dp),
                            )
                            Column {
                                Text(
                                    text = "Under ${uiState.selectedGel.label}:",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = animatedGelColor,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = costume.gelReactions[uiState.selectedGel]
                                        ?: uiState.selectedGel.moodNote,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Diamond,
                                contentDescription = null,
                                tint = stageColors.marqueeGold,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = costume.backstageNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Quick-Change Booth Challenge Launcher
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.5.dp, stageColors.tangerine),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = stageColors.marqueeGold,
                            )
                            Text(
                                text = "BACKSTAGE QUICK-CHANGE BOOTH",
                                style = MaterialTheme.typography.labelLarge,
                                color = stageColors.marqueeGold,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Beat the ${costume.quickChangeTargetSec}-Second Wardrobe Clock",
                            style = MaterialTheme.typography.titleLarge,
                            color = stageColors.champagneCream,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "In the dark wings between acts, every clasp has an exact order. Step through all 6 dresser cues before the downbeat.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (uiState.quickChangeBestMs != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Personal Best: ${"%.1f".format(uiState.quickChangeBestMs / 1000.0)}s",
                                style = MaterialTheme.typography.labelLarge,
                                color = stageColors.spotlightMint,
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onOpenQuickChange,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = stageColors.tangerine,
                                contentColor = stageColors.velvetDeep,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("open_quick_change_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Enter Quick-Change Booth",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
fun AtelierMetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val stageColors = LocalShowgirlColors.current
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = stageColors.marqueeGold,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun QuickChangeBoothView(
    uiState: ShowgirlUiState,
    onBack: () -> Unit,
    onStart: () -> Unit,
    onStepTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stageColors = LocalShowgirlColors.current
    val targetSec = uiState.selectedCostume.quickChangeTargetSec
    val remainingSec = ((targetSec * 1000L - uiState.quickChangeElapsedMs).coerceAtLeast(0L)) / 1000.0
    val progress = (uiState.quickChangeCompletedCount.toFloat() / ShowgirlCatalog.quickChangeSteps.size)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(stageColors.velvetDeep),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("quick_change_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Exit quick-change booth",
                            tint = stageColors.champagneCream,
                        )
                    }
                    Text(
                        text = "BOOTH PAR: ${targetSec}s",
                        style = MaterialTheme.typography.labelLarge,
                        color = stageColors.marqueeGold,
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        1.5.dp,
                        when {
                            uiState.quickChangeFinished -> stageColors.spotlightMint
                            uiState.quickChangeTimedOut -> stageColors.cabaretRuby
                            else -> stageColors.tangerine
                        },
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = when {
                                uiState.quickChangeFinished ->
                                    "STAGE READY IN ${"%.1f".format(uiState.quickChangeElapsedMs / 1000.0)}s!"
                                uiState.quickChangeTimedOut -> "MISSED DOWNBEAT!"
                                uiState.quickChangeRunning -> "${"%.1f".format(remainingSec)}s LEFT"
                                else -> "READY IN THE WINGS"
                            },
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                            color = when {
                                uiState.quickChangeFinished -> stageColors.spotlightMint
                                uiState.quickChangeTimedOut -> stageColors.cabaretRuby
                                else -> stageColors.marqueeGold
                            },
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = when {
                                uiState.quickChangeFinished -> "Flawless change! Dresser clears the curtain as you hit your mark."
                                uiState.quickChangeTimedOut -> "The orchestra hit bar one—reset and snap faster bottom-to-top."
                                uiState.quickChangeRunning -> "Tap the next highlighted wardrobe step in exact order!"
                                else -> "Tap Start Change, then tap steps 1 through 6 as fast as you can."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = stageColors.spotlightMint,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        if (!uiState.quickChangeRunning) {
                            Button(
                                onClick = onStart,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = stageColors.tangerine,
                                    contentColor = stageColors.velvetDeep,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("start_quick_change_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FlashOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (uiState.quickChangeFinished || uiState.quickChangeTimedOut) {
                                        "Run Quick-Change Again"
                                    } else {
                                        "Start ${targetSec}s Clock"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }

            items(ShowgirlCatalog.quickChangeSteps, key = { it.stepIndex }) { step ->
                val isDone = step.stepIndex < uiState.quickChangeCompletedCount
                val isNext = uiState.quickChangeRunning && step.stepIndex == uiState.quickChangeCompletedCount
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(enabled = isNext) { onStepTap(step.stepIndex) }
                        .testTag("quick_change_step_${step.stepIndex}"),
                    shape = MaterialTheme.shapes.medium,
                    color = when {
                        isDone -> stageColors.spotlightMint.copy(alpha = 0.14f)
                        isNext -> stageColors.tangerine.copy(alpha = 0.2f)
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    },
                    border = BorderStroke(
                        width = if (isNext) 2.dp else 1.dp,
                        color = when {
                            isDone -> stageColors.spotlightMint
                            isNext -> stageColors.tangerine
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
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
                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = CircleShape,
                            color = when {
                                isDone -> stageColors.spotlightMint
                                isNext -> stageColors.tangerine
                                else -> MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isDone) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Completed",
                                        tint = stageColors.velvetDeep,
                                        modifier = Modifier.size(20.dp),
                                    )
                                } else {
                                    Text(
                                        text = "${step.stepIndex + 1}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isNext) stageColors.velvetDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = step.actionLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isNext) stageColors.champagneCream else MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = step.dresserCue,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (isNext) {
                            Text(
                                text = "TAP",
                                style = MaterialTheme.typography.labelLarge,
                                color = stageColors.marqueeGold,
                            )
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text(
                        text = "Back to Atelier",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
