package com.example.data

object SampleData {

    val dueDiligencePresets: List<DueDiligenceReport> = listOf(
        DueDiligenceReport(
            id = "caucasus-logistics",
            label = "Caucasus Logistics",
            company = "Caucasus Logistics Group LLC",
            country = "Georgia",
            url = "https://caucasuslogistics.ge",
            taxId = "GE-405291844",
            score = 86,
            riskLevel = "LOW RISK",
            summary = "Established Tbilisi & Poti freight forwarder with clean tax registry, verified UBO filings, and consistent 4-year audited EBITDA growth.",
            legal = RiskPillar(
                title = "Legal & Compliance",
                score = 91,
                status = "COMPLIANT",
                findings = listOf(
                    "Active registration verified in National Agency of Public Registry (Georgia).",
                    "Zero OFAC, EU, or UN sanctions matches across beneficial owners.",
                    "No material commercial litigation recorded in the past 36 months."
                )
            ),
            financial = RiskPillar(
                title = "Financial Stability",
                score = 84,
                status = "STABLE",
                findings = listOf(
                    "Current liquidity ratio at 1.82x; debt-to-equity remains below 0.65x.",
                    "Tax clearance confirmed with Revenue Service (rs.ge) through Q3.",
                    "Moderate FX exposure between GEL/EUR freight settlements."
                )
            ),
            reputation = RiskPillar(
                title = "Public Sentiment & Reputation",
                score = 88,
                status = "POSITIVE",
                findings = listOf(
                    "ISO 9001 & AEO customs certification maintained since 2022.",
                    "94% favorable sentiment across regional B2B trade directories.",
                    "Transparent executive leadership profile and published ESG policy."
                )
            ),
            supplyChain = RiskPillar(
                title = "Supply Chain & Red Flags",
                score = 81,
                status = "LOW EXPOSURE",
                findings = listOf(
                    "Diversified port access via Poti and Batumi terminals.",
                    "Red Flag Check: 28% fleet reliance on one third-party customs broker.",
                    "Cargo insurance coverage verified up to $2.5M per transit."
                )
            ),
            recommendations = listOf(
                "Proceed with standard Master Services Agreement and annual compliance attestation.",
                "Insert dual-broker contingency clause to mitigate single-broker customs dependency.",
                "Denominate long-term SLA penalties in EUR to neutralize FX drift."
            )
        ),
        DueDiligenceReport(
            id = "nordic-precision",
            label = "Nordic Precision AB",
            company = "Nordic Precision Components AB",
            country = "Sweden",
            url = "https://nordicprecision.se",
            taxId = "SE-559104228101",
            score = 92,
            riskLevel = "VERY LOW RISK",
            summary = "Tier-1 Gothenburg industrial components supplier with AAA credit standing, automated ISO compliance, and strong balance sheet.",
            legal = RiskPillar(
                title = "Legal & Compliance",
                score = 95,
                status = "VERIFIED",
                findings = listOf(
                    "Bolagsverket registry active since 2014; clean governance audit.",
                    "Zero IP disputes or labor compliance penalties.",
                    "Full GDPR & EU CSRD readiness attested."
                )
            ),
            financial = RiskPillar(
                title = "Financial Stability",
                score = 93,
                status = "STRONG",
                findings = listOf(
                    "Cash reserves cover 14 months of fixed operating costs.",
                    "Operating margin steady at 17.4% YoY.",
                    "Zero overdue supplier invoices on credit bureaus."
                )
            ),
            reputation = RiskPillar(
                title = "Public Sentiment & Reputation",
                score = 90,
                status = "EXCELLENT",
                findings = listOf(
                    "Long-term vendor to 3 European automotive OEMs.",
                    "Zero adverse press coverage in Nordic financial media.",
                    "Verified Scope 1 & 2 emissions disclosure."
                )
            ),
            supplyChain = RiskPillar(
                title = "Supply Chain & Red Flags",
                score = 89,
                status = "RESILIENT",
                findings = listOf(
                    "Dual manufacturing facilities in Gothenburg and Malmo.",
                    "98.6% on-time-in-full delivery benchmark.",
                    "Tier-2 raw alloy sourcing audited for conflict-mineral compliance."
                )
            ),
            recommendations = listOf(
                "Approve for multi-year preferred supplier framework without escrow holdback.",
                "Negotiate 45-day net payment terms based on strong counterparty liquidity.",
                "Include quarterly raw-material indexation review."
            )
        ),
        DueDiligenceReport(
            id = "apex-maritime",
            label = "Apex Maritime (Alert)",
            company = "Apex Maritime Holdings Ltd",
            country = "Cyprus / Multi-Jurisdiction",
            url = "https://apex-maritime-hold.example",
            taxId = "CY-10394812W",
            score = 44,
            riskLevel = "ELEVATED RISK",
            summary = "Holding entity exhibits opaque layered ownership, delayed statutory financial filings, and multiple sub-charter dispute flags.",
            legal = RiskPillar(
                title = "Legal & Compliance",
                score = 41,
                status = "FLAGGED",
                findings = listOf(
                    "Layered nominee shareholding across two offshore registries.",
                    "One unresolved maritime lien filed in Q1.",
                    "Statutory annual return overdue by 4 months."
                )
            ),
            financial = RiskPillar(
                title = "Financial Stability",
                score = 38,
                status = "VULNERABLE",
                findings = listOf(
                    "Audited statements unavailable for last fiscal year.",
                    "Working capital ratio estimated below 0.9x.",
                    "Elevated short-term factoring usage detected."
                )
            ),
            reputation = RiskPillar(
                title = "Public Sentiment & Reputation",
                score = 52,
                status = "MIXED",
                findings = listOf(
                    "Two carrier forums cite 60+ day payment delays.",
                    "Minimal verifiable executive footprint online.",
                    "Recent domain registration change (11 months ago)."
                )
            ),
            supplyChain = RiskPillar(
                title = "Supply Chain & Red Flags",
                score = 45,
                status = "HIGH RED FLAGS",
                findings = listOf(
                    "Heavy reliance on unvetted spot-market subcontractors.",
                    "No verified cybersecurity or EDI continuity certificate.",
                    "Single-corridor disruption risk without backup routing."
                )
            ),
            recommendations = listOf(
                "Do NOT extend unsecured credit or upfront milestone prepayments.",
                "Require full UBO disclosure certificate and bank letter of credit before contracting.",
                "Conduct enhanced legal counsel review on open maritime lien status."
            )
        ),
        DueDiligenceReport(
            id = "vanguard-cloud",
            label = "Vanguard Cloud",
            company = "Vanguard Cloud Systems Inc.",
            country = "United Kingdom",
            url = "https://vanguardcloud.co.uk",
            taxId = "UK-11849203",
            score = 76,
            riskLevel = "MODERATE RISK",
            summary = "Fast-growing London B2B SaaS provider with strong product traction and SOC2 security, tempered by growth burn rate.",
            legal = RiskPillar(
                title = "Legal & Compliance",
                score = 86,
                status = "COMPLIANT",
                findings = listOf(
                    "Companies House filings current and clean.",
                    "SOC2 Type II & ISO 27001 certifications active.",
                    "Standard UK ICO data processing addendum available."
                )
            ),
            financial = RiskPillar(
                title = "Financial Stability",
                score = 63,
                status = "GROWTH BURN",
                findings = listOf(
                    "Series A runway estimated at 15 months.",
                    "ARR growing 68% YoY, net margin currently -14%.",
                    "No long-term secured debt encumbrances."
                )
            ),
            reputation = RiskPillar(
                title = "Public Sentiment & Reputation",
                score = 82,
                status = "POSITIVE",
                findings = listOf(
                    "4.6/5 enterprise rating across verified G2 reviews.",
                    "Backed by two institutional European VC funds.",
                    "Rapid engineering hiring indicates product momentum."
                )
            ),
            supplyChain = RiskPillar(
                title = "Supply Chain & Red Flags",
                score = 74,
                status = "LOW-MOD",
                findings = listOf(
                    "Multi-region AWS eu-west / eu-central failover active.",
                    "Minor vendor lock-in risk on proprietary data connectors.",
                    "Source code escrow option available upon enterprise request."
                )
            ),
            recommendations = listOf(
                "Include source-code escrow clause for mission-critical SaaS deployment.",
                "Cap upfront annual prepayment or tie to quarterly SLA uptime milestones.",
                "Monitor Series B financing close within next 9 months."
            )
        )
    )

