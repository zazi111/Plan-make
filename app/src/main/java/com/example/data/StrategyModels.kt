package com.example.data

import java.util.UUID

enum class AppModuleRoute(val route: String, val label: String) {
    OVERVIEW("overview", "Overview"),
    DILIGENCE("diligence", "Diligence"),
    BUSINESS_PLAN("business_plan", "Plan"),
    SWOT("swot", "SWOT")
}

// ============================================================================
// DUE DILIGENCE MODELS
// ============================================================================
data class RiskPillar(
    val title: String,
    val score: Int,
    val status: String,
    val findings: List<String>
)

data class DueDiligenceReport(
    val id: String,
    val label: String,
    val company: String,
    val country: String,
    val url: String,
    val taxId: String,
    val score: Int,
    val riskLevel: String,
    val summary: String,
    val legal: RiskPillar,
    val financial: RiskPillar,
    val reputation: RiskPillar,
    val supplyChain: RiskPillar,
    val recommendations: List<String>,
    val attachedDocName: String? = null,
    val isSampleAiOutput: Boolean = false
)

// ============================================================================
// BUSINESS PLAN MODELS
// ============================================================================
data class BusinessPlanInput(
    val name: String,
    val market: String,
    val budget: String,
    val revenueModel: String,
    val timeline: String,
    val notes: String
)

data class BusinessPlanSection(
    val id: String,
    val title: String,
    val body: String
)

data class YearlyProjection(
    val label: String,
    val revenueThousands: Int,
    val costThousands: Int
)

data class BusinessPlan(
    val id: String,
    val presetLabel: String,
    val input: BusinessPlanInput,
    val projections: List<YearlyProjection>,
    val sections: List<BusinessPlanSection>,
    val isSampleAiOutput: Boolean = false
)

// ============================================================================
// SWOT & TOWS MATRIX MODELS
// ============================================================================
enum class SwotImpact { HIGH, MED, LOW }

enum class SwotQuadrantType(val title: String, val tag: String, val isInternal: Boolean) {
    STRENGTHS("Strengths", "INTERNAL · HELPFUL", true),
    WEAKNESSES("Weaknesses", "INTERNAL · HARMFUL", true),
    OPPORTUNITIES("Opportunities", "EXTERNAL · HELPFUL", false),
    THREATS("Threats", "EXTERNAL · HARMFUL", false)
}

data class SwotItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val impact: SwotImpact
)

enum class ActionStatus(val display: String) {
    PLANNED("PLANNED"),
    IN_PROGRESS("IN PROGRESS"),
    COMPLETE("COMPLETE")
}

data class TowsAction(
    val id: String = UUID.randomUUID().toString(),
    val sourceFactor: String,
    val actionItem: String,
    val owner: String,
    val priority: SwotImpact,
    val status: ActionStatus
)

data class SwotAnalysis(
    val id: String,
    val presetLabel: String,
    val subject: String,
    val industry: String,
    val strengths: List<SwotItem>,
    val weaknesses: List<SwotItem>,
    val opportunities: List<SwotItem>,
    val threats: List<SwotItem>,
    val actions: List<TowsAction>,
    val isSampleAiOutput: Boolean = false
)

// ============================================================================
// MULTILINGUAL COPILOT MODELS
// ============================================================================
enum class AssistantLanguage(
    val localeTag: String,
    val shortCode: String,
    val displayName: String
) {
    KA("ka-GE", "KA", "ქართული"),
    EN("en-US", "EN", "English"),
    RU("ru-RU", "RU", "Русский")
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val language: AssistantLanguage,
    val timestamp: String,
    val isSampleAiOutput: Boolean = false
)

data class WorkspaceContextSnapshot(
    val activeModule: AppModuleRoute,
    val activeReport: DueDiligenceReport,
    val activePlan: BusinessPlan,
    val activeSwot: SwotAnalysis
)
