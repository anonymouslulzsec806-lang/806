package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.TheaterComedy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ShowgirlTab
import com.example.system.TerminalSystemAction
import com.example.system.WirelessAndShellManager
import com.example.ui.components.BackstageWarmUpSheet
import com.example.ui.components.ShowgirlTopBar
import com.example.ui.screens.AtelierScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SetlistScreen
import com.example.ui.screens.StageScreen
import com.example.ui.screens.TerminalScreen
import com.example.ui.theme.LocalShowgirlColors
import com.example.ui.theme.ShowgirlTheme
import com.example.viewmodel.ShowgirlViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShowgirlTheme {
                ShowgirlApp()
            }
        }
    }
}

@Composable
fun ShowgirlApp(
    viewModel: ShowgirlViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val stageColors = LocalShowgirlColors.current
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.systemActions.collect { action ->
            when (action) {
                TerminalSystemAction.OpenWirelessPanel -> {
                    runCatching {
                        context.startActivity(WirelessAndShellManager.buildWirelessPanelIntent())
                    }.onFailure {
                        runCatching {
                            context.startActivity(WirelessAndShellManager.buildFallbackWifiSettingsIntent())
                        }
                    }
                }

                TerminalSystemAction.OpenAirplaneSettings -> {
                    runCatching {
                        context.startActivity(WirelessAndShellManager.buildAirplaneSettingsIntent())
                    }.onFailure {
                        runCatching {
                            context.startActivity(WirelessAndShellManager.buildWirelessSettingsIntent())
                        }
                    }
                }
            }
        }
    }

    // Return to Stage home tab on system Back when on secondary tabs
    if (uiState.selectedTab != ShowgirlTab.STAGE &&
        uiState.activeCueNumber == null &&
        !uiState.isQuickChangeOpen &&
        !uiState.quizStarted
    ) {
        BackHandler {
            viewModel.selectTab(ShowgirlTab.STAGE)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 6.dp,
                windowInsets = WindowInsets.navigationBars,
            ) {
                ShowgirlTab.entries.forEach { tab ->
                    val selected = uiState.selectedTab == tab
                    val icon = when (tab) {
                        ShowgirlTab.STAGE -> if (selected) Icons.Filled.TheaterComedy else Icons.Outlined.TheaterComedy
                        ShowgirlTab.SETLIST -> if (selected) Icons.Filled.MusicNote else Icons.Outlined.MusicNote
                        ShowgirlTab.ATELIER -> if (selected) Icons.Filled.Checkroom else Icons.Outlined.Checkroom
                        ShowgirlTab.QUIZ -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
                        ShowgirlTab.TERMINAL -> if (selected) Icons.Filled.Terminal else Icons.Outlined.Terminal
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = stageColors.velvetDeep,
                            selectedTextColor = stageColors.marqueeGold,
                            indicatorColor = stageColors.tangerine,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            ShowgirlTopBar(
                subtitle = when (uiState.selectedTab) {
                    ShowgirlTab.STAGE -> "Backstage Command"
                    ShowgirlTab.SETLIST -> "Stage Cue Deck"
                    ShowgirlTab.ATELIER -> "Wardrobe & Lights"
                    ShowgirlTab.QUIZ -> "Insider Audition"
                    ShowgirlTab.TERMINAL -> "Terminal 2 • RF Control"
                },
                soundEnabled = uiState.soundCuesEnabled,
                onToggleSound = viewModel::toggleSoundCues,
                onOpenWarmUp = viewModel::openWarmUpSheet,
            )

            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = uiState.selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "tabTransition",
                ) { tab ->
                    when (tab) {
                        ShowgirlTab.STAGE -> StageScreen(
                            uiState = uiState,
                            onSelectPhase = viewModel::selectCuePhase,
                            onToggleCountdown = viewModel::toggleCountdown,
                            onToggleChecklist = viewModel::toggleChecklistItem,
                            onResetChecklist = viewModel::resetChecklist,
                            onNextQuote = viewModel::nextQuote,
                            onLaunchQuiz = {
                                viewModel.selectTab(ShowgirlTab.QUIZ)
                                viewModel.startQuiz()
                            },
                        )

                        ShowgirlTab.SETLIST -> SetlistScreen(
                            uiState = uiState,
                            onSelectActFilter = viewModel::selectActFilter,
                            onOpenStageCue = viewModel::openStageCue,
                            onCloseStageCue = viewModel::closeStageCue,
                            onToggleMetronome = viewModel::toggleMetronome,
                            onStepCueNumber = viewModel::stepCueNumber,
                        )

                        ShowgirlTab.ATELIER -> AtelierScreen(
                            uiState = uiState,
                            onSelectCostume = viewModel::selectCostume,
                            onSelectGel = viewModel::selectGel,
                            onOpenQuickChange = viewModel::openQuickChange,
                            onCloseQuickChange = viewModel::closeQuickChange,
                            onStartQuickChange = viewModel::startQuickChange,
                            onCompleteQuickChangeStep = viewModel::completeQuickChangeStep,
                        )

                        ShowgirlTab.QUIZ -> QuizScreen(
                            uiState = uiState,
                            onStartQuiz = viewModel::startQuiz,
                            onAnswer = viewModel::answerQuizQuestion,
                            onNextQuestion = viewModel::advanceQuizQuestion,
                            onResetToLobby = viewModel::resetQuizToLobby,
                        )

                        ShowgirlTab.TERMINAL -> TerminalScreen(
                            uiState = uiState,
                            onRefreshWireless = viewModel::refreshWirelessStatus,
                            onShutDownWireless = viewModel::requestWirelessShutdown,
                            onOpenAirplane = viewModel::openAirplaneSettings,
                            onSelectSession = viewModel::selectTerminalSession,
                            onClearTerminal = viewModel::clearActiveTerminal,
                            onInputChange = viewModel::updateTerminalInput,
                            onSubmitInput = viewModel::submitTerminalInput,
                            onRunQuickCommand = viewModel::runTerminalCommand,
                        )
                    }
                }
            }
        }
    }

    if (uiState.isWarmUpSheetOpen) {
        BackstageWarmUpSheet(
            isRunning = uiState.isBreathRunning,
            phase = uiState.breathPhase,
            secondsLeft = uiState.breathSecondsLeft,
            cyclesCompleted = uiState.breathCyclesCompleted,
            onTogglePacer = viewModel::toggleBreathPacer,
            onDismiss = viewModel::closeWarmUpSheet,
        )
    }
}