    val revenueModels: List<String> = listOf(
        "Managed Logistics Retainer + Per-Shipment Fee",
        "B2B SaaS Subscription + Usage Tier",
        "Enterprise Licensing + Implementation Services",
        "Marketplace Take-Rate + Verification Fees"
    )

    val executionTimelines: List<String> = listOf(
        "12 Months (Rapid Launch)",
        "24 Months (Regional Scale)",
        "36 Months (Enterprise Expansion)"
    )

    val businessPlanPresets: List<BusinessPlan> = listOf(
        buildSampleBusinessPlan(
            id = "cold-chain",
            presetLabel = "Cold-Chain Corridor",
            input = BusinessPlanInput(
                name = "Black Sea Cold-Chain Corridor Platform",
                market = "Georgia, Armenia & EU Perishable Exporters",
                budget = "$480,000 USD",
                revenueModel = "Managed Logistics Retainer + Per-Shipment Fee",
                timeline = "36 Months (Enterprise Expansion)",
                notes = "IoT temperature telemetry + automated Poti/Batumi customs pre-clearance."
            ),
            isSampleAiOutput = false
        ),
        buildSampleBusinessPlan(
            id = "compliance-saas",
            presetLabel = "B2B Compliance SaaS",
            input = BusinessPlanInput(
                name = "VerveKYB Automated Vendor Screening",
                market = "Mid-Market European Banks & Procurement Teams",
                budget = "$250,000 USD",
                revenueModel = "B2B SaaS Subscription + Usage Tier",
                timeline = "24 Months (Regional Scale)",
                notes = "API-first KYB verification across 42 Eurasian & EU corporate registries."
            ),
            isSampleAiOutput = false
        ),
        buildSampleBusinessPlan(
            id = "microgrid",
            presetLabel = "Commercial Microgrid",
            input = BusinessPlanInput(
                name = "Alpine Industrial Solar & Storage Microgrid",
                market = "Hospitality & Light Manufacturing in South Caucasus",
                budget = "$1,200,000 USD",
                revenueModel = "Enterprise Licensing + Implementation Services",
                timeline = "36 Months (Enterprise Expansion)",
                notes = "Peak-shaving lithium storage reducing industrial tariff spikes by 34%."
            ),
            isSampleAiOutput = false
        )
    )

