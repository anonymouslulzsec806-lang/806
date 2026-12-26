package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.ShowgirlCatalog
import com.example.model.ActFilter
import com.example.model.CuePhase
import com.example.model.ShowgirlRank
import com.example.model.ShowgirlTab
import com.example.model.SpotlightGel
import com.example.viewmodel.ShowgirlViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ShowgirlViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var app: Application

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        app = ApplicationProvider.getApplicationContext()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `checklist toggles and resets cleanly`() {
        val vm = ShowgirlViewModel(app)
        assertEquals(0, vm.uiState.value.checklistDoneCount)

        vm.toggleChecklistItem("rosin")
        vm.toggleChecklistItem("earpack")
        assertEquals(2, vm.uiState.value.checklistDoneCount)

        vm.resetChecklist()
        assertEquals(0, vm.uiState.value.checklistDoneCount)
    }

    @Test
    fun `setlist filters by act and updates phase countdown`() {
        val vm = ShowgirlViewModel(app)
        vm.selectActFilter(ActFilter.ENCORE)
        assertTrue(vm.uiState.value.filteredSetlist.all { it.act == ActFilter.ENCORE })

        vm.selectCuePhase(CuePhase.HALF_HOUR)
        assertEquals(30 * 60, vm.uiState.value.countdownSeconds)
        assertFalse(vm.uiState.value.isCountdownRunning)
    }

    @Test
    fun `atelier gel and costume selection updates state`() {
        val vm = ShowgirlViewModel(app)
        vm.selectCostume("champagne_fringe")
        vm.selectGel(SpotlightGel.EMERALD)
        assertEquals("champagne_fringe", vm.uiState.value.selectedCostume.id)
        assertEquals(SpotlightGel.EMERALD, vm.uiState.value.selectedGel)
    }

    @Test
    fun `quiz awards streak bonus and immortal rank on perfect run`() {
        val vm = ShowgirlViewModel(app)
        vm.selectTab(ShowgirlTab.QUIZ)
        vm.startQuiz()

        ShowgirlCatalog.quizQuestions.forEach { q ->
            vm.answerQuizQuestion(q.correctIndex)
            vm.advanceQuizQuestion()
        }

        val state = vm.uiState.value
        assertTrue(state.quizFinished)
        assertEquals(ShowgirlCatalog.quizQuestions.size, state.quizCorrectCount)
        assertEquals(ShowgirlRank.IMMORTAL_SHOWGIRL, state.earnedRank)
        assertTrue(state.quizScore > 1000)
    }

    @Test
    fun `terminal 2 defaults active and runs help and wifi off commands`() = runTest(testDispatcher) {
        val vm = ShowgirlViewModel(app)
        assertEquals(2, vm.uiState.value.activeTerminalId)
        assertEquals(2, vm.uiState.value.terminalSessions.size)

        vm.runTerminalCommand("help")
        advanceUntilIdle()
        val helpLines = vm.uiState.value.activeTerminalSession?.lines.orEmpty()
        assertTrue(helpLines.any { it.text.contains("wifi off") })

        vm.runTerminalCommand("wifi off")
        advanceUntilIdle()
        val afterWifiOff = vm.uiState.value.activeTerminalSession?.lines.orEmpty()
        assertTrue(afterWifiOff.any { it.text.contains("[RF]") })

        vm.clearActiveTerminal()
        assertEquals(1, vm.uiState.value.activeTerminalSession?.lines?.size)
    }
}
