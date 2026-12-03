package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActionStatus
import com.example.data.AiRepository
import com.example.data.AiResult
import com.example.data.AppModuleRoute
import com.example.data.AssistantLanguage
import com.example.data.BusinessPlan
import com.example.data.BusinessPlanInput
import com.example.data.ChatMessage
import com.example.data.DueDiligenceReport
import com.example.data.PlaceholderAiRepository
import com.example.data.SampleData
import com.example.data.SwotAnalysis
import com.example.data.SwotImpact
import com.example.data.SwotItem
import com.example.data.SwotQuadrantType
import com.example.data.TowsAction
import com.example.data.WorkspaceContextSnapshot
import com.example.ui.theme.BackgroundThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class StrategyHubUiState(
    val activeModule: AppModuleRoute = AppModuleRoute.OVERVIEW,
    val backgroundMode: BackgroundThemeMode = BackgroundThemeMode.DARK_GRAY,
    val isPlaceholderAiMode: Boolean = true,

    // Module 1: Due Diligence
    val ddCompanyInput: String = SampleData.dueDiligencePresets.first().company,
    val ddCountryInput: String = SampleData.dueDiligencePresets.first().country,
    val ddUrlInput: String = SampleData.dueDiligencePresets.first().url,
    val ddTaxIdInput: String = SampleData.dueDiligencePresets.first().taxId,
    val ddAttachedDocName: String? = null,
    val ddAttachedDocSnippet: String? = null,
    val ddActiveReport: DueDiligenceReport = SampleData.dueDiligencePresets.first(),
    val ddScanning: Boolean = false,
    val ddError: String? = null,

    // Module 2: Business Plan
    val bpNameInput: String = SampleData.businessPlanPresets.first().input.name,
    val bpMarketInput: String = SampleData.businessPlanPresets.first().input.market,
    val bpBudgetInput: String = SampleData.businessPlanPresets.first().input.budget,
    val bpRevenueInput: String = SampleData.businessPlanPresets.first().input.revenueModel,
    val bpTimelineInput: String = SampleData.businessPlanPresets.first().input.timeline,
    val bpNotesInput: String = SampleData.businessPlanPresets.first().input.notes,
    val bpActivePlan: BusinessPlan = SampleData.businessPlanPresets.first(),
    val bpGenerating: Boolean = false,
    val bpEditAllSections: Boolean = false,
    val bpEditingSectionId: String? = null,

    // Module 3: SWOT Studio
    val swotSubjectInput: String = SampleData.swotPresets.first().subject,
    val swotIndustryInput: String = SampleData.swotPresets.first().industry,
    val swotActiveAnalysis: SwotAnalysis = SampleData.swotPresets.first(),
    val swotGenerating: Boolean = false,

    // Multilingual Voice & Text AI Copilot
    val copilotOpen: Boolean = false,
    val copilotLanguage: AssistantLanguage = AssistantLanguage.EN,
    val copilotVoiceOutputEnabled: Boolean = false, // OFF / Muted by default
    val copilotThinking: Boolean = false,
    val copilotMessages: List<ChatMessage> = emptyList()
)