    fun buildSampleBusinessPlan(
        id: String,
        presetLabel: String,
        input: BusinessPlanInput,
        isSampleAiOutput: Boolean
    ): BusinessPlan {
        val y1Rev = when {
            input.budget.contains("1,200") -> 820
            input.budget.contains("480") -> 410
            else -> 290
        }
        val y2Rev = (y1Rev * 2.35).toInt()
        val y3Rev = (y2Rev * 2.05).toInt()

        val prefix = if (isSampleAiOutput) "[Sample Plan — Enable Firebase for Gemini AI]\n" else ""

        return BusinessPlan(
            id = id,
            presetLabel = presetLabel,
            input = input,
            projections = listOf(
                YearlyProjection("Year 1", y1Rev, (y1Rev * 1.12).toInt()),
                YearlyProjection("Year 2", y2Rev, (y2Rev * 0.74).toInt()),
                YearlyProjection("Year 3", y3Rev, (y3Rev * 0.62).toInt())
            ),
            sections = listOf(
                BusinessPlanSection(
                    id = "exec",
                    title = "1. Executive Summary",
                    body = "${prefix}${input.name} targets high-margin B2B demand across ${input.market} with an initial capitalization of ${input.budget}. Utilizing a ${input.revenueModel} model over a ${input.timeline} roadmap, the venture resolves acute operational fragmentation.\n\nCore Thesis: ${input.notes.ifBlank { "Deliver automated reliability, verifiable compliance, and measurable ROI within 90 days of enterprise onboarding." }}"
                ),
                BusinessPlanSection(
                    id = "market",
                    title = "2. Market Opportunity",
                    body = "Target Segment: ${input.market}.\n• Total Addressable Market (TAM): Growing at 14.2% CAGR driven by cross-border digitization and stricter audit mandates.\n• Serviceable Obtainable Market (SOM): Initial wedge targets 45–80 mid-market enterprise accounts over the first 18 months.\n• Customer Pain Point: Legacy manual workflows create 18–25% cost leakage and delayed counterparty turnaround."
                ),
                BusinessPlanSection(
                    id = "value",
                    title = "3. Value Proposition",
                    body = "${input.name} replaces fragmented spreadsheets and opaque brokers with a unified, audit-ready platform:\n• 60% faster execution cycle from onboarding to settlement.\n• Built-in risk telemetry and standardized reporting.\n• Transparent ${input.revenueModel} pricing aligned directly with customer throughput."
                ),
                BusinessPlanSection(
                    id = "gtm",
                    title = "4. Go-To-Market Strategy",
                    body = "• Phase 1 (Months 1–6): Founder-led enterprise pilots with 5 anchor design partners across ${input.market}.\n• Phase 2 (Months 7–18): Channel alliances with regional chambers of commerce, legal advisories, and ERP integrators.\n• Phase 3 (Months 19+): Inbound thought-leadership engine, benchmark reports, and multi-jurisdiction account expansion."
                ),
                BusinessPlanSection(
                    id = "ops",
                    title = "5. Operations & Governance",
                    body = "• Core Team Allocation: Product/Engineering (40%), Commercial & Partnerships (35%), Compliance/Risk & Ops (25%).\n• Capital Deployment (${input.budget}): 45% platform build & infrastructure, 35% commercial acquisition, 20% working capital reserve.\n• Risk Controls: Strict counterparty KYB screening, quarterly financial variance reviews, and ISO-aligned data governance."
                ),
                BusinessPlanSection(
                    id = "milestones",
                    title = "6. Financial Projections & Milestones",
                    body = "• Milestone Q2: MVP validation & first 3 paying enterprise contracts.\n• Milestone Q4: Projected Year 1 Revenue of \$${y1Rev}K; positive gross-margin unit economics.\n• Milestone Y2: Break-even crossed in Q6; Year 2 Revenue reaches \$${y2Rev}K.\n• Milestone Y3: Regional market leadership with \$${y3Rev}K revenue and ~38% operating margin."
                )
            ),
            isSampleAiOutput = isSampleAiOutput
        )
    }

