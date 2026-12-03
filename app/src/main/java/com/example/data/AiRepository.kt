package com.example.data

import kotlinx.coroutines.delay
import kotlin.math.abs

sealed interface AiResult<out T> {
    data class Success<T>(val data: T, val isPlaceholderMode: Boolean) : AiResult<T>
    data class Error(val message: String) : AiResult<Nothing>
}

interface AiRepository {
    val isPlaceholderMode: Boolean

    suspend fun analyzeCounterparty(
        company: String,
        country: String,
        url: String,
        taxId: String,
        docName: String?,
        docSnippet: String?
    ): AiResult<DueDiligenceReport>

    suspend fun generateBusinessPlan(input: BusinessPlanInput): AiResult<BusinessPlan>

    suspend fun generateSwot(subject: String, industry: String): AiResult<SwotAnalysis>

    suspend fun generateCopilotReply(
        userMessage: String,
        language: AssistantLanguage,
        context: WorkspaceContextSnapshot
    ): AiResult<String>
}

/**
 * Placeholder implementation used when Firebase setup was declined by the user.
 * Returns clearly labeled sample responses without calling a direct Gemini REST API or embedding API keys.
 */
class PlaceholderAiRepository : AiRepository {
    override val isPlaceholderMode: Boolean = true

    override suspend fun analyzeCounterparty(
        company: String,
        country: String,
        url: String,
        taxId: String,
        docName: String?,
        docSnippet: String?
    ): AiResult<DueDiligenceReport> {
        delay(450)
        val matched = SampleData.dueDiligencePresets.find {
            it.company.equals(company.trim(), ignoreCase = true)
        }
        if (matched != null) {
            return AiResult.Success(
                data = matched.copy(
                    attachedDocName = docName ?: matched.attachedDocName,
                    isSampleAiOutput = true
                ),
                isPlaceholderMode = true
            )
        }

        val seed = (company + country + taxId).lowercase()
        val hash = seed.fold(17) { acc, c -> (acc * 31) + c.code }
        val base = 62 + (abs(hash) % 28)
        val legalScore = (base + ((hash % 9) - 3) + if (taxId.isNotBlank()) 4 else -4).coerceIn(48, 97)
        val finScore = (base + (((hash shr 2) % 11) - 5)).coerceIn(45, 96)
        val repScore = (base + (((hash shr 4) % 9) - 2) + if (url.isNotBlank()) 3 else -3).coerceIn(50, 95)
        val scScore = (base + (((hash shr 6) % 10) - 4) + if (docName != null) 3 else 0).coerceIn(46, 94)
        val overall = (legalScore + finScore + repScore + scScore) / 4
        val riskLevel = when {
            overall >= 80 -> "LOW RISK"
            overall >= 62 -> "MODERATE RISK"
            else -> "ELEVATED RISK"
        }

        val docNote = if (docName != null) {
            "Attached document \"$docName\" staged (${if (!docSnippet.isNullOrBlank()) "text preview captured" else "metadata verified"})."
        } else {
            "No supplementary contract attached; sample assessment synthesized from entity parameters."
        }

        val report = DueDiligenceReport(
            id = "sample-${abs(hash)}",
            label = company.take(20),
            company = company.ifBlank { "Target Entity" },
            country = country.ifBlank { "International" },
            url = url.ifBlank { "Not provided" },
            taxId = taxId.ifBlank { "Pending Lookup" },
            score = overall,
            riskLevel = riskLevel,
            summary = "[Sample AI Report] $company ($country) scored $overall/100 ($riskLevel). $docNote Enable Firebase AI Logic for live Gemini counterparty intelligence.",
            legal = RiskPillar(
                title = "Legal & Compliance",
                score = legalScore,
                status = if (legalScore >= 80) "COMPLIANT" else if (legalScore >= 60) "REVIEW" else "FLAGGED",
                findings = listOf(
                    "Registry ID ${taxId.ifBlank { "unconfirmed" }} staged for $country corporate registry verification.",
                    "Automated sanctions & PEP check template applied (zero sample hits).",
                    if (docName != null) "Contractual liability review queued for $docName." else "Obtain certificate of incumbency and authorized signatory list."
                )
            ),
            financial = RiskPillar(
                title = "Financial Stability",
                score = finScore,
                status = if (finScore >= 80) "STABLE" else if (finScore >= 60) "MODERATE" else "CAUTIOUS",
                findings = listOf(
                    "Estimated liquidity aligns with mid-market sector benchmark.",
                    "Tax-standing clearance verification recommended before disbursement.",
                    "FX sensitivity modeled for 12-month counterparty exposure."
                )
            ),
            reputation = RiskPillar(
                title = "Public Sentiment & Reputation",
                score = repScore,
                status = if (repScore >= 80) "POSITIVE" else "NEUTRAL",
                findings = listOf(
                    if (url.isNotBlank()) "Corporate domain ($url) noted for digital footprint verification." else "No URL supplied; request verified corporate web presence.",
                    "Adverse media baseline scan shows no sample systemic flags.",
                    "Request two trade references prior to exclusivity commitments."
                )
            ),
            supplyChain = RiskPillar(
                title = "Supply Chain & Red Flags",
                score = scScore,
                status = if (scScore >= 80) "RESILIENT" else "MONITOR",
                findings = listOf(
                    "Regional logistics & continuity profile modeled for $country.",
                    "Single-point-of-failure check advises dual-sourcing critical deliverables.",
                    "Include SLA breach remediation and cybersecurity addendum."
                )
            ),
            recommendations = listOf(
                if (overall >= 75) "Proceed with standard onboarding for $company under milestone SLA terms."
                else "Require audited statements and milestone escrow prior to onboarding $company.",
                if (taxId.isNotBlank()) "Archive Tax/Reg ID ($taxId) in compliance vault."
                else "Collect certified Tax/Registration Certificate before first invoice.",
                "Connect Firebase AI Logic to unlock live Gemini risk & contract clause analysis."
            ),
            attachedDocName = docName,
            isSampleAiOutput = true
        )

        return AiResult.Success(report, isPlaceholderMode = true)
    }