class StrategyHubViewModel(
    private val aiRepository: AiRepository = PlaceholderAiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        StrategyHubUiState(
            isPlaceholderAiMode = aiRepository.isPlaceholderMode,
            copilotMessages = listOf(
                ChatMessage(
                    isUser = false,
                    text = welcomeMessage(AssistantLanguage.EN),
                    language = AssistantLanguage.EN,
                    timestamp = currentTimeLabel(),
                    isSampleAiOutput = aiRepository.isPlaceholderMode
                )
            )
        )
    )
    val uiState: StateFlow<StrategyHubUiState> = _uiState.asStateFlow()

    fun setActiveModule(module: AppModuleRoute) {
        _uiState.update { it.copy(activeModule = module) }
    }

    fun cycleBackgroundMode() {
        _uiState.update { it.copy(backgroundMode = it.backgroundMode.next()) }
    }

    // =========================================================================
    // MODULE 1: DUE DILIGENCE SCANNER
    // =========================================================================
    fun updateDdInputs(
        company: String? = null,
        country: String? = null,
        url: String? = null,
        taxId: String? = null
    ) {
        _uiState.update { s ->
            s.copy(
                ddCompanyInput = company ?: s.ddCompanyInput,
                ddCountryInput = country ?: s.ddCountryInput,
                ddUrlInput = url ?: s.ddUrlInput,
                ddTaxIdInput = taxId ?: s.ddTaxIdInput
            )
        }
    }

    fun selectDdPreset(preset: DueDiligenceReport) {
        _uiState.update {
            it.copy(
                ddCompanyInput = preset.company,
                ddCountryInput = preset.country,
                ddUrlInput = preset.url,
                ddTaxIdInput = preset.taxId,
                ddActiveReport = preset,
                ddError = null
            )
        }
    }

    fun attachDueDiligenceDocument(fileName: String, snippet: String?) {
        _uiState.update {
            it.copy(
                ddAttachedDocName = fileName,
                ddAttachedDocSnippet = snippet
            )
        }
    }

    fun clearAttachedDocument() {
        _uiState.update {
            it.copy(ddAttachedDocName = null, ddAttachedDocSnippet = null)
        }
    }

    fun runDueDiligenceScan() {
        val snapshot = _uiState.value
        if (snapshot.ddCompanyInput.isBlank()) {
            _uiState.update { it.copy(ddError = "Please enter a company or partner name.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(ddScanning = true, ddError = null) }
            when (
                val result = aiRepository.analyzeCounterparty(
                    company = snapshot.ddCompanyInput.trim(),
                    country = snapshot.ddCountryInput.trim().ifBlank { "International" },
                    url = snapshot.ddUrlInput.trim(),
                    taxId = snapshot.ddTaxIdInput.trim(),
                    docName = snapshot.ddAttachedDocName,
                    docSnippet = snapshot.ddAttachedDocSnippet
                )
            ) {
                is AiResult.Success -> _uiState.update {
                    it.copy(
                        ddActiveReport = result.data,
                        ddScanning = false,
                        isPlaceholderAiMode = result.isPlaceholderMode
                    )
                }
                is AiResult.Error -> _uiState.update {
                    it.copy(ddScanning = false, ddError = result.message)
                }
            }
        }
    }

    fun buildDueDiligenceSummaryText(): String {
        val r = _uiState.value.ddActiveReport
        return buildString {
            appendLine("DUE DILIGENCE REPORT: ${r.company} (${r.country})")
            appendLine("Tax / Reg ID: ${r.taxId} | Trust Index: ${r.score}/100 (${r.riskLevel})")
            appendLine("URL: ${r.url}")
            appendLine()
            appendLine("Summary: ${r.summary}")
            appendLine()
            appendLine("Pillar Scores:")
            appendLine("- ${r.legal.title}: ${r.legal.score}/100 (${r.legal.status})")
            appendLine("- ${r.financial.title}: ${r.financial.score}/100 (${r.financial.status})")
            appendLine("- ${r.reputation.title}: ${r.reputation.score}/100 (${r.reputation.status})")
            appendLine("- ${r.supplyChain.title}: ${r.supplyChain.score}/100 (${r.supplyChain.status})")
            appendLine()
            appendLine("Recommendations:")
            r.recommendations.forEach { appendLine("- $it") }
        }
    }

    fun buildDueDiligenceJson(): String {
        val r = _uiState.value.ddActiveReport
        fun esc(s: String) = s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
        return """
            {
              "company": "${esc(r.company)}",
              "country": "${esc(r.country)}",
              "taxId": "${esc(r.taxId)}",
              "url": "${esc(r.url)}",
              "trustScore": ${r.score},
              "riskLevel": "${esc(r.riskLevel)}",
              "summary": "${esc(r.summary)}",
              "pillars": {
                "legal": ${r.legal.score},
                "financial": ${r.financial.score},
                "reputation": ${r.reputation.score},
                "supplyChain": ${r.supplyChain.score}
              },
              "recommendations": [${r.recommendations.joinToString(", ") { "\"${esc(it)}\"" }}]
            }
        """.trimIndent()
    }

    // =========================================================================
    // MODULE 2: AI BUSINESS PLAN GENERATOR
    // =========================================================================
    fun updateBpInputs(
        name: String? = null,
        market: String? = null,
        budget: String? = null,
        revenueModel: String? = null,
        timeline: String? = null,
        notes: String? = null
    ) {
        _uiState.update { s ->
            s.copy(
                bpNameInput = name ?: s.bpNameInput,
                bpMarketInput = market ?: s.bpMarketInput,
                bpBudgetInput = budget ?: s.bpBudgetInput,
                bpRevenueInput = revenueModel ?: s.bpRevenueInput,
                bpTimelineInput = timeline ?: s.bpTimelineInput,
                bpNotesInput = notes ?: s.bpNotesInput
            )
        }
    }

    fun selectBpPreset(preset: BusinessPlan) {
        _uiState.update {
            it.copy(
                bpNameInput = preset.input.name,
                bpMarketInput = preset.input.market,
                bpBudgetInput = preset.input.budget,
                bpRevenueInput = preset.input.revenueModel,
                bpTimelineInput = preset.input.timeline,
                bpNotesInput = preset.input.notes,
                bpActivePlan = preset,
                bpEditingSectionId = null
            )
        }
    }

    fun generateBusinessPlan() {
        val s = _uiState.value
        val input = BusinessPlanInput(
            name = s.bpNameInput.trim().ifBlank { "Executive Venture" },
            market = s.bpMarketInput.trim().ifBlank { "B2B Enterprise" },
            budget = s.bpBudgetInput.trim().ifBlank { "$350,000 USD" },
            revenueModel = s.bpRevenueInput,
            timeline = s.bpTimelineInput,
            notes = s.bpNotesInput.trim()
        )
        viewModelScope.launch {
            _uiState.update { it.copy(bpGenerating = true) }
            when (val res = aiRepository.generateBusinessPlan(input)) {
                is AiResult.Success -> _uiState.update {
                    it.copy(
                        bpActivePlan = res.data,
                        bpGenerating = false,
                        isPlaceholderAiMode = res.isPlaceholderMode
                    )
                }
                is AiResult.Error -> _uiState.update { it.copy(bpGenerating = false) }
            }
        }
    }

    fun toggleEditAllPlanSections() {
        _uiState.update {
            it.copy(
                bpEditAllSections = !it.bpEditAllSections,
                bpEditingSectionId = null
            )
        }
    }

    fun toggleSectionEditing(sectionId: String) {
        _uiState.update {
            it.copy(
                bpEditingSectionId = if (it.bpEditingSectionId == sectionId) null else sectionId
            )
        }
    }

    fun updatePlanSectionBody(sectionId: String, newBody: String) {
        _uiState.update { s ->
            val updatedSections = s.bpActivePlan.sections.map { sec ->
                if (sec.id == sectionId) sec.copy(body = newBody) else sec
            }
            s.copy(bpActivePlan = s.bpActivePlan.copy(sections = updatedSections))
        }
    }

    fun buildBusinessPlanMarkdown(): String {
        val p = _uiState.value.bpActivePlan
        return buildString {
            appendLine("# ${p.input.name}")
            appendLine("Target Market: ${p.input.market}")
            appendLine("Capital Budget: ${p.input.budget}")
            appendLine("Revenue Model: ${p.input.revenueModel}")
            appendLine("Execution Horizon: ${p.input.timeline}")
            appendLine()
            p.sections.forEach { sec ->
                appendLine("## ${sec.title}")
                appendLine(sec.body)
                appendLine()
            }
        }
    }

    // =========================================================================
    // MODULE 3: SWOT ANALYSIS STUDIO
    // =========================================================================
    fun updateSwotContext(subject: String? = null, industry: String? = null) {
        _uiState.update { s ->
            s.copy(
                swotSubjectInput = subject ?: s.swotSubjectInput,
                swotIndustryInput = industry ?: s.swotIndustryInput
            )
        }
    }

    fun selectSwotPreset(preset: SwotAnalysis) {
        _uiState.update {
            it.copy(
                swotSubjectInput = preset.subject,
                swotIndustryInput = preset.industry,
                swotActiveAnalysis = preset
            )
        }
    }

    fun generateSwotAnalysis() {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(swotGenerating = true) }
            when (val res = aiRepository.generateSwot(s.swotSubjectInput.trim(), s.swotIndustryInput.trim())) {
                is AiResult.Success -> _uiState.update {
                    it.copy(
                        swotActiveAnalysis = res.data,
                        swotGenerating = false,
                        isPlaceholderAiMode = res.isPlaceholderMode
                    )
                }
                is AiResult.Error -> _uiState.update { it.copy(swotGenerating = false) }
            }
        }
    }

    fun addSwotItem(quadrant: SwotQuadrantType, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val newItem = SwotItem(text = clean, impact = SwotImpact.HIGH)
        _uiState.update { s ->
            val a = s.swotActiveAnalysis
            val updated = when (quadrant) {
                SwotQuadrantType.STRENGTHS -> a.copy(strengths = a.strengths + newItem)
                SwotQuadrantType.WEAKNESSES -> a.copy(weaknesses = a.weaknesses + newItem)
                SwotQuadrantType.OPPORTUNITIES -> a.copy(opportunities = a.opportunities + newItem)
                SwotQuadrantType.THREATS -> a.copy(threats = a.threats + newItem)
            }
            s.copy(swotActiveAnalysis = updated)
        }
    }

    fun deleteSwotItem(quadrant: SwotQuadrantType, itemId: String) {
        _uiState.update { s ->
            val a = s.swotActiveAnalysis
            val updated = when (quadrant) {
                SwotQuadrantType.STRENGTHS -> a.copy(strengths = a.strengths.filterNot { it.id == itemId })
                SwotQuadrantType.WEAKNESSES -> a.copy(weaknesses = a.weaknesses.filterNot { it.id == itemId })
                SwotQuadrantType.OPPORTUNITIES -> a.copy(opportunities = a.opportunities.filterNot { it.id == itemId })
                SwotQuadrantType.THREATS -> a.copy(threats = a.threats.filterNot { it.id == itemId })
            }
            s.copy(swotActiveAnalysis = updated)
        }
    }

    fun cycleSwotItemImpact(quadrant: SwotQuadrantType, itemId: String) {
        fun List<SwotItem>.cycle(): List<SwotItem> = map { item ->
            if (item.id == itemId) {
                val next = when (item.impact) {
                    SwotImpact.HIGH -> SwotImpact.MED
                    SwotImpact.MED -> SwotImpact.LOW
                    SwotImpact.LOW -> SwotImpact.HIGH
                }
                item.copy(impact = next)
            } else item
        }

        _uiState.update { s ->
            val a = s.swotActiveAnalysis
            val updated = when (quadrant) {
                SwotQuadrantType.STRENGTHS -> a.copy(strengths = a.strengths.cycle())
                SwotQuadrantType.WEAKNESSES -> a.copy(weaknesses = a.weaknesses.cycle())
                SwotQuadrantType.OPPORTUNITIES -> a.copy(opportunities = a.opportunities.cycle())
                SwotQuadrantType.THREATS -> a.copy(threats = a.threats.cycle())
            }
            s.copy(swotActiveAnalysis = updated)
        }
    }

    fun synthesizeTowsActions() {
        _uiState.update { s ->
            val a = s.swotActiveAnalysis
            val regenerated = SampleData.synthesizeTowsActions(
                a.strengths, a.weaknesses, a.opportunities, a.threats
            )
            s.copy(swotActiveAnalysis = a.copy(actions = regenerated))
        }
    }

    fun addCustomTowsAction(actionText: String, owner: String) {
        val clean = actionText.trim()
        if (clean.isEmpty()) return
        val newAction = TowsAction(
            sourceFactor = "CUSTOM INITIATIVE",
            actionItem = clean,
            owner = owner.trim().ifBlank { "Executive Team" },
            priority = SwotImpact.HIGH,
            status = ActionStatus.PLANNED
        )
        _uiState.update { s ->
            val a = s.swotActiveAnalysis
            s.copy(swotActiveAnalysis = a.copy(actions = listOf(newAction) + a.actions))
        }
    }

    fun cycleTowsActionStatus(actionId: String) {
        _uiState.update { s ->
            val a = s.swotActiveAnalysis
            val updated = a.actions.map { act ->
                if (act.id == actionId) {
                    val next = when (act.status) {
                        ActionStatus.PLANNED -> ActionStatus.IN_PROGRESS
                        ActionStatus.IN_PROGRESS -> ActionStatus.COMPLETE
                        ActionStatus.COMPLETE -> ActionStatus.PLANNED
                    }
                    act.copy(status = next)
                } else act
            }
            s.copy(swotActiveAnalysis = a.copy(actions = updated))
        }
    }

    fun deleteTowsAction(actionId: String) {
        _uiState.update { s ->
            val a = s.swotActiveAnalysis
            s.copy(swotActiveAnalysis = a.copy(actions = a.actions.filterNot { it.id == actionId }))
        }
    }

    fun buildSwotExportText(): String {
        val s = _uiState.value.swotActiveAnalysis
        return buildString {
            appendLine("SWOT ANALYSIS: ${s.subject} (${s.industry})")
            appendLine("\nSTRENGTHS:")
            s.strengths.forEach { appendLine("- [${it.impact}] ${it.text}") }
            appendLine("\nWEAKNESSES:")
            s.weaknesses.forEach { appendLine("- [${it.impact}] ${it.text}") }
            appendLine("\nOPPORTUNITIES:")
            s.opportunities.forEach { appendLine("- [${it.impact}] ${it.text}") }
            appendLine("\nTHREATS:")
            s.threats.forEach { appendLine("- [${it.impact}] ${it.text}") }
            appendLine("\nTOWS STRATEGIC ACTION PLAN:")
            s.actions.forEach { appendLine("- [${it.status.display} | ${it.priority}] ${it.actionItem} (${it.owner})") }
        }
    }

    // =========================================================================
    // MULTILINGUAL COPILOT (KA / EN / RU)
    // =========================================================================
    fun setCopilotOpen(open: Boolean) {
        _uiState.update { it.copy(copilotOpen = open) }
    }

    fun selectCopilotLanguage(lang: AssistantLanguage) {
        _uiState.update { s ->
            val welcome = ChatMessage(
                isUser = false,
                text = welcomeMessage(lang),
                language = lang,
                timestamp = currentTimeLabel(),
                isSampleAiOutput = s.isPlaceholderAiMode
            )
            s.copy(
                copilotLanguage = lang,
                copilotMessages = s.copilotMessages + welcome
            )
        }
    }

    fun toggleVoiceOutput(): Boolean {
        var newState = false
        _uiState.update { s ->
            newState = !s.copilotVoiceOutputEnabled
            s.copy(copilotVoiceOutputEnabled = newState)
        }
        return newState
    }

    fun sendCopilotMessage(
        rawText: String,
        onReplyReady: (String, AssistantLanguage, Boolean) -> Unit
    ) {
        val text = rawText.trim()
        if (text.isEmpty()) return

        val detectedLang = detectLanguageFromText(text, _uiState.value.copilotLanguage)
        val userMsg = ChatMessage(
            isUser = true,
            text = text,
            language = detectedLang,
            timestamp = currentTimeLabel()
        )

        _uiState.update {
            it.copy(
                copilotLanguage = detectedLang,
                copilotThinking = true,
                copilotMessages = it.copilotMessages + userMsg
            )
        }

        val s = _uiState.value
        val snapshot = WorkspaceContextSnapshot(
            activeModule = s.activeModule,
            activeReport = s.ddActiveReport,
            activePlan = s.bpActivePlan,
            activeSwot = s.swotActiveAnalysis
        )

        viewModelScope.launch {
            val result = aiRepository.generateCopilotReply(text, detectedLang, snapshot)
            val replyText = when (result) {
                is AiResult.Success -> result.data
                is AiResult.Error -> result.message
            }
            val aiMsg = ChatMessage(
                isUser = false,
                text = replyText,
                language = detectedLang,
                timestamp = currentTimeLabel(),
                isSampleAiOutput = aiRepository.isPlaceholderMode
            )
            _uiState.update { stateAfter ->
                stateAfter.copy(
                    copilotThinking = false,
                    copilotMessages = stateAfter.copilotMessages + aiMsg
                )
            }
            onReplyReady(replyText, detectedLang, _uiState.value.copilotVoiceOutputEnabled)
        }
    }

    fun detectLanguageFromText(text: String, fallback: AssistantLanguage): AssistantLanguage = when {
        Regex("[\\u10A0-\\u10FF]").containsMatchIn(text) -> AssistantLanguage.KA
        Regex("[\\u0400-\\u04FF]").containsMatchIn(text) -> AssistantLanguage.RU
        Regex("[A-Za-z]").containsMatchIn(text) -> AssistantLanguage.EN
        else -> fallback
    }

    fun localizedQuickPrompts(language: AssistantLanguage): List<String> = when (language) {
        AssistantLanguage.KA -> listOf(
            "შეაფასე კომპანიის რისკები",
            "ბიზნეს გეგმის პროგნოზი",
            "SWOT სისუსტეების მართვა"
        )
        AssistantLanguage.EN -> listOf(
            "Summarize partner risk flags",
            "Review 3-year plan revenue",
            "Turn SWOT threats into actions"
        )
        AssistantLanguage.RU -> listOf(
            "Оцени риски компании",
            "Прогноз выручки плана",
            "Как нейтрализовать угрозы SWOT?"
        )
    }

    private fun welcomeMessage(lang: AssistantLanguage): String = when (lang) {
        AssistantLanguage.KA -> "გამარჯობა! შეგიძლიათ მომწეროთ ან მესაუბროთ მიკროფონით ქართულად (KA), ინგლისურად (EN) ან რუსულად (RU). ხმოვანი პასუხი ნაგულისხმევად გამორთულია — ჩართეთ ღილაკით „AI Speak“."
        AssistantLanguage.RU -> "Здравствуйте! Вы можете писать или диктовать через микрофон на грузинском (KA), английском (EN) или русском (RU). Озвучка ответов по умолчанию выключена — при необходимости включите кнопку «AI Speak»."
        AssistantLanguage.EN -> "Welcome to Strategy Hub Copilot. Type or speak via microphone in Georgian (KA), English (EN), or Russian (RU). Voice output is muted by default — toggle \"AI Speak\" whenever you want spoken replies."
    }

    private fun currentTimeLabel(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}
