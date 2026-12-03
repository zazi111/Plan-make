package com.example

import com.example.data.ActionStatus
import com.example.data.AssistantLanguage
import com.example.data.SwotQuadrantType
import com.example.ui.StrategyHubViewModel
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

@OptIn(ExperimentalCoroutinesApi::class)
class StrategyHubViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun copilotVoiceOutputIsDisabledByDefaultAndTogglesCleanly() {
        val vm = StrategyHubViewModel()
        assertFalse(vm.uiState.value.copilotVoiceOutputEnabled)
        assertTrue(vm.toggleVoiceOutput())
        assertTrue(vm.uiState.value.copilotVoiceOutputEnabled)
        assertFalse(vm.toggleVoiceOutput())
    }

    @Test
    fun copilotDetectsGeorgianRussianAndEnglishScripts() {
        val vm = StrategyHubViewModel()
        assertEquals(
            AssistantLanguage.KA,
            vm.detectLanguageFromText("შეაფასე კომპანიის რისკები", AssistantLanguage.EN)
        )
        assertEquals(
            AssistantLanguage.RU,
            vm.detectLanguageFromText("Оцени риски компании", AssistantLanguage.EN)
        )
        assertEquals(
            AssistantLanguage.EN,
            vm.detectLanguageFromText("Summarize partner risk flags", AssistantLanguage.KA)
        )
    }

    @Test
    fun swotItemCrudAndTowsSynthesisUpdateState() {
        val vm = StrategyHubViewModel()
        val initialStrengths = vm.uiState.value.swotActiveAnalysis.strengths.size
        vm.addSwotItem(SwotQuadrantType.STRENGTHS, "Direct port access")
        assertEquals(initialStrengths + 1, vm.uiState.value.swotActiveAnalysis.strengths.size)

        vm.synthesizeTowsActions()
        val firstAction = vm.uiState.value.swotActiveAnalysis.actions.first()
        assertEquals(ActionStatus.PLANNED, firstAction.status)
        vm.cycleTowsActionStatus(firstAction.id)
        assertEquals(ActionStatus.IN_PROGRESS, vm.uiState.value.swotActiveAnalysis.actions.first().status)
    }

    @Test
    fun dueDiligenceScanProducesSampleOutput() = runTest {
        val vm = StrategyHubViewModel()
        vm.updateDdInputs(company = "Tbilisi Tech Partners LLC", country = "Georgia", taxId = "GE-998877")
        vm.runDueDiligenceScan()
        advanceUntilIdle()

        val report = vm.uiState.value.ddActiveReport
        assertEquals("Tbilisi Tech Partners LLC", report.company)
        assertTrue(report.isSampleAiOutput)
        assertTrue(report.score in 0..100)
    }

    @Test
    fun businessPlanGeneratesAndAllowsInlineSectionEditing() = runTest {
        val vm = StrategyHubViewModel()
        vm.updateBpInputs(name = "Caucasus AgriLink", market = "EU & Georgia", budget = "$500,000")
        vm.generateBusinessPlan()
        advanceUntilIdle()

        val plan = vm.uiState.value.bpActivePlan
        assertEquals("Caucasus AgriLink", plan.input.name)
        assertEquals(6, plan.sections.size)

        vm.updatePlanSectionBody("exec", "Updated executive summary body.")
        assertEquals("Updated executive summary body.", vm.uiState.value.bpActivePlan.sections.first().body)
    }

    @Test
    fun backgroundThemeDefaultsToDarkGrayAndCyclesAllFourModes() {
        val vm = StrategyHubViewModel()
        assertEquals(com.example.ui.theme.BackgroundThemeMode.DARK_GRAY, vm.uiState.value.backgroundMode)

        vm.cycleBackgroundMode()
        assertEquals(com.example.ui.theme.BackgroundThemeMode.WHITE, vm.uiState.value.backgroundMode)

        vm.cycleBackgroundMode()
        assertEquals(com.example.ui.theme.BackgroundThemeMode.GRAY, vm.uiState.value.backgroundMode)

        vm.cycleBackgroundMode()
        assertEquals(com.example.ui.theme.BackgroundThemeMode.BLACK, vm.uiState.value.backgroundMode)

        vm.cycleBackgroundMode()
        assertEquals(com.example.ui.theme.BackgroundThemeMode.DARK_GRAY, vm.uiState.value.backgroundMode)
    }
}
