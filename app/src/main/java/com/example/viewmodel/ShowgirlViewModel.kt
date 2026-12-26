package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ShowgirlCatalog
import com.example.model.ActFilter
import com.example.model.BreathPhase
import com.example.model.ChecklistItem
import com.example.model.CostumeLook
import com.example.model.CuePhase
import com.example.model.QuizQuestion
import com.example.model.SetlistNumber
import com.example.model.ShowgirlRank
import com.example.model.ShowgirlTab
import com.example.model.SpotlightGel
import com.example.model.TerminalLine
import com.example.model.TerminalLineKind
import com.example.model.TerminalSession
import com.example.model.WirelessStatus
import com.example.system.TerminalSystemAction
import com.example.system.WirelessAndShellManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ShowgirlUiState(
    val selectedTab: ShowgirlTab = ShowgirlTab.STAGE,
    val soundCuesEnabled: Boolean = true,
    // Stage / Backstage state
    val currentPhase: CuePhase = CuePhase.FIFTEEN_MIN,
    val countdownSeconds: Int = CuePhase.FIFTEEN_MIN.defaultMinutes * 60,
    val isCountdownRunning: Boolean = false,
    val checklist: List<ChecklistItem> = ShowgirlCatalog.backstageRituals,
    val quoteIndex: Int = 0,
    // Breath warm-up sheet
    val isWarmUpSheetOpen: Boolean = false,
    val isBreathRunning: Boolean = false,
    val breathPhase: BreathPhase = BreathPhase.INHALE,
    val breathSecondsLeft: Int = BreathPhase.INHALE.seconds,
    val breathCyclesCompleted: Int = 0,
    // Setlist & Stage Cue mode
    val selectedActFilter: ActFilter = ActFilter.ALL,
    val activeCueNumber: SetlistNumber? = null,
    val isMetronomePlaying: Boolean = false,
    val beatIndex: Int = 0,
    // Atelier & Quick-Change challenge
    val selectedCostumeId: String = ShowgirlCatalog.costumes.first().id,
    val selectedGel: SpotlightGel = SpotlightGel.AMBER,
    val isQuickChangeOpen: Boolean = false,
    val quickChangeRunning: Boolean = false,
    val quickChangeCompletedCount: Int = 0,
    val quickChangeElapsedMs: Long = 0L,
    val quickChangeBestMs: Long? = null,
    val quickChangeFinished: Boolean = false,
    val quickChangeTimedOut: Boolean = false,
    // Quiz ("Do You Know the Life of a Showgirl?")
    val quizStarted: Boolean = false,
    val quizQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val quizScore: Int = 0,
    val quizStreak: Int = 0,
    val quizBestStreak: Int = 0,
    val quizCorrectCount: Int = 0,
    val quizFinished: Boolean = false,
    val bestQuizScore: Int = 0,
    // Terminal 2 & Wireless Interface Control
    val wirelessStatus: WirelessStatus = WirelessStatus(),
    val activeTerminalId: Int = 2,
    val terminalSessions: List<TerminalSession> = emptyList(),
    val terminalInput: String = "",
    val isCommandRunning: Boolean = false,
) {
    val checklistDoneCount: Int get() = checklist.count { it.isDone }

    val filteredSetlist: List<SetlistNumber>
        get() = if (selectedActFilter == ActFilter.ALL) {
            ShowgirlCatalog.setlist
        } else {
            ShowgirlCatalog.setlist.filter { it.act == selectedActFilter }
        }

    val selectedCostume: CostumeLook
        get() = ShowgirlCatalog.costumes.firstOrNull { it.id == selectedCostumeId }
            ?: ShowgirlCatalog.costumes.first()

    val currentQuote: String
        get() = ShowgirlCatalog.showgirlQuotes[quoteIndex % ShowgirlCatalog.showgirlQuotes.size]

    val currentQuizQuestion: QuizQuestion
        get() = ShowgirlCatalog.quizQuestions[quizQuestionIndex.coerceIn(0, ShowgirlCatalog.quizQuestions.lastIndex)]

    val earnedRank: ShowgirlRank
        get() = when {
            quizCorrectCount >= 9 -> ShowgirlRank.IMMORTAL_SHOWGIRL
            quizCorrectCount >= 7 -> ShowgirlRank.MARQUEE_HEADLINER
            quizCorrectCount >= 4 -> ShowgirlRank.VELVET_VIXEN
            else -> ShowgirlRank.UNDERSTUDY
        }

    val activeTerminalSession: TerminalSession?
        get() = terminalSessions.firstOrNull { it.id == activeTerminalId }
            ?: terminalSessions.firstOrNull()
}