    val swotPresets: List<SwotAnalysis> = listOf(
        run {
            val strengths = listOf(
                SwotItem(text = "Proprietary multi-registry KYB verification engine with <2s API latency", impact = SwotImpact.HIGH),
                SwotItem(text = "65% lower engineering cost base with senior bilingual talent", impact = SwotImpact.HIGH),
                SwotItem(text = "ISO 27001 readiness and clean founding cap table", impact = SwotImpact.MED)
            )
            val weaknesses = listOf(
                SwotItem(text = "Limited enterprise brand recognition in Western European markets", impact = SwotImpact.HIGH),
                SwotItem(text = "Small customer-success team for complex 24/7 SLA onboarding", impact = SwotImpact.MED),
                SwotItem(text = "Single-cloud region deployment creating EU data residency friction", impact = SwotImpact.HIGH)
            )
            val opportunities = listOf(
                SwotItem(text = "EU AMLD6 & supply-chain due diligence mandates accelerating procurement demand", impact = SwotImpact.HIGH),
                SwotItem(text = "Strategic co-selling alliances with regional audit & legal advisories", impact = SwotImpact.MED),
                SwotItem(text = "Underserved mid-market segment priced out by Tier-1 legacy incumbents", impact = SwotImpact.HIGH)
            )
            val threats = listOf(
                SwotItem(text = "Aggressive bundling discounts from entrenched US/EU compliance incumbents", impact = SwotImpact.HIGH),
                SwotItem(text = "Rapidly shifting cross-border privacy & AI Act regulatory obligations", impact = SwotImpact.MED),
                SwotItem(text = "Extended 6–9 month enterprise procurement cycles straining cash runway", impact = SwotImpact.HIGH)
            )
            SwotAnalysis(
                id = "eu-saas",
                presetLabel = "B2B SaaS Expansion",
                subject = "Regional SaaS Expansion into EU & Caucasus",
                industry = "Enterprise FinTech & Compliance",
                strengths = strengths,
                weaknesses = weaknesses,
                opportunities = opportunities,
                threats = threats,
                actions = synthesizeTowsActions(strengths, weaknesses, opportunities, threats)
            )
        },
        run {
            val strengths = listOf(
                SwotItem(text = "Direct multimodal rail-to-port connectivity across Poti & Tbilisi", impact = SwotImpact.HIGH),
                SwotItem(text = "Automated digital customs pre-clearance cutting dwell time by 32%", impact = SwotImpact.HIGH)
            )
            val weaknesses = listOf(
                SwotItem(text = "Seasonal port congestion bottlenecks during Q4 harvest peaks", impact = SwotImpact.HIGH),
                SwotItem(text = "High capital expenditure required for cold-storage expansion", impact = SwotImpact.MED)
            )
            val opportunities = listOf(
                SwotItem(text = "Growing East-West Eurasian freight rerouting volume", impact = SwotImpact.HIGH),
                SwotItem(text = "Green-corridor EBRD/IFC infrastructure co-financing facilities", impact = SwotImpact.MED)
            )
            val threats = listOf(
                SwotItem(text = "FX volatility across transit currencies impacting margin predictability", impact = SwotImpact.MED),
                SwotItem(text = "Tariff policy shifts across neighboring transit jurisdictions", impact = SwotImpact.HIGH)
            )
            SwotAnalysis(
                id = "supply-hub",
                presetLabel = "Trade & Logistics Hub",
                subject = "Middle Corridor Freight & Customs Hub",
                industry = "Cross-Border Logistics",
                strengths = strengths,
                weaknesses = weaknesses,
                opportunities = opportunities,
                threats = threats,
                actions = synthesizeTowsActions(strengths, weaknesses, opportunities, threats)
            )
        }
    )