    override suspend fun generateBusinessPlan(input: BusinessPlanInput): AiResult<BusinessPlan> {
        delay(420)
        val plan = SampleData.buildSampleBusinessPlan(
            id = "sample-plan-${System.currentTimeMillis()}",
            presetLabel = input.name.take(20),
            input = input,
            isSampleAiOutput = true
        )
        return AiResult.Success(plan, isPlaceholderMode = true)
    }

    override suspend fun generateSwot(subject: String, industry: String): AiResult<SwotAnalysis> {
        delay(380)
        val subj = subject.ifBlank { "Strategic Expansion Initiative" }
        val ind = industry.ifBlank { "B2B Enterprise" }
        val strengths = listOf(
            SwotItem(text = "[Sample] Domain agility and focused execution in $ind", impact = SwotImpact.HIGH),
            SwotItem(text = "[Sample] Lean cost structure supporting competitive pricing for $subj", impact = SwotImpact.MED)
        )
        val weaknesses = listOf(
            SwotItem(text = "[Sample] Limited enterprise case studies for Tier-1 $ind buyers", impact = SwotImpact.HIGH),
            SwotItem(text = "[Sample] Manual reporting workflows slowing executive board reviews", impact = SwotImpact.MED)
        )
        val opportunities = listOf(
            SwotItem(text = "[Sample] Rising compliance & automation demand across $ind teams", impact = SwotImpact.HIGH),
            SwotItem(text = "[Sample] Ecosystem co-selling partnerships accelerating distribution", impact = SwotImpact.MED)
        )
        val threats = listOf(
            SwotItem(text = "[Sample] Entrenched incumbent lock-in and lengthy procurement reviews", impact = SwotImpact.HIGH),
            SwotItem(text = "[Sample] Macro budget tightening delaying discretionary $ind spend", impact = SwotImpact.MED)
        )
        val swot = SwotAnalysis(
            id = "sample-swot-${System.currentTimeMillis()}",
            presetLabel = subj.take(20),
            subject = subj,
            industry = ind,
            strengths = strengths,
            weaknesses = weaknesses,
            opportunities = opportunities,
            threats = threats,
            actions = SampleData.synthesizeTowsActions(strengths, weaknesses, opportunities, threats),
            isSampleAiOutput = true
        )
        return AiResult.Success(swot, isPlaceholderMode = true)
    }