class ShowgirlViewModel(application: Application) : AndroidViewModel(application) {

    private var nextLineId = 1L

    private fun line(text: String, kind: TerminalLineKind): TerminalLine =
        TerminalLine(id = nextLineId++, text = text, kind = kind)

    private val defaultHomeDir: String =
        application.filesDir?.absolutePath ?: "/"

    private val _uiState = MutableStateFlow(
        ShowgirlUiState(
            wirelessStatus = WirelessAndShellManager.inspectWirelessStatus(application),
            activeTerminalId = 2,
            terminalSessions = listOf(
                TerminalSession(
                    id = 1,
                    name = "TTY 1",
                    workingDir = defaultHomeDir,
                    lines = listOf(
                        line("Showgirl TTY 1 ready. Switch to Terminal 2 or run 'help'.", TerminalLineKind.SUCCESS),
                    ),
                ),
                TerminalSession(
                    id = 2,
                    name = "Terminal 2",
                    workingDir = defaultHomeDir,
                    lines = listOf(
                        line("SHOWGIRL // TERMINAL 2 (Android ${Build.VERSION.RELEASE} / API ${Build.VERSION.SDK_INT})", TerminalLineKind.SUCCESS),
                        line("Type 'wifi off', 'ifconfig', 'radios', 'sysinfo', or any shell command.", TerminalLineKind.OUTPUT),
                    ),
                ),
            ),
        ),
    )
    val uiState: StateFlow<ShowgirlUiState> = _uiState.asStateFlow()

    private val _systemActions = MutableSharedFlow<TerminalSystemAction>(extraBufferCapacity = 4)
    val systemActions: SharedFlow<TerminalSystemAction> = _systemActions.asSharedFlow()

    private var countdownJob: Job? = null
    private var metronomeJob: Job? = null
    private var breathJob: Job? = null
    private var quickChangeJob: Job? = null

    private var toneGenerator: ToneGenerator? = null
    private var connectivityCallback: ConnectivityManager.NetworkCallback? = null

    init {
        registerNetworkObserver()
    }

    private fun registerNetworkObserver() {
        val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = refreshWirelessStatus()
            override fun onLost(network: Network) = refreshWirelessStatus()
            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: android.net.NetworkCapabilities,
            ) = refreshWirelessStatus()