    fun synthesizeTowsActions(
        strengths: List<SwotItem>,
        weaknesses: List<SwotItem>,
        opportunities: List<SwotItem>,
        threats: List<SwotItem>
    ): List<TowsAction> {
        val actions = mutableListOf<TowsAction>()
        weaknesses.forEachIndexed { idx, w ->
            val opp = opportunities.getOrNull(idx % opportunities.size.coerceAtLeast(1))
            val snippet = w.text.take(44) + if (w.text.length > 44) "…" else ""
            val actionText = if (opp != null) {
                val oppSnippet = opp.text.take(38) + if (opp.text.length > 38) "…" else ""
                "Bridge gap via \"$oppSnippet\" with dedicated partner sprint."
            } else {
                "Establish 60-day remediation milestone and assign executive owner."
            }
            actions += TowsAction(
                sourceFactor = "WEAKNESS: $snippet",
                actionItem = actionText,
                owner = if (idx % 2 == 0) "VP Operations" else "Head of Strategy",
                priority = w.impact,
                status = ActionStatus.PLANNED
            )
        }
        threats.forEachIndexed { idx, t ->
            val str = strengths.getOrNull(idx % strengths.size.coerceAtLeast(1))
            val snippet = t.text.take(44) + if (t.text.length > 44) "…" else ""
            val actionText = if (str != null) {
                val strSnippet = str.text.take(38) + if (str.text.length > 38) "…" else ""
                "Deploy strength (\"$strSnippet\") as defensive moat & lock multi-year SLAs."
            } else {
                "Implement quarterly risk hedge and contingency playbook."
            }
            actions += TowsAction(
                sourceFactor = "THREAT: $snippet",
                actionItem = actionText,
                owner = if (idx % 2 == 0) "Chief Risk Officer" else "Commercial Lead",
                priority = t.impact,
                status = ActionStatus.IN_PROGRESS
            )
        }
        return actions
    }
}
