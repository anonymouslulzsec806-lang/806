package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ShowgirlCatalog
import com.example.ui.components.ArtDecoSectionHeader
import com.example.ui.components.MarqueeHeroCard
import com.example.ui.theme.LocalShowgirlColors
import com.example.viewmodel.ShowgirlUiState

@Composable
fun QuizScreen(
    uiState: ShowgirlUiState,
    onStartQuiz: () -> Unit,
    onAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onResetToLobby: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (uiState.quizStarted && !uiState.quizFinished) {
        BackHandler { onResetToLobby() }
        QuizRoundView(
            uiState = uiState,
            onAnswer = onAnswer,
            onNextQuestion = onNextQuestion,
            onExit = onResetToLobby,
            modifier = modifier,
        )
        return
    }

    if (uiState.quizFinished) {
        BackHandler { onResetToLobby() }
        QuizFinaleView(
            uiState = uiState,
            onReplay = onStartQuiz,
            onBackToLobby = onResetToLobby,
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
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                MarqueeHeroCard(
                    imageRes = R.drawable.img_vanity_backstage_1798135172309,
                    eyebrow = "Backstage Challenge • 10 Rounds",
                    headline = "You Don’t Know the Life of a Showgirl",
                    caption = "Or do you? Prove your instincts across stagecraft, quick-changes, vocal survival, and opening-night crises.",
                )
            }

            item {
                ArtDecoSectionHeader(
                    title = "Showgirl Credentials",
                    badge = if (uiState.bestQuizScore > 0) "Best: ${uiState.bestQuizScore} pts" else "Unranked",
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, stageColors.marqueeGold.copy(alpha = 0.4f)),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "How the Spotlight Scores You",
                            style = MaterialTheme.typography.titleMedium,
                            color = stageColors.marqueeGold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "• 10 authentic backstage scenarios & theatrical secrets\n• Streak bonus (+25 applause points per consecutive hit)\n• Instant insider lore revealed after every cue",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onStartQuiz,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = stageColors.tangerine,
                                contentColor = stageColors.velvetDeep,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("start_quiz_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Step Into the Spotlight",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizRoundView(
    uiState: ShowgirlUiState,
    onAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stageColors = LocalShowgirlColors.current
    val question = uiState.currentQuizQuestion
    val total = ShowgirlCatalog.quizQuestions.size
    val answered = uiState.selectedOptionIndex != null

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "CUE ${uiState.quizQuestionIndex + 1} OF $total",
                        style = MaterialTheme.typography.labelLarge,
                        color = stageColors.marqueeGold,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (uiState.quizStreak >= 2) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = stageColors.tangerine.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, stageColors.tangerine),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = stageColors.tangerine,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "${uiState.quizStreak}x Streak",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = stageColors.tangerine,
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${uiState.quizScore} pts",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = stageColors.spotlightMint,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (uiState.quizQuestionIndex + 1).toFloat() / total },
                    color = stageColors.tangerine,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                )
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, stageColors.marqueeGold.copy(alpha = 0.45f)),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "${question.category.uppercase()} • +${question.points} PTS",
                            style = MaterialTheme.typography.labelMedium,
                            color = stageColors.spotlightMint,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.headlineSmall,
                            color = stageColors.champagneCream,
                        )
                    }
                }
            }

            question.options.forEachIndexed { index, optionText ->
                item(key = "${question.id}_opt_$index") {
                    val isSelected = uiState.selectedOptionIndex == index
                    val isCorrectOption = index == question.correctIndex
                    val borderColor = when {
                        !answered -> MaterialTheme.colorScheme.outline
                        isCorrectOption -> stageColors.spotlightMint
                        isSelected && !isCorrectOption -> stageColors.cabaretRuby
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    }
                    val containerColor = when {
                        !answered -> MaterialTheme.colorScheme.surfaceContainer
                        isCorrectOption -> stageColors.spotlightMint.copy(alpha = 0.16f)
                        isSelected && !isCorrectOption -> stageColors.cabaretRuby.copy(alpha = 0.18f)
                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(enabled = !answered) { onAnswer(index) }
                            .testTag("quiz_option_$index"),
                        shape = MaterialTheme.shapes.medium,
                        color = containerColor,
                        border = BorderStroke(if (answered && (isCorrectOption || isSelected)) 1.5.dp else 1.dp, borderColor),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                modifier = Modifier.size(32.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = ('A' + index).toString(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = stageColors.marqueeGold,
                                    )
                                }
                            }
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            if (answered && isCorrectOption) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Correct answer",
                                    tint = stageColors.spotlightMint,
                                )
                            } else if (answered && isSelected && !isCorrectOption) {
                                Icon(
                                    imageVector = Icons.Filled.Cancel,
                                    contentDescription = "Incorrect answer",
                                    tint = stageColors.cabaretRuby,
                                )
                            }
                        }
                    }
                }
            }

            if (answered) {
                item {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + scaleIn(initialScale = 0.96f),
                    ) {
                        val wasRight = uiState.selectedOptionIndex == question.correctIndex
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                1.dp,
                                if (wasRight) stageColors.spotlightMint else stageColors.tangerine,
                            ),
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = if (wasRight) "STANDING OVATION!" else "BACKSTAGE NOTE",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (wasRight) stageColors.spotlightMint else stageColors.tangerine,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = question.insiderLore,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = onNextQuestion,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = stageColors.tangerine,
                                        contentColor = stageColors.velvetDeep,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("quiz_next_button"),
                                ) {
                                    Text(
                                        text = if (uiState.quizQuestionIndex == total - 1) {
                                            "Reveal Marquee Billing"
                                        } else {
                                            "Next Stage Cue"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onExit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text(
                        text = "Leave Audition",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizFinaleView(
    uiState: ShowgirlUiState,
    onReplay: () -> Unit,
    onBackToLobby: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stageColors = LocalShowgirlColors.current
    val rank = uiState.earnedRank
    val total = ShowgirlCatalog.quizQuestions.size

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Decorative starlight confetti dots behind the finale rank card
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sparkles = listOf(
                Offset(0.14f, 0.14f) to stageColors.marqueeGold,
                Offset(0.84f, 0.18f) to stageColors.tangerine,
                Offset(0.22f, 0.36f) to stageColors.spotlightMint,
                Offset(0.78f, 0.42f) to stageColors.marqueeGold,
                Offset(0.18f, 0.68f) to stageColors.tangerine,
                Offset(0.86f, 0.74f) to stageColors.spotlightMint,
            )
            sparkles.forEach { (norm, color) ->
                drawCircle(
                    color = color.copy(alpha = 0.25f),
                    radius = 12.dp.toPx(),
                    center = Offset(size.width * norm.x, size.height * norm.y),
                )
                drawCircle(
                    color = color.copy(alpha = 0.65f),
                    radius = 4.dp.toPx(),
                    center = Offset(size.width * norm.x, size.height * norm.y),
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(2.dp, stageColors.marqueeGold),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Surface(
                            modifier = Modifier.size(68.dp),
                            shape = CircleShape,
                            color = stageColors.marqueeGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.5.dp, stageColors.marqueeGold),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = stageColors.marqueeGold,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "YOUR MARQUEE BILLING",
                            style = MaterialTheme.typography.labelMedium,
                            color = stageColors.spotlightMint,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = rank.title,
                            style = MaterialTheme.typography.displaySmall,
                            color = stageColors.marqueeGold,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = rank.subtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AtelierMetricPill(
                                label = "SCORE",
                                value = "${uiState.quizScore} pts",
                                modifier = Modifier.weight(1f),
                            )
                            AtelierMetricPill(
                                label = "CORRECT",
                                value = "${uiState.quizCorrectCount}/$total",
                                modifier = Modifier.weight(1f),
                            )
                            AtelierMetricPill(
                                label = "TOP STREAK",
                                value = "${uiState.quizBestStreak}x",
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Button(
                            onClick = onReplay,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = stageColors.tangerine,
                                contentColor = stageColors.velvetDeep,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("replay_quiz_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Replay,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Encore Performance",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = onBackToLobby,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text(
                                text = "Back to Dressing Room",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}