            override fun onLinkPropertiesChanged(
                network: Network,
                linkProperties: LinkProperties,
            ) = refreshWirelessStatus()
        }
        connectivityCallback = callback
        runCatching { cm.registerDefaultNetworkCallback(callback) }
    }

    private fun playCueClick(accent: Boolean = false) {
        if (!_uiState.value.soundCuesEnabled) return
        try {
            val tg = toneGenerator ?: ToneGenerator(AudioManager.STREAM_MUSIC, 45).also {
                toneGenerator = it
            }
            tg.startTone(
                if (accent) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP,
                35,
            )
        } catch (_: Throwable) {
            // Audio device unavailable in headless/Robolectric environments; ignore safely.
        }
    }

    fun selectTab(tab: ShowgirlTab) {
        _uiState.update { it.copy(selectedTab = tab) }
        if (tab == ShowgirlTab.TERMINAL) {
            refreshWirelessStatus()
        }
    }

    fun toggleSoundCues() {
        _uiState.update { it.copy(soundCuesEnabled = !it.soundCuesEnabled) }
    }

    // --- Stage & Backstage ---
    fun selectCuePhase(phase: CuePhase) {
        countdownJob?.cancel()
        _uiState.update {
            it.copy(
                currentPhase = phase,
                countdownSeconds = phase.defaultMinutes * 60,
                isCountdownRunning = false,
            )
        }
    }

    fun toggleCountdown() {
        val currentlyRunning = _uiState.value.isCountdownRunning
        if (currentlyRunning) {
            countdownJob?.cancel()
            _uiState.update { it.copy(isCountdownRunning = false) }
            return
        }
        if (_uiState.value.countdownSeconds <= 0) {
            val resetSec = (_uiState.value.currentPhase.defaultMinutes.takeIf { it > 0 } ?: 5) * 60
            _uiState.update { it.copy(countdownSeconds = resetSec) }
        }
        _uiState.update { it.copy(isCountdownRunning = true) }
        countdownJob = viewModelScope.launch {
            while (isActive && _uiState.value.countdownSeconds > 0) {
                delay(1_000L)
                _uiState.update { state ->
                    val next = (state.countdownSeconds - 1).coerceAtLeast(0)
                    state.copy(
                        countdownSeconds = next,
                        isCountdownRunning = next > 0,
                    )
                }
            }
        }
    }

    fun toggleChecklistItem(itemId: String) {
        _uiState.update { state ->
            state.copy(
                checklist = state.checklist.map { item ->
                    if (item.id == itemId) item.copy(isDone = !item.isDone) else item
                },
            )
        }
    }

    fun resetChecklist() {
        _uiState.update { state ->
            state.copy(checklist = state.checklist.map { it.copy(isDone = false) })
        }
    }

    fun nextQuote() {
        _uiState.update { it.copy(quoteIndex = (it.quoteIndex + 1) % ShowgirlCatalog.showgirlQuotes.size) }
    }

    // --- Breath Warm-Up Sheet ---
    fun openWarmUpSheet() {
        _uiState.update { it.copy(isWarmUpSheetOpen = true) }
    }

    fun closeWarmUpSheet() {
        stopBreathPacer()
        _uiState.update { it.copy(isWarmUpSheetOpen = false) }
    }

    fun toggleBreathPacer() {
        if (_uiState.value.isBreathRunning) {
            stopBreathPacer()
            return
        }
        _uiState.update {
            it.copy(
                isBreathRunning = true,
                breathPhase = BreathPhase.INHALE,
                breathSecondsLeft = BreathPhase.INHALE.seconds,
            )
        }
        breathJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                _uiState.update { state ->
                    if (state.breathSecondsLeft > 1) {
                        state.copy(breathSecondsLeft = state.breathSecondsLeft - 1)
                    } else {
                        val nextPhase = when (state.breathPhase) {
                            BreathPhase.INHALE -> BreathPhase.HOLD
                            BreathPhase.HOLD -> BreathPhase.EXHALE
                            BreathPhase.EXHALE -> BreathPhase.INHALE
                        }
                        val nextCycles = if (state.breathPhase == BreathPhase.EXHALE) {
                            state.breathCyclesCompleted + 1
                        } else {
                            state.breathCyclesCompleted
                        }
                        playCueClick(accent = nextPhase == BreathPhase.INHALE)
                        state.copy(
                            breathPhase = nextPhase,
                            breathSecondsLeft = nextPhase.seconds,
                            breathCyclesCompleted = nextCycles,
                        )
                    }
                }
            }
        }
    }

    private fun stopBreathPacer() {
        breathJob?.cancel()
        _uiState.update {
            it.copy(
                isBreathRunning = false,
                breathPhase = BreathPhase.INHALE,
                breathSecondsLeft = BreathPhase.INHALE.seconds,
            )
        }
    }

    // --- Setlist & Stage Cue Mode ---
    fun selectActFilter(filter: ActFilter) {
        _uiState.update { it.copy(selectedActFilter = filter) }
    }

    fun openStageCue(number: SetlistNumber) {
        stopMetronome()
        _uiState.update {
            it.copy(
                activeCueNumber = number,
                beatIndex = 0,
            )
        }
    }

    fun closeStageCue() {
        stopMetronome()
        _uiState.update { it.copy(activeCueNumber = null) }
    }

    fun stepCueNumber(delta: Int) {
        val current = _uiState.value.activeCueNumber ?: return
        val list = ShowgirlCatalog.setlist
        val currentIdx = list.indexOfFirst { it.id == current.id }.takeIf { it >= 0 } ?: 0
        val nextIdx = (currentIdx + delta).mod(list.size)
        val wasPlaying = _uiState.value.isMetronomePlaying
        stopMetronome()
        _uiState.update { it.copy(activeCueNumber = list[nextIdx], beatIndex = 0) }
        if (wasPlaying) {
            toggleMetronome()
        }
    }

    fun toggleMetronome() {
        if (_uiState.value.isMetronomePlaying) {
            stopMetronome()
            return
        }
        val active = _uiState.value.activeCueNumber ?: return
        val intervalMs = (60_000L / active.bpm.coerceAtLeast(40))
        _uiState.update { it.copy(isMetronomePlaying = true, beatIndex = 0) }
        playCueClick(accent = true)
        metronomeJob = viewModelScope.launch {
            while (isActive) {
                delay(intervalMs)
                _uiState.update { state ->
                    val nextBeat = (state.beatIndex + 1) % 4
                    playCueClick(accent = nextBeat == 0)
                    state.copy(beatIndex = nextBeat)
                }
            }
        }
    }

    private fun stopMetronome() {
        metronomeJob?.cancel()
        _uiState.update { it.copy(isMetronomePlaying = false, beatIndex = 0) }
    }

    // --- Atelier & Quick-Change ---
    fun selectCostume(costumeId: String) {
        _uiState.update { it.copy(selectedCostumeId = costumeId) }
    }

    fun selectGel(gel: SpotlightGel) {
        _uiState.update { it.copy(selectedGel = gel) }
    }

    fun openQuickChange() {
        quickChangeJob?.cancel()
        _uiState.update {
            it.copy(
                isQuickChangeOpen = true,
                quickChangeRunning = false,
                quickChangeCompletedCount = 0,
                quickChangeElapsedMs = 0L,
                quickChangeFinished = false,
                quickChangeTimedOut = false,
            )
        }
    }

    fun closeQuickChange() {
        quickChangeJob?.cancel()
        _uiState.update {
            it.copy(
                isQuickChangeOpen = false,
                quickChangeRunning = false,
            )
        }
    }

    fun startQuickChange() {
        quickChangeJob?.cancel()
        _uiState.update {
            it.copy(
                quickChangeRunning = true,
                quickChangeCompletedCount = 0,
                quickChangeElapsedMs = 0L,
                quickChangeFinished = false,
                quickChangeTimedOut = false,
            )
        }
        val targetMs = _uiState.value.selectedCostume.quickChangeTargetSec * 1_000L
        quickChangeJob = viewModelScope.launch {
            while (isActive) {
                delay(100L)
                val nextElapsed = _uiState.value.quickChangeElapsedMs + 100L
                if (nextElapsed >= targetMs) {
                    _uiState.update {
                        it.copy(
                            quickChangeElapsedMs = targetMs,
                            quickChangeRunning = false,
                            quickChangeTimedOut = true,
                        )
                    }
                    break
                } else {
                    _uiState.update { it.copy(quickChangeElapsedMs = nextElapsed) }
                }
            }
        }
    }

    fun completeQuickChangeStep(stepIndex: Int) {
        val state = _uiState.value
        if (!state.quickChangeRunning) return
        if (stepIndex != state.quickChangeCompletedCount) return
        val nextCount = state.quickChangeCompletedCount + 1
        playCueClick(accent = nextCount == ShowgirlCatalog.quickChangeSteps.size)
        if (nextCount >= ShowgirlCatalog.quickChangeSteps.size) {
            quickChangeJob?.cancel()
            val elapsed = state.quickChangeElapsedMs
            val prevBest = state.quickChangeBestMs
            _uiState.update {
                it.copy(
                    quickChangeCompletedCount = nextCount,
                    quickChangeRunning = false,
                    quickChangeFinished = true,
                    quickChangeBestMs = if (prevBest == null || elapsed < prevBest) elapsed else prevBest,
                )
            }
        } else {
            _uiState.update { it.copy(quickChangeCompletedCount = nextCount) }
        }
    }

    // --- Showgirl Life Test (Quiz) ---
    fun startQuiz() {
        _uiState.update {
            it.copy(
                quizStarted = true,
                quizQuestionIndex = 0,
                selectedOptionIndex = null,
                quizScore = 0,
                quizStreak = 0,
                quizBestStreak = 0,
                quizCorrectCount = 0,
                quizFinished = false,
            )
        }
    }

    fun resetQuizToLobby() {
        _uiState.update {
            it.copy(
                quizStarted = false,
                quizFinished = false,
                selectedOptionIndex = null,
            )
        }
    }

    fun answerQuizQuestion(optionIndex: Int) {
        val state = _uiState.value
        if (state.selectedOptionIndex != null) return
        val question = state.currentQuizQuestion
        val isCorrect = optionIndex == question.correctIndex
        val nextStreak = if (isCorrect) state.quizStreak + 1 else 0
        val streakBonus = if (isCorrect && nextStreak >= 2) (nextStreak - 1) * 25 else 0
        val nextScore = if (isCorrect) state.quizScore + question.points + streakBonus else state.quizScore
        val nextCorrect = if (isCorrect) state.quizCorrectCount + 1 else state.quizCorrectCount
        playCueClick(accent = isCorrect)
        _uiState.update {
            it.copy(
                selectedOptionIndex = optionIndex,
                quizScore = nextScore,
                quizStreak = nextStreak,
                quizBestStreak = maxOf(it.quizBestStreak, nextStreak),
                quizCorrectCount = nextCorrect,
                bestQuizScore = maxOf(it.bestQuizScore, nextScore),
            )
        }
    }

    fun advanceQuizQuestion() {
        val state = _uiState.value
        if (state.quizQuestionIndex >= ShowgirlCatalog.quizQuestions.lastIndex) {
            _uiState.update {
                it.copy(
                    quizFinished = true,
                    bestQuizScore = maxOf(it.bestQuizScore, it.quizScore),
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    quizQuestionIndex = it.quizQuestionIndex + 1,
                    selectedOptionIndex = null,
                )
            }
        }
    }

    // --- Terminal 2 & Wireless Interface Control ---
    fun refreshWirelessStatus() {
        val status = WirelessAndShellManager.inspectWirelessStatus(getApplication())
        _uiState.update { it.copy(wirelessStatus = status) }
    }

    fun selectTerminalSession(sessionId: Int) {
        _uiState.update { it.copy(activeTerminalId = sessionId) }
    }

    fun updateTerminalInput(value: String) {
        _uiState.update { it.copy(terminalInput = value) }
    }

    fun clearActiveTerminal() {
        val activeId = _uiState.value.activeTerminalId
        _uiState.update { state ->
            state.copy(
                terminalSessions = state.terminalSessions.map { session ->
                    if (session.id == activeId) {
                        session.copy(lines = listOf(line("Buffer cleared.", TerminalLineKind.SUCCESS)))
                    } else {
                        session
                    }
                },
            )
        }
    }

    fun requestWirelessShutdown() {
        runTerminalCommand("wifi off")
    }

    fun openAirplaneSettings() {
        runTerminalCommand("radios")
    }

    fun submitTerminalInput() {
        val cmd = _uiState.value.terminalInput.trim()
        if (cmd.isEmpty()) return
        _uiState.update { it.copy(terminalInput = "") }
        runTerminalCommand(cmd)
    }

    fun runTerminalCommand(rawCommand: String) {
        val command = rawCommand.trim()
        if (command.isEmpty() || _uiState.value.isCommandRunning) return

        val session = _uiState.value.activeTerminalSession ?: return
        val sessionId = session.id
        val cwd = session.workingDir

        val promptLine = line("tty$sessionId@showgirl:${shortPath(cwd)}$ $command", TerminalLineKind.PROMPT)

        _uiState.update { state ->
            state.copy(
                isCommandRunning = true,
                terminalSessions = state.terminalSessions.map { s ->
                    if (s.id == sessionId) {
                        s.copy(
                            lines = (s.lines + promptLine).takeLast(300),
                            commandHistory = (s.commandHistory.filterNot { it == command } + command).takeLast(20),
                        )
                    } else {
                        s
                    }
                },
            )
        }

        viewModelScope.launch {
            val result = WirelessAndShellManager.executeCommand(
                context = getApplication(),
                rawCommand = command,
                currentWorkingDir = cwd,
            )
            val appendedLines = result.lines.map { line(it.text, it.kind) }
            _uiState.update { state ->
                state.copy(
                    isCommandRunning = false,
                    wirelessStatus = WirelessAndShellManager.inspectWirelessStatus(getApplication()),
                    terminalSessions = state.terminalSessions.map { s ->
                        if (s.id == sessionId) {
                            val base = if (result.clearBuffer) emptyList() else s.lines
                            s.copy(
                                workingDir = result.updatedWorkingDir,
                                lines = (base + appendedLines).takeLast(300),
                            )
                        } else {
                            s
                        }
                    },
                )
            }
            result.systemAction?.let { action ->
                _systemActions.tryEmit(action)
            }
        }
    }

    private fun shortPath(path: String): String {
        return if (path == defaultHomeDir) "~" else path.substringAfterLast('/').ifEmpty { "/" }
    }

    override fun onCleared() {
        super.onCleared()
        countdownJob?.cancel()
        metronomeJob?.cancel()
        breathJob?.cancel()
        quickChangeJob?.cancel()
        connectivityCallback?.let { cb ->
            val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            runCatching { cm?.unregisterNetworkCallback(cb) }
        }
        try {
            toneGenerator?.release()
        } catch (_: Throwable) {
        }
    }
}