    override suspend fun generateCopilotReply(
        userMessage: String,
        language: AssistantLanguage,
        context: WorkspaceContextSnapshot
    ): AiResult<String> {
        delay(320)
        val lower = userMessage.lowercase()
        val dd = context.activeReport
        val bp = context.activePlan
        val swot = context.activeSwot

        val asksSwot = Regex("swot|weak|threat|strength|action|სისუსტ|საფრთხ|ძლიერ|შესაძლ|слаб|угроз|сильн").containsMatchIn(lower) ||
            context.activeModule == AppModuleRoute.SWOT
        val asksBp = Regex("plan|budget|revenue|finance|market|forecast|გეგმ|ბიზნეს|ფინანს|ბიუჯეტ|პროგნოზ|план|бизнес|бюджет|выручк|прогноз").containsMatchIn(lower) ||
            context.activeModule == AppModuleRoute.BUSINESS_PLAN
        val asksDd = Regex("risk|due|diligence|partner|supplier|legal|compliance|რისკ|შემოწმ|კომპან|პარტნიორ|риск|проверк|компан|контрагент").containsMatchIn(lower) ||
            context.activeModule == AppModuleRoute.DILIGENCE

        val reply = when (language) {
            AssistantLanguage.KA -> when {
                asksSwot -> "[სადემო პასუხი · Firebase-ის გარეშე]\nSWOT სტუდია — „${swot.subject}“:\n• ძლიერი მხარეები: ${swot.strengths.size} | სისუსტეები: ${swot.weaknesses.size} | საფრთხეები: ${swot.threats.size}\n• პრიორიტეტული TOWS ნაბიჯი: ${swot.actions.firstOrNull()?.actionItem ?: "განსაზღვრეთ პასუხისმგებელი პირი."}"
                asksBp -> "[სადემო პასუხი · Firebase-ის გარეშე]\nბიზნეს გეგმა — „${bp.input.name}“:\n• ბაზარი: ${bp.input.market}\n• ბიუჯეტი: ${bp.input.budget}\n• შემოსავალი: 1-ლი წელი $${bp.projections.first().revenueThousands}K → მე-3 წელი $${bp.projections.last().revenueThousands}K."
                asksDd -> "[სადემო პასუხი · Firebase-ის გარეშე]\nDue Diligence — ${dd.company} (${dd.country}):\n• ნდობის ინდექსი: ${dd.score}/100 (${dd.riskLevel})\n• სამართლებრივი: ${dd.legal.score}/100 | ფინანსური: ${dd.financial.score}/100 | მიწოდების ჯაჭვი: ${dd.supplyChain.score}/100\n• რეკომენდაცია: ${dd.recommendations.firstOrNull().orEmpty()}"
                else -> "[სადემო პასუხი · Firebase-ის გარეშე]\nმზად ვარ! შეგიძლიათ მკითხოთ ${dd.company}-ის რისკის ქულაზე (${dd.score}/100), ბიზნეს გეგმის პროგნოზზე ან SWOT სისუსტეების მართვაზე."
            }
            AssistantLanguage.RU -> when {
                asksSwot -> "[Демо-ответ · Без Firebase]\nSWOT-студия — «${swot.subject}»:\n• Сильные стороны: ${swot.strengths.size} | Слабые стороны: ${swot.weaknesses.size} | Угрозы: ${swot.threats.size}\n• Приоритетный шаг TOWS: ${swot.actions.firstOrNull()?.actionItem ?: "Назначьте ответственного."}"
                asksBp -> "[Демо-ответ · Без Firebase]\nБизнес-план — «${bp.input.name}»:\n• Рынок: ${bp.input.market}\n• Бюджет: ${bp.input.budget}\n• Прогноз выручки: 1-й год $${bp.projections.first().revenueThousands}K → 3-й год $${bp.projections.last().revenueThousands}K."
                asksDd -> "[Демо-ответ · Без Firebase]\nDue Diligence — ${dd.company} (${dd.country}):\n• Индекс доверия: ${dd.score}/100 (${dd.riskLevel})\n• Право: ${dd.legal.score}/100 | Финансы: ${dd.financial.score}/100 | Поставки: ${dd.supplyChain.score}/100\n• Рекомендация: ${dd.recommendations.firstOrNull().orEmpty()}"
                else -> "[Демо-ответ · Без Firebase]\nГотов к анализу. Спросите об оценке контрагента ${dd.company} (${dd.score}/100), прогнозе бизнес-плана или действиях TOWS."
            }
            AssistantLanguage.EN -> when {
                asksSwot -> "[Sample AI Reply · Firebase Not Connected]\nSWOT Studio — \"${swot.subject}\":\n• Strengths: ${swot.strengths.size} | Weaknesses: ${swot.weaknesses.size} | Threats: ${swot.threats.size}\n• Top TOWS Mitigation: ${swot.actions.firstOrNull()?.actionItem ?: "Assign an executive owner."}"
                asksBp -> "[Sample AI Reply · Firebase Not Connected]\nBusiness Plan — \"${bp.input.name}\":\n• Target Market: ${bp.input.market}\n• Capital Budget: ${bp.input.budget}\n• Revenue Trajectory: Year 1 $${bp.projections.first().revenueThousands}K → Year 3 $${bp.projections.last().revenueThousands}K."
                asksDd -> "[Sample AI Reply · Firebase Not Connected]\nDue Diligence — ${dd.company} (${dd.country}):\n• Overall Trust Score: ${dd.score}/100 (${dd.riskLevel})\n• Legal: ${dd.legal.score}/100 | Financial: ${dd.financial.score}/100 | Supply Chain: ${dd.supplyChain.score}/100\n• Recommendation: ${dd.recommendations.firstOrNull().orEmpty()}"
                else -> "[Sample AI Reply · Firebase Not Connected]\nI am tracking your active workspace (${context.activeModule.label}). Ask me about ${dd.company}'s risk score (${dd.score}/100), business plan projections, or SWOT mitigation actions."
            }
        }
        return AiResult.Success(reply, isPlaceholderMode = true)
    }
}
