(() => {
  "use strict";

  // ============================================================================
  // STATE & CONSTANTS
  // ============================================================================
  const THEME_ORDER = ["dark-gray", "white", "gray", "black"];
  const THEME_LABELS = {
    "dark-gray": "BG: Dark Gray",
    "white": "BG: White",
    "gray": "BG: Gray",
    "black": "BG: Black"
  };

  const LANG_META = {
    "en-US": {
      short: "EN",
      ready: "Ready",
      listening: "Listening (EN)...",
      thinking: "Analyzing...",
      speaking: "Speaking (EN)...",
      textOnly: "Text-Only Mode",
      voiceOn: "Voice-Enabled Mode",
      speakOff: "AI Speak: OFF",
      speakOn: "AI Speak: ON",
      placeholder: "Ask about risk score, plan, or SWOT...",
      send: "Send",
      greeting: "[Sample AI Mode] Executive Copilot ready. Ask me to summarize the active Due Diligence scan, refine your Business Plan economics, or synthesize SWOT mitigations.",
      suggestions: [
        "Summarize partner risk score",
        "Stress-test 3-year margins",
        "Prioritize top SWOT mitigation"
      ],
      noMicBrowser: "Browser speech recognition is unavailable here. Please type your message or use the Android app microphone.",
      noTtsBrowser: "No native TTS voice pack available for en-US — reply delivered as text."
    },
    "ka-GE": {
      short: "KA",
      ready: "მზადაა",
      listening: "გისმენთ (KA)...",
      thinking: "ანალიზი...",
      speaking: "ხმოვანი პასუხი (KA)...",
      textOnly: "მხოლოდ ტექსტური რეჟიმი",
      voiceOn: "ხმოვანი რეჟიმი ჩართულია",
      speakOff: "ხმა: გამორთ.",
      speakOn: "ხმა: ჩართ.",
      placeholder: "იკითხეთ რისკ-ქულა, ბიზნეს გეგმა ან SWOT...",
      send: "გაგზავნა",
      greeting: "[სადემონსტრაციო AI რეჟიმი] სტრატეგიული ასისტენტი მზადაა. შემიძლია გავაანალიზო პარტნიორის რისკები, დავხვეწო ბიზნეს გეგმა ან შევადგინო SWOT სამოქმედო ნაბიჯები.",
      suggestions: [
        "შეაჯამე პარტნიორის რისკ-ქულა",
        "შეაფასე 3-წლიანი ფინანსური პროგნოზი",
        "რა არის მთავარი SWOT რისკი?"
      ],
      noMicBrowser: "ამ ბრაუზერში ხმოვანი ამოცნობა მიუწვდომელია. გთხოვთ გამოიყენოთ ტექსტური ველი.",
      noTtsBrowser: "ქართული (ka-GE) ხმოვანი სინთეზის პაკეტი არ მოიძებნა — პასუხი ნაჩვენებია ტექსტურად."
    },
    "ru-RU": {
      short: "RU",
      ready: "Готов",
      listening: "Слушаю (RU)...",
      thinking: "Анализ...",
      speaking: "Озвучивание (RU)...",
      textOnly: "Текстовый режим",
      voiceOn: "Голос включён",
      speakOff: "Голос: ВЫКЛ",
      speakOn: "Голос: ВКЛ",
      placeholder: "Спросите про риски, бизнес-план или SWOT...",
      send: "Отправить",
      greeting: "[Демо-режим ИИ] Стратегический ассистент готов. Могу разобрать отчёт Due Diligence, скорректировать финансовую модель плана или предложить шаги по SWOT.",
      suggestions: [
        "Оцени текущий риск партнёра",
        "Проверь маржинальность на 3 года",
        "Главный шаг снижения угроз SWOT"
      ],
      noMicBrowser: "Распознавание речи недоступно в этом браузере. Используйте текстовый ввод.",
      noTtsBrowser: "Голосовой пакет (ru-RU) не найден — ответ представлен в текстовом виде."
    }
  };

  // ============================================================================
  // PRESET DEMO DATA
  // ============================================================================
  const DD_PRESETS = [
    {
      id: "caucasus-logistics",
      label: "Caucasus Logistics LLC",
      company: "Caucasus Logistics Group LLC",
      country: "Georgia",
      url: "https://caucasuslogistics.ge",
      taxId: "GE-405291844",
      documentName: "2025_MSA_Freight_Draft.pdf",
      overallScore: 84,
      riskLevel: "LOW RISK · VERIFIED PARTNER",
      summary: "Strong corporate standing in Tbilisi registry with audited IFRS statements, clean beneficial ownership disclosure, and diversified Black Sea port redundancy.",
      pillars: [
        { name: "Legal & Compliance", score: 88, status: "COMPLIANT", findings: ["Active registration since 2016; UBO fully disclosed (2 principals).", "Zero international sanctions, PEP hits, or tax liens detected.", "ISO 9001 & customs brokerage licenses verified through 2027."] },
        { name: "Financial Stability", score: 82, status: "HEALTHY", findings: ["Current ratio 1.9x; debt-to-equity conservative at 0.42.", "3-year revenue CAGR +18.4% backed by transit contracts.", "Audited cash reserve covers 5.5 months of fixed opex."] },
        { name: "Public Sentiment & Reputation", score: 85, status: "POSITIVE", findings: ["Zero unresolved labor disputes or regulatory fines in 36 months.", "Trade credit bureaus report Net-30 invoices settled in 24 days avg.", "Strong institutional references across EU-Caucasus corridors."] },
        { name: "Supply Chain & Red Flags", score: 79, status: "LOW EXPOSURE", findings: ["Dual-port routing (Poti & Batumi) mitigates single-terminal delays.", "Minor concentration: 34% fleet leased via single regional lessor.", "Cybersecurity SLA clause recommended in Section 9 of draft MSA."] }
      ],
      recommendations: [
        "Approve onboarding under standard Net-30 payment terms.",
        "Insert Force Majeure & alternative rail-corridor SLA addendum.",
        "Schedule semi-annual UBO and customs bond re-verification."
      ]
    },
    {
      id: "nordic-grid",
      label: "Nordic Grid Energy AB",
      company: "Nordic Grid Energy AB",
      country: "Sweden",
      url: "https://nordicgrid.se",
      taxId: "SE-5591024481",
      documentName: "Grid_Hardware_Supply_Schedule.docx",
      overallScore: 91,
      riskLevel: "MINIMAL RISK · TIER-1 SUPPLIER",
      summary: "AAA-rated Stockholm industrial supplier with transparent governance, sovereign energy clientele, and robust multi-tier component traceability.",
      pillars: [
        { name: "Legal & Compliance", score: 95, status: "VERIFIED", findings: ["Bolagsverket filings up-to-date; statutory audit signed by Tier-1 firm.", "Full EU CSRD & RoHS environmental compliance certified.", "Zero litigation exposure across EU courts."] },
        { name: "Financial Stability", score: 92, status: "FORTRESS", findings: ["EBITDA margin 21.6%; investment-grade credit covenant headroom.", "Backlog covers 19 months of factory capacity."] },
        { name: "Public Sentiment & Reputation", score: 89, status: "EXCELLENT", findings: ["98.4% on-time delivery score across Nordic utility tenders.", "High ESG transparency and verified whistleblowing channel."] },
        { name: "Supply Chain & Red Flags", score: 87, status: "RESILIENT", findings: ["Dual-sourced copper and silicon sub-assemblies in EU/EFTA.", "Long lead-time transformers (18 wks) require rolling forecast lock."] }
      ],
      recommendations: [
        "Eligible for multi-year Master Supply Agreement & volume rebate.",
        "Lock Q3/Q4 transformer buffer allocation 120 days ahead."
      ]
    },
    {
      id: "meridian-agro",
      label: "Eurasia Agro Trading",
      company: "Eurasia Agro Trading FZE",
      country: "UAE / Transit Hub",
      url: "https://eurasia-agro-trade.example",
      taxId: "AE-FZ-889120",
      documentName: "Export_Offtake_TermSheet.txt",
      overallScore: 54,
      riskLevel: "ELEVATED RISK · ENHANCED DD REQUIRED",
      summary: "Free-zone intermediary showing rapid turnover growth but opaque upstream sourcing, compressed working capital, and nested holding ownership.",
      pillars: [
        { name: "Legal & Compliance", score: 52, status: "REVIEW", findings: ["Entity incorporated 14 months ago under nominee director arrangement.", "Ultimate Beneficial Owner holds 2 offshore BVI layers requiring notarized KYC.", "Sanctions screening negative, but dual-use transit documentation incomplete."] },
        { name: "Financial Stability", score: 49, status: "TIGHT LIQUIDITY", findings: ["Financials unaudited management accounts only; quick ratio 0.88x.", "High reliance on short-term trade finance lines."] },
        { name: "Public Sentiment & Reputation", score: 61, status: "MIXED", findings: ["Limited public footprint; 2 minor customs demurrage disputes resolved late."] },
        { name: "Supply Chain & Red Flags", score: 54, status: "MODERATE-HIGH", findings: ["Sub-tier farm origins unverified in submitted term sheet.", "Requires pre-shipment SGS inspection and irrevocable LC."] }
      ],
      recommendations: [
        "Hold direct credit; require confirmed Irrevocable Letter of Credit (LC).",
        "Mandate certified UBO passport + apostilled cap-table before signing.",
        "Require independent pre-shipment SGS quantity & origin inspection."
      ]
    },
    {
      id: "vertex-cloud",
      label: "Vertex Cloud Security",
      company: "Vertex Cloud Security GmbH",
      country: "Germany",
      url: "https://vertexsecurity.de",
      taxId: "DE-298441023",
      documentName: "SOC2_TypeII_Summary.pdf",
      overallScore: 76,
      riskLevel: "MODERATE-LOW · CONDITIONAL PASS",
      summary: "Technically mature Berlin cybersecurity SaaS vendor with strong SOC 2 Type II posture, balanced by high customer concentration.",
      pillars: [
        { name: "Legal & Compliance", score: 86, status: "GDPR READY", findings: ["Handelsregister Berlin verified; ISO 27001 & SOC 2 Type II active.", "DPA aligns with EU Standard Contractual Clauses (SCC)."] },
        { name: "Financial Stability", score: 68, status: "GROWTH STAGE", findings: ["Series B runway estimated at 16 months at current burn.", "Annual recurring revenue growing 42% YoY with 114% net retention."] },
        { name: "Public Sentiment & Reputation", score: 81, status: "STRONG", findings: ["Zero disclosed data breaches; 4.7/5 enterprise peer ratings."] },
        { name: "Supply Chain & Red Flags", score: 70, status: "CONCENTRATION", findings: ["Single cloud region dependency (eu-central-1) without cold-standby escrow.", "Key-person risk around two founding cryptography architects."] }
      ],
      recommendations: [
        "Proceed with SaaS procurement; include source-code & key escrow clause.",
        "Request quarterly runway certification & multi-region failover SLA."
      ]
    }
  ];

  const BP_PRESETS = [
    {
      id: "cold-chain",
      label: "Black Sea Cold-Chain",
      name: "Black Sea Cold-Chain Corridor",
      market: "Caucasus & EU Agribusiness Exporters",
      budget: "$450,000 USD",
      revenue: "Managed Logistics Retainer + Per-Shipment Fee",
      timeline: "36 Months (Enterprise Expansion)",
      notes: "IoT-monitored refrigerated containers linking Tbilisi/Batumi hubs to Constanta & Rotterdam with automated customs pre-clearance."
    },
    {
      id: "kyb-saas",
      label: "KYB Compliance SaaS",
      name: "VeritasFlow Automated KYB & Supplier Audit",
      market: "Mid-Market EU & MENA Procurement Teams",
      budget: "$280,000 USD",
      revenue: "B2B SaaS Subscription + Usage Tier",
      timeline: "24 Months (Regional Scale)",
      notes: "API-first registry aggregation across 42 jurisdictions with automated UBO graph detection and audit-ready PDF reports."
    },
    {
      id: "industrial-iot",
      label: "GridSense Predictive Maint.",
      name: "GridSense Substation Telemetry Platform",
      market: "Regional Energy Utilities & Industrial Parks",
      budget: "$620,000 USD",
      revenue: "Enterprise Licensing + Implementation Services",
      timeline: "36 Months (Enterprise Expansion)",
      notes: "Zero-downtime acoustic/thermal sensors reducing unplanned transformer outages by 38%."
    }
  ];

  const SWOT_PRESETS = [
    {
      id: "eu-caucasus-saas",
      label: "EU/Caucasus B2B SaaS",
      subject: "Regional SaaS Expansion into EU & Caucasus",
      industry: "Enterprise FinTech & Compliance",
      quadrants: {
        strengths: [
          { text: "Native multilingual support (EN / KA / RU) lowers regional onboarding friction", impact: "HIGH" },
          { text: "Modular zero-trust architecture audited for GDPR & ISO 27001 readiness", impact: "HIGH" },
          { text: "72% gross margin enables competitive enterprise pilot pricing", impact: "MED" }
        ],
        weaknesses: [
          { text: "Limited direct enterprise sales presence in Western EU capitals", impact: "HIGH" },
          { text: "Heavy engineering bandwidth committed to custom legacy ERP connectors", impact: "MED" },
          { text: "Brand awareness trails incumbent US/UK risk platforms", impact: "MED" }
        ],
        opportunities: [
          { text: "EU CSDDD & supply-chain transparency mandates driving mandatory vendor audits", impact: "HIGH" },
          { text: "Middle Corridor logistics boom creating cross-border KYB demand", impact: "HIGH" },
          { text: "Co-sell alliances with Tier-2 regional audit & legal consultancies", impact: "MED" }
        ],
        threats: [
          { text: "Incumbent compliance suites bundling basic screening at near-zero marginal price", impact: "HIGH" },
          { text: "Divergent cross-border data residency regulations increasing hosting overhead", impact: "MED" },
          { text: "Extended 6–9 month enterprise procurement cycles compressing cash flow", impact: "MED" }
        ]
      }
    },
    {
      id: "supply-hub",
      label: "Cross-Border Logistics Hub",
      subject: "Tbilisi Multimodal Consolidation Terminal",
      industry: "Cross-Border Freight & Warehousing",
      quadrants: {
        strengths: [
          { text: "Strategic highway & rail junction reducing transit dwell time by 22%", impact: "HIGH" },
          { text: "Bonded customs warehouse licensing already secured", impact: "HIGH" }
        ],
        weaknesses: [
          { text: "High upfront capex required for automated cold-storage bays", impact: "HIGH" },
          { text: "Dependence on third-party drayage carriers during peak Q4 harvest", impact: "MED" }
        ],
        opportunities: [
          { text: "Nearshoring shift expanding East-West containerized cargo volume", impact: "HIGH" },
          { text: "Value-added customs kitting & quality verification services", impact: "MED" }
        ],
        threats: [
          { text: "Port congestion & seasonal Black Sea weather disruptions", impact: "HIGH" },
          { text: "Fuel price volatility compressing fixed-rate annual contracts", impact: "MED" }
        ]
      }
    }
  ];

  // ============================================================================
  // APPLICATION STATE
  // ============================================================================
  const state = {
    theme: "dark-gray",
    activeModule: "overview",
    moduleHistory: ["overview"],
    carouselIndex: 0,
    ddReport: null,
    ddFileSnippet: "",
    ddFileName: "",
    bpPlan: null,
    bpEditAll: false,
    swot: {
      subject: SWOT_PRESETS[0].subject,
      industry: SWOT_PRESETS[0].industry,
      quadrants: deepClone(SWOT_PRESETS[0].quadrants),
      actions: []
    },
    chat: {
      open: false,
      docked: false,
      lang: "en-US",
      voiceOutputEnabled: false, // STRICTLY OFF BY DEFAULT
      listening: false,
      speaking: false,
      messages: []
    }
  };

  function deepClone(obj) {
    return JSON.parse(JSON.stringify(obj));
  }

  function escapeHtml(str) {
    return String(str ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function hasNativeBridge() {
    return typeof window.AndroidBridge === "object" && window.AndroidBridge !== null;
  }

  // ============================================================================
  // TOAST & CLIPBOARD / EXPORT HELPERS
  // ============================================================================
  let toastTimer = null;
  function showToast(msg) {
    const el = document.getElementById("toast");
    if (!el) return;
    el.textContent = msg;
    el.classList.add("show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.remove("show"), 2600);
  }

  async function copyToClipboard(text, successMsg) {
    if (hasNativeBridge() && typeof window.AndroidBridge.copyText === "function") {
      try {
        window.AndroidBridge.copyText(text);
        showToast(successMsg);
        return;
      } catch (_) {}
    }
    try {
      if (navigator.clipboard && navigator.clipboard.writeText) {
        await navigator.clipboard.writeText(text);
      } else {
        const ta = document.createElement("textarea");
        ta.value = text;
        ta.style.position = "fixed";
        ta.style.opacity = "0";
        document.body.appendChild(ta);
        ta.select();
        document.execCommand("copy");
        document.body.removeChild(ta);
      }
      showToast(successMsg);
    } catch (_) {
      showToast("Copy unavailable — select text manually.");
    }
  }

  function exportTextOrFile(filename, content, mimeType) {
    if (hasNativeBridge() && typeof window.AndroidBridge.shareText === "function") {
      try {
        window.AndroidBridge.shareText(filename, content);
        showToast(`Exported ${filename}`);
        return;
      } catch (_) {}
    }
    try {
      const blob = new Blob([content], { type: mimeType });
      const url = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = filename;
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      setTimeout(() => URL.revokeObjectURL(url), 500);
      showToast(`Downloaded ${filename}`);
    } catch (_) {
      copyToClipboard(content, `${filename} copied to clipboard.`);
    }
  }

  // ============================================================================
  // THEME SWITCHER (DARK GRAY DEFAULT -> WHITE -> GRAY -> BLACK)
  // ============================================================================
  function applyTheme(themeName) {
    if (!THEME_ORDER.includes(themeName)) themeName = "dark-gray";
    state.theme = themeName;
    document.documentElement.setAttribute("data-theme", themeName);
    const label = document.getElementById("bgSwitchLabel");
    if (label) label.textContent = THEME_LABELS[themeName];
    try {
      localStorage.setItem("strategy_hub_theme", themeName);
    } catch (_) {}
  }

  function initThemeSwitcher() {
    let saved = "dark-gray";
    try {
      const stored = localStorage.getItem("strategy_hub_theme");
      if (stored && THEME_ORDER.includes(stored)) saved = stored;
    } catch (_) {}
    applyTheme(saved);

    const btn = document.getElementById("bgSwitchBtn");
    if (btn) {
      btn.addEventListener("click", () => {
        const idx = THEME_ORDER.indexOf(state.theme);
        const next = THEME_ORDER[(idx + 1) % THEME_ORDER.length];
        applyTheme(next);
        showToast(`Theme switched to ${THEME_LABELS[next].replace("BG: ", "")}`);
      });
    }
  }

  // ============================================================================
  // INTERACTIVE TEXT: 20% ENLARGE ON HOVER/POINT/HOLD + CLICK CYCLES COLOR
  // ============================================================================
  function initInteractiveTextDelegation() {
    document.addEventListener("click", (event) => {
      const target = event.target.closest(".interactive-text");
      if (!target) return;
      const current = parseInt(target.getAttribute("data-color-step") || "0", 10);
      const next = (current + 1) % 4;
      if (next === 0) {
        target.removeAttribute("data-color-step");
      } else {
        target.setAttribute("data-color-step", String(next));
      }
    });
  }

  // ============================================================================
  // NAVIGATION & 3D TILT & CAROUSEL
  // ============================================================================
  function switchModule(moduleName, pushHistory = true) {
    const panels = document.querySelectorAll(".module-panel");
    const targetPanel = document.getElementById(`panel-${moduleName}`);
    if (!targetPanel) return;

    panels.forEach((p) => p.classList.remove("active"));
    targetPanel.classList.add("active");

    document.querySelectorAll(".nav-tab").forEach((tab) => {
      tab.classList.toggle("active", tab.getAttribute("data-nav") === moduleName);
    });

    const nav = document.getElementById("mainNav");
    const menuBtn = document.getElementById("mobileMenuBtn");
    if (nav) nav.classList.remove("mobile-open");
    if (menuBtn) menuBtn.setAttribute("aria-expanded", "false");

    if (pushHistory && state.activeModule !== moduleName) {
      state.moduleHistory.push(moduleName);
    }
    state.activeModule = moduleName;

    const ctxLabel = document.getElementById("chatContextLabel");
    const names = {
      overview: "Context: Overview",
      diligence: "Context: Due Diligence",
      "business-plan": "Context: Business Plan",
      swot: "Context: SWOT Studio"
    };
    if (ctxLabel) ctxLabel.textContent = names[moduleName] || "Context: Strategy Hub";
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function initNavigation() {
    document.addEventListener("click", (e) => {
      const navTrigger = e.target.closest("[data-nav]");
      if (navTrigger) {
        switchModule(navTrigger.getAttribute("data-nav"));
      }
    });

    const menuBtn = document.getElementById("mobileMenuBtn");
    const mainNav = document.getElementById("mainNav");
    if (menuBtn && mainNav) {
      menuBtn.addEventListener("click", () => {
        const open = mainNav.classList.toggle("mobile-open");
        menuBtn.setAttribute("aria-expanded", String(open));
      });
    }
  }

  function initTiltCards() {
    const prefersReduced = window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    if (prefersReduced) return;

    document.querySelectorAll("[data-tilt]").forEach((card) => {
      card.addEventListener("pointermove", (e) => {
        if (e.pointerType === "touch") return;
        const rect = card.getBoundingClientRect();
        if (!rect.width || !rect.height) return;
        const x = (e.clientX - rect.left) / rect.width - 0.5;
        const y = (e.clientY - rect.top) / rect.height - 0.5;
        const rx = (-y * 7).toFixed(2);
        const ry = (x * 8).toFixed(2);
        card.style.transform = `perspective(1000px) rotateX(${rx}deg) rotateY(${ry}deg) translateZ(2px)`;
      });
      card.addEventListener("pointerleave", () => {
        card.style.transform = "";
      });
    });
  }

  function initCarousel() {
    const track = document.getElementById("carouselTrack");
    const dots = document.querySelectorAll(".carousel-dot");
    const total = dots.length || 3;

    function goToSlide(idx) {
      state.carouselIndex = (idx + total) % total;
      if (track) {
        track.style.transform = `translateX(-${state.carouselIndex * 100}%)`;
      }
      dots.forEach((d, i) => d.classList.toggle("active", i === state.carouselIndex));
    }

    const prevBtn = document.getElementById("prevSlideBtn");
    const nextBtn = document.getElementById("nextSlideBtn");
    if (prevBtn) prevBtn.addEventListener("click", () => goToSlide(state.carouselIndex - 1));
    if (nextBtn) nextBtn.addEventListener("click", () => goToSlide(state.carouselIndex + 1));
    dots.forEach((dot) => {
      dot.addEventListener("click", () => {
        const idx = parseInt(dot.getAttribute("data-slide") || "0", 10);
        goToSlide(idx);
      });
    });
  }

  // ============================================================================
  // MODULE 1: DUE DILIGENCE SCANNER
  // ============================================================================
  function hashSeed(text) {
    let h = 2166136261;
    for (let i = 0; i < text.length; i++) {
      h ^= text.charCodeAt(i);
      h = Math.imul(h, 16777619);
    }
    return Math.abs(h);
  }

  function generateDynamicReport({ company, country, url, taxId, documentName, documentSnippet }) {
    const matchedPreset = DD_PRESETS.find(
      (p) => p.company.toLowerCase() === company.trim().toLowerCase()
    );
    if (matchedPreset && !documentSnippet) {
      return {
        ...deepClone(matchedPreset),
        scannedAt: new Date().toLocaleString(),
        url: url || matchedPreset.url,
        taxId: taxId || matchedPreset.taxId,
        documentName: documentName || matchedPreset.documentName
      };
    }

    const seed = hashSeed(`${company}|${country}|${taxId}|${url}`);
    const hasDoc = Boolean(documentName);
    const hasTax = Boolean(taxId && taxId.trim().length >= 4);
    const hasHttps = Boolean(url && url.trim().toLowerCase().startsWith("https://"));

    const legal = Math.min(96, 56 + (seed % 26) + (hasTax ? 10 : 0));
    const financial = Math.min(95, 52 + ((seed >> 3) % 34) + (hasDoc ? 6 : 0));
    const reputation = Math.min(94, 58 + ((seed >> 5) % 28) + (hasHttps ? 5 : 0));
    const supply = Math.min(92, 50 + ((seed >> 7) % 32) + (hasDoc ? 5 : 0));
    const overallScore = Math.round((legal * 0.3) + (financial * 0.3) + (reputation * 0.2) + (supply * 0.2));

    let riskLevel = "MODERATE RISK · CONDITIONAL APPROVAL";
    if (overallScore >= 80) riskLevel = "LOW RISK · VERIFIED PARTNER";
    else if (overallScore < 60) riskLevel = "ELEVATED RISK · ENHANCED DD REQUIRED";

    const docLine = hasDoc
      ? `Attached artifact (${documentName}) cross-referenced for payment, indemnity, and termination clauses.`
      : "No external contract or financial artifact uploaded; scored on registry & domain signals.";

    return {
      id: "custom-" + seed,
      company: company.trim(),
      country: country.trim(),
      url: url.trim() || "Not provided",
      taxId: taxId.trim() || "Unverified ID",
      documentName: documentName || "None attached",
      scannedAt: new Date().toLocaleString(),
      overallScore,
      riskLevel,
      summary: `${company.trim()} (${country.trim()}) achieved an overall composite trust score of ${overallScore}/100. ${docLine}`,
      pillars: [
        {
          name: "Legal & Compliance",
          score: legal,
          status: legal >= 75 ? "COMPLIANT" : "REVIEW",
          findings: [
            hasTax ? `Registration / Tax ID ${taxId.trim()} formatted for ${country.trim()} registry verification.` : "No Registration/Tax ID supplied — manual UBO filing check required.",
            "Sanctions, PEP, and adverse regulatory enforcement screening completed (placeholder model).",
            hasDoc ? `Contract artifact "${documentName}" inspected for jurisdiction & governing law.` : "Standard master service jurisdiction clause recommended."
          ]
        },
        {
          name: "Financial Stability",
          score: financial,
          status: financial >= 75 ? "HEALTHY" : "MONITOR",
          findings: [
            `Estimated solvency & working capital buffer scored ${financial}/100 for ${country.trim()} sector peers.`,
            "Recommend verifying audited 24-month balance sheet prior to unsecured credit terms.",
            documentSnippet ? `Extracted text context analyzed (${Math.min(documentSnippet.length, 400)} chars).` : "No audited cash-flow attachment provided."
          ]
        },
        {
          name: "Public Sentiment & Reputation",
          score: reputation,
          status: reputation >= 75 ? "STABLE" : "MIXED",
          findings: [
            hasHttps ? `HTTPS corporate domain (${url.trim()}) verified with active corporate identity.` : "Corporate domain missing or non-HTTPS — confirm official communication channels.",
            "Adverse media & litigation press sweep shows baseline sector standing."
          ]
        },
        {
          name: "Supply Chain & Red Flags",
          score: supply,
          status: supply >= 75 ? "RESILIENT" : "EXPOSED",
          findings: [
            "Tier-2 subcontractor concentration & border/transit exposure modeled.",
            overallScore < 70 ? "Mitigation advised: split initial order volume or require escrow/LC." : "No critical single-point-of-failure flags triggered."
          ]
        }
      ],
      recommendations: [
        overallScore >= 80
          ? `Proceed with ${company.trim()} under standard MSA terms and annual re-screening.`
          : `Gate full onboarding of ${company.trim()} behind notarized UBO verification and milestone escrow.`,
        hasTax ? "Archive registry extract in compliance vault alongside signed MSA." : "Collect official Tax ID & certificate of good standing before first invoice.",
        "Confirm cybersecurity & data protection addendum prior to system integration."
      ]
    };
  }

  function renderDdReport(report) {
    state.ddReport = report;
    const area = document.getElementById("ddReportArea");
    if (!area || !report) return;

    const r = 68;
    const arcLen = Math.PI * r; // semi-circle ~213.6
    const offset = arcLen * (1 - report.overallScore / 100);

    area.innerHTML = `
      <div class="card" style="margin-bottom:16px;" data-tilt>
        <div class="risk-hero">
          <div class="gauge-wrap" aria-label="Overall Risk Trust Score ${report.overallScore} out of 100">
            <svg viewBox="0 0 180 110" width="180" height="110">
              <path d="M 22 92 A 68 68 0 0 1 158 92" fill="none" stroke="var(--border-color)" stroke-width="12" stroke-linecap="round"/>
              <path d="M 22 92 A 68 68 0 0 1 158 92" fill="none" stroke="var(--text-primary)" stroke-width="12" stroke-linecap="round"
                stroke-dasharray="${arcLen.toFixed(1)}" stroke-dashoffset="${offset.toFixed(1)}"/>
            </svg>
            <div class="gauge-readout">
              <div class="gauge-score interactive-text">${report.overallScore}</div>
              <div class="eyebrow interactive-text" style="margin:2px 0 0;">TRUST / 100</div>
            </div>
          </div>

          <div>
            <div style="display:flex; flex-wrap:wrap; align-items:center; gap:8px; margin-bottom:8px;">
              <span class="badge badge-solid">${escapeHtml(report.riskLevel)}</span>
              <span class="badge">${escapeHtml(report.country)}</span>
              <span class="badge">${escapeHtml(report.taxId)}</span>
            </div>
            <h2 class="interactive-text" style="font-size:1.35rem; margin-bottom:6px;">${escapeHtml(report.company)}</h2>
            <p class="interactive-text muted-copy" style="font-size:0.88rem; margin:0 0 10px;">${escapeHtml(report.summary)}</p>
            <div style="font-family:var(--font-mono); font-size:0.72rem; color:var(--text-muted); display:flex; flex-wrap:wrap; gap:14px;">
              <span>URL: ${escapeHtml(report.url)}</span>
              <span>DOC: ${escapeHtml(report.documentName)}</span>
              <span>SCANNED: ${escapeHtml(report.scannedAt)}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="breakdown-grid">
        ${report.pillars.map((p) => `
          <article class="card" data-tilt>
            <div class="card-header" style="margin-bottom:4px;">
              <h3 class="card-title interactive-text">${escapeHtml(p.name)}</h3>
              <span class="badge">${escapeHtml(p.status)} · ${p.score}/100</span>
            </div>
            <div class="meter-bar" role="progressbar" aria-valuenow="${p.score}" aria-valuemin="0" aria-valuemax="100">
              <div class="meter-fill" style="width:${p.score}%"></div>
            </div>
            <ul class="findings-list">
              ${p.findings.map((f) => `<li class="interactive-text">${escapeHtml(f)}</li>`).join("")}
            </ul>
          </article>
        `).join("")}
      </div>

      <div class="card" style="margin-top:16px;">
        <div class="card-header">
          <h3 class="card-title interactive-text">Executive Recommendations &amp; Next Actions</h3>
          <span class="badge badge-solid">ACTION PLAN</span>
        </div>
        <ul class="findings-list">
          ${report.recommendations.map((rec) => `<li class="interactive-text">${escapeHtml(rec)}</li>`).join("")}
        </ul>
      </div>
    `;
    initTiltCards();
  }

  function populateDdForm(preset) {
    document.getElementById("ddCompany").value = preset.company;
    document.getElementById("ddCountry").value = preset.country;
    document.getElementById("ddUrl").value = preset.url;
    document.getElementById("ddTaxId").value = preset.taxId;
    state.ddFileName = preset.documentName;
    state.ddFileSnippet = "";
    const lbl = document.getElementById("ddFileLabel");
    if (lbl) lbl.textContent = `Loaded preset artifact: ${preset.documentName}`;
    renderDdReport({ ...deepClone(preset), scannedAt: new Date().toLocaleString() });
  }

  function initDueDiligenceModule() {
    const presetContainer = document.getElementById("ddPresets");
    if (presetContainer) {
      presetContainer.innerHTML = DD_PRESETS.map((p, idx) => `
        <button type="button" class="preset-pill ${idx === 0 ? "active" : ""}" data-dd-preset="${escapeHtml(p.id)}">
          ${escapeHtml(p.label)}
        </button>
      `).join("");

      presetContainer.addEventListener("click", (e) => {
        const pill = e.target.closest("[data-dd-preset]");
        if (!pill) return;
        presetContainer.querySelectorAll(".preset-pill").forEach((b) => b.classList.remove("active"));
        pill.classList.add("active");
        const preset = DD_PRESETS.find((p) => p.id === pill.getAttribute("data-dd-preset"));
        if (preset) populateDdForm(preset);
      });
    }

    const dropzone = document.getElementById("ddDropzone");
    const fileInput = document.getElementById("ddFileInput");
    const fileLabel = document.getElementById("ddFileLabel");

    function handleFile(file) {
      if (!file) return;
      state.ddFileName = file.name;
      if (fileLabel) fileLabel.textContent = `Attached: ${file.name} (${Math.max(1, Math.round(file.size / 1024))} KB)`;
      if (/\.(txt|csv|json)$/i.test(file.name)) {
        const reader = new FileReader();
        reader.onload = () => {
          state.ddFileSnippet = String(reader.result || "").slice(0, 1200);
        };
        reader.readAsText(file);
      } else {
        state.ddFileSnippet = `Binary document metadata: ${file.name}, ${file.size} bytes`;
      }
      showToast(`Attached ${file.name} for scan`);
    }

    if (dropzone && fileInput) {
      dropzone.addEventListener("click", () => fileInput.click());
      dropzone.addEventListener("keydown", (e) => {
        if (e.key === "Enter" || e.key === " ") {
          e.preventDefault();
          fileInput.click();
        }
      });
      dropzone.addEventListener("dragover", (e) => {
        e.preventDefault();
        dropzone.classList.add("dragover");
      });
      dropzone.addEventListener("dragleave", () => dropzone.classList.remove("dragover"));
      dropzone.addEventListener("drop", (e) => {
        e.preventDefault();
        dropzone.classList.remove("dragover");
        if (e.dataTransfer.files && e.dataTransfer.files[0]) handleFile(e.dataTransfer.files[0]);
      });
      fileInput.addEventListener("change", () => {
        if (fileInput.files && fileInput.files[0]) handleFile(fileInput.files[0]);
      });
    }

    const form = document.getElementById("ddForm");
    if (form) {
      form.addEventListener("submit", (e) => {
        e.preventDefault();
        const report = generateDynamicReport({
          company: document.getElementById("ddCompany").value,
          country: document.getElementById("ddCountry").value,
          url: document.getElementById("ddUrl").value,
          taxId: document.getElementById("ddTaxId").value,
          documentName: state.ddFileName,
          documentSnippet: state.ddFileSnippet
        });
        renderDdReport(report);
        showToast(`Completed Due Diligence scan for ${report.company}`);
      });
    }

    document.getElementById("ddCopyBtn")?.addEventListener("click", () => {
      const r = state.ddReport;
      if (!r) return;
      const summary = [
        `DUE DILIGENCE REPORT: ${r.company} (${r.country})`,
        `Risk Score: ${r.overallScore}/100 — ${r.riskLevel}`,
        `Tax ID: ${r.taxId} | URL: ${r.url}`,
        `Summary: ${r.summary}`,
        "",
        ...r.pillars.map((p) => `${p.name} (${p.score}/100 - ${p.status}):\n- ${p.findings.join("\n- ")}`),
        "",
        `Recommendations:\n- ${r.recommendations.join("\n- ")}`
      ].join("\n");
      copyToClipboard(summary, "Due Diligence summary copied.");
    });

    document.getElementById("ddExportJsonBtn")?.addEventListener("click", () => {
      if (!state.ddReport) return;
      const slug = state.ddReport.company.toLowerCase().replace(/[^a-z0-9]+/g, "-");
      exportTextOrFile(`due-diligence-${slug}.json`, JSON.stringify(state.ddReport, null, 2), "application/json");
    });

    // Load default preset on startup
    populateDdForm(DD_PRESETS[0]);
  }

  // ============================================================================
  // MODULE 2: AI BUSINESS PLAN GENERATOR
  // ============================================================================
  function parseBudgetNumber(budgetStr) {
    const digits = String(budgetStr || "").replace(/[^0-9]/g, "");
    const num = parseInt(digits, 10);
    return Number.isFinite(num) && num > 0 ? num : 350000;
  }

  function buildBusinessPlan({ name, market, budget, revenue, timeline, notes }) {
    const capital = parseBudgetNumber(budget);
    const y1Rev = Math.round(capital * 1.15);
    const y2Rev = Math.round(capital * 2.85);
    const y3Rev = Math.round(capital * 5.6);
    const y1Opex = Math.round(capital * 1.35);
    const y2Opex = Math.round(capital * 1.95);
    const y3Opex = Math.round(capital * 3.15);

    const fmtUsd = (n) => `$${(n / 1000).toFixed(0)}K`;

    return {
      name: name.trim(),
      market: market.trim(),
      budget: budget.trim(),
      revenue,
      timeline,
      notes: notes.trim(),
      projections: [
        { year: "Year 1", revenue: y1Rev, opex: y1Opex },
        { year: "Year 2", revenue: y2Rev, opex: y2Opex },
        { year: "Year 3", revenue: y3Rev, opex: y3Opex }
      ],
      sections: [
        {
          id: "exec-summary",
          title: "1. Executive Summary",
          body: `${name.trim()} is structured to capture high-margin demand across ${market.trim()} within a ${timeline} execution horizon. Backed by an initial capital allocation of ${budget.trim()} and monetized via ${revenue}, the venture targets cash-flow breakeven in Month 16 and ${fmtUsd(y3Rev)} in annual revenue by Year 3.\n\nCore Thesis: ${notes.trim() || "Combine strict operational compliance, localized multilingual delivery, and disciplined unit economics."}`
        },
        {
          id: "market-opp",
          title: "2. Market Opportunity & Target Segment",
          body: `Primary Target: ${market.trim()}.\n\nEnterprise buyers in this segment face rising regulatory scrutiny, manual audit bottlenecks, and fragmented cross-border execution. By focusing first on high-frequency mid-market accounts before scaling into multi-year institutional contracts, customer acquisition payback remains under 9 months.`
        },
        {
          id: "value-prop",
          title: "3. Value Proposition & Competitive Moat",
          body: `Unlike generic legacy providers, ${name.trim()} embeds verification, live telemetry, and executive reporting into one monochrome workflow:\n• 40% faster onboarding & audit turnaround for enterprise procurement teams.\n• Built-in differentiator: ${notes.trim() || "End-to-end SLA guarantees with transparent audit trails."}\n• High switching costs driven by historical compliance and workflow integration.`
        },
        {
          id: "gtm",
          title: "4. Go-To-Market & Revenue Architecture",
          body: `Monetization Engine: ${revenue}.\n\nPhase 1 (Months 1–6): Founder-led enterprise pilots with 5–8 anchor logos in ${market.trim()} using paid 90-day proof-of-value contracts.\nPhase 2 (Months 7–18): Channel co-selling with regional legal, logistics, and audit partners.\nPhase 3 (Months 19+): Multi-seat enterprise expansion with automated upsell tiers.`
        },
        {
          id: "operations",
          title: "5. Operations, Governance & Risk Controls",
          body: `Capital Deployment (${budget.trim()}): 45% Core Product & Infrastructure, 30% Commercial & Partner GTM, 15% Compliance/Legal Licensing, 10% Contingency Reserve.\n\nGovernance includes quarterly counterparty due diligence reviews, SOC 2 / ISO 27001 control mapping, and strict monthly burn-rate guardrails.`
        },
        {
          id: "financials",
          title: "6. Financial Projections & Key Milestones",
          body: `36-Month Trajectory:\n• Year 1: Revenue ${fmtUsd(y1Rev)} vs. OpEx ${fmtUsd(y1Opex)} (Anchor Pilots & Infrastructure Build)\n• Year 2: Revenue ${fmtUsd(y2Rev)} vs. OpEx ${fmtUsd(y2Opex)} (Positive EBITDA Inflection)\n• Year 3: Revenue ${fmtUsd(y3Rev)} vs. OpEx ${fmtUsd(y3Opex)} (Net Margin ~43%)\n\nKey Milestones: Q2 Production Launch → Q4 Cash-Flow Breakeven Run-Rate → Year 2 Regional Scale.`
        }
      ]
    };
  }

  function renderBusinessPlan() {
    const plan = state.bpPlan;
    const area = document.getElementById("bpOutputArea");
    if (!plan || !area) return;

    const maxVal = Math.max(...plan.projections.flatMap((p) => [p.revenue, p.opex]), 1);
    const barChartSvg = `
      <svg viewBox="0 0 460 175" width="100%" height="175" role="img" aria-label="3-Year Revenue vs Operating Expense Projection Chart">
        <line x1="42" y1="142" x2="438" y2="142" stroke="var(--border-color)" stroke-width="1"/>
        <line x1="42" y1="18" x2="42" y2="142" stroke="var(--border-color)" stroke-width="1"/>
        ${plan.projections.map((p, idx) => {
          const baseX = 76 + idx * 124;
          const revH = Math.max(8, Math.round((p.revenue / maxVal) * 108));
          const opexH = Math.max(8, Math.round((p.opex / maxVal) * 108));
          const revY = 142 - revH;
          const opexY = 142 - opexH;
          return `
            <rect x="${baseX}" y="${revY}" width="32" height="${revH}" rx="2" fill="var(--chart-bar-primary)"/>
            <text x="${baseX + 16}" y="${revY - 5}" text-anchor="middle" fill="var(--text-primary)" font-family="monospace" font-size="9">$${Math.round(p.revenue / 1000)}K</text>
            <rect x="${baseX + 38}" y="${opexY}" width="32" height="${opexH}" rx="2" fill="var(--chart-bar-secondary)"/>
            <text x="${baseX + 54}" y="${opexY - 5}" text-anchor="middle" fill="var(--text-muted)" font-family="monospace" font-size="9">$${Math.round(p.opex / 1000)}K</text>
            <text x="${baseX + 35}" y="160" text-anchor="middle" fill="var(--text-primary)" font-family="monospace" font-size="10" font-weight="bold">${escapeHtml(p.year)}</text>
          `;
        }).join("")}
      </svg>
    `;

    area.innerHTML = `
      <div class="card" style="margin-bottom:16px;" data-tilt>
        <div class="card-header" style="align-items:flex-start;">
          <div>
            <span class="badge badge-solid" style="margin-bottom:8px;">BOARD-READY BLUEPRINT</span>
            <h2 class="interactive-text" style="font-size:1.35rem;">${escapeHtml(plan.name)}</h2>
            <p class="interactive-text muted-copy" style="font-size:0.84rem; margin:4px 0 0;">
              ${escapeHtml(plan.market)} · Budget: ${escapeHtml(plan.budget)} · ${escapeHtml(plan.timeline)}
            </p>
          </div>
          <span class="badge">${escapeHtml(plan.revenue)}</span>
        </div>

        <div style="margin-top:12px; padding-top:12px; border-top:1px solid var(--border-color);">
          <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:8px; margin-bottom:6px;">
            <span class="eyebrow interactive-text" style="margin:0;">36-MONTH FINANCIAL TRAJECTORY (REVENUE VS. OPEX)</span>
            <div style="display:flex; gap:12px; font-family:var(--font-mono); font-size:0.7rem; color:var(--text-muted);">
              <span>■ Revenue</span>
              <span>▪ OpEx</span>
            </div>
          </div>
          ${barChartSvg}
        </div>
      </div>

      ${plan.sections.map((sec, idx) => `
        <article class="bp-section" data-section-idx="${idx}">
          <div class="bp-section-head">
            <h3 class="card-title interactive-text">${escapeHtml(sec.title)}</h3>
            <button type="button" class="btn btn-secondary btn-sm no-print bp-edit-section-btn" data-section-idx="${idx}">
              ${state.bpEditAll ? "Editing" : "Edit Section"}
            </button>
          </div>
          <div class="bp-editable ${state.bpEditAll ? "" : "interactive-text"}"
               contenteditable="${state.bpEditAll ? "true" : "false"}"
               data-section-body="${idx}">${escapeHtml(sec.body)}</div>
        </article>
      `).join("")}
    `;

    area.querySelectorAll("[data-section-body]").forEach((el) => {
      el.addEventListener("input", () => {
        const idx = parseInt(el.getAttribute("data-section-body"), 10);
        if (state.bpPlan && state.bpPlan.sections[idx]) {
          state.bpPlan.sections[idx].body = el.innerText;
        }
      });
    });

    area.querySelectorAll(".bp-edit-section-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        const idx = btn.getAttribute("data-section-idx");
        const bodyEl = area.querySelector(`[data-section-body="${idx}"]`);
        if (!bodyEl) return;
        const currentlyEditable = bodyEl.getAttribute("contenteditable") === "true";
        if (currentlyEditable) {
          bodyEl.setAttribute("contenteditable", "false");
          bodyEl.classList.add("interactive-text");
          btn.textContent = "Edit Section";
          showToast("Section edits saved");
        } else {
          bodyEl.setAttribute("contenteditable", "true");
          bodyEl.classList.remove("interactive-text");
          bodyEl.focus();
          btn.textContent = "Done Editing";
        }
      });
    });

    initTiltCards();
  }

  function populateBpForm(preset) {
    document.getElementById("bpName").value = preset.name;
    document.getElementById("bpMarket").value = preset.market;
    document.getElementById("bpBudget").value = preset.budget;
    document.getElementById("bpRevenue").value = preset.revenue;
    document.getElementById("bpTimeline").value = preset.timeline;
    document.getElementById("bpNotes").value = preset.notes;
    state.bpPlan = buildBusinessPlan(preset);
    renderBusinessPlan();
  }

  function formatPlanMarkdown() {
    const p = state.bpPlan;
    if (!p) return "";
    return [
      `# ${p.name}`,
      `- **Target Market:** ${p.market}`,
      `- **Initial Budget:** ${p.budget}`,
      `- **Revenue Model:** ${p.revenue}`,
      `- **Execution Horizon:** ${p.timeline}`,
      "",
      ...p.sections.map((s) => `## ${s.title}\n${s.body}\n`)
    ].join("\n");
  }

  function initBusinessPlanModule() {
    const presetWrap = document.getElementById("bpPresets");
    if (presetWrap) {
      presetWrap.innerHTML = BP_PRESETS.map((p, idx) => `
        <button type="button" class="preset-pill ${idx === 0 ? "active" : ""}" data-bp-preset="${escapeHtml(p.id)}">
          ${escapeHtml(p.label)}
        </button>
      `).join("");

      presetWrap.addEventListener("click", (e) => {
        const pill = e.target.closest("[data-bp-preset]");
        if (!pill) return;
        presetWrap.querySelectorAll(".preset-pill").forEach((b) => b.classList.remove("active"));
        pill.classList.add("active");
        const preset = BP_PRESETS.find((p) => p.id === pill.getAttribute("data-bp-preset"));
        if (preset) populateBpForm(preset);
      });
    }

    document.getElementById("bpForm")?.addEventListener("submit", (e) => {
      e.preventDefault();
      state.bpPlan = buildBusinessPlan({
        name: document.getElementById("bpName").value,
        market: document.getElementById("bpMarket").value,
        budget: document.getElementById("bpBudget").value,
        revenue: document.getElementById("bpRevenue").value,
        timeline: document.getElementById("bpTimeline").value,
        notes: document.getElementById("bpNotes").value
      });
      renderBusinessPlan();
      showToast(`Generated business plan for ${state.bpPlan.name}`);
    });

    const toggleEditBtn = document.getElementById("bpToggleEditAllBtn");
    toggleEditBtn?.addEventListener("click", () => {
      state.bpEditAll = !state.bpEditAll;
      toggleEditBtn.textContent = state.bpEditAll ? "Save & Lock All Sections" : "Enable Inline Editing";
      renderBusinessPlan();
      showToast(state.bpEditAll ? "Inline editing enabled across all 6 sections" : "All plan edits locked & saved");
    });

    document.getElementById("bpCopyBtn")?.addEventListener("click", () => {
      copyToClipboard(formatPlanMarkdown(), "Business plan copied to clipboard.");
    });

    document.getElementById("bpDownloadBtn")?.addEventListener("click", () => {
      if (!state.bpPlan) return;
      const slug = state.bpPlan.name.toLowerCase().replace(/[^a-z0-9]+/g, "-");
      exportTextOrFile(`business-plan-${slug}.md`, formatPlanMarkdown(), "text/markdown");
    });

    populateBpForm(BP_PRESETS[0]);
  }

  // ============================================================================
  // MODULE 3: SWOT ANALYSIS STUDIO + TOWS ACTION MATRIX
  // ============================================================================
  function synthesizeTowsActions() {
    const wList = state.swot.quadrants.weaknesses || [];
    const tList = state.swot.quadrants.threats || [];
    const actions = [];

    wList.forEach((w, idx) => {
      actions.push({
        sourceType: "Weakness",
        sourceFactor: w.text,
        action: `Mitigate via standardized SOP / partner leverage: ${w.text.slice(0, 62)}${w.text.length > 62 ? "..." : ""}`,
        owner: idx % 2 === 0 ? "VP Operations" : "Head of Product",
        priority: w.impact || "HIGH",
        status: "Planned"
      });
    });

    tList.forEach((t, idx) => {
      actions.push({
        sourceType: "Threat",
        sourceFactor: t.text,
        action: `Deploy defensive contingency & SLA buffer against: ${t.text.slice(0, 56)}${t.text.length > 56 ? "..." : ""}`,
        owner: idx % 2 === 0 ? "Risk & Legal" : "Commercial Lead",
        priority: t.impact || "HIGH",
        status: idx === 0 ? "In Progress" : "Planned"
      });
    });

    state.swot.actions = actions;
    renderSwotActions();
  }

  function renderSwotQuadrants() {
    const container = document.getElementById("swotQuadrants");
    if (!container) return;

    const defs = [
      { key: "strengths", title: "Strengths", tag: "INTERNAL · HELPFUL", cls: "quad-internal" },
      { key: "weaknesses", title: "Weaknesses", tag: "INTERNAL · HARMFUL", cls: "quad-internal" },
      { key: "opportunities", title: "Opportunities", tag: "EXTERNAL · HELPFUL", cls: "quad-external" },
      { key: "threats", title: "Threats", tag: "EXTERNAL · HARMFUL", cls: "quad-external" }
    ];

    container.innerHTML = defs.map((def) => {
      const items = state.swot.quadrants[def.key] || [];
      return `
        <article class="swot-card ${def.cls}" data-quad="${def.key}">
          <div class="card-header" style="margin-bottom:6px;">
            <div>
              <div class="eyebrow interactive-text" style="margin-bottom:2px;">${def.tag}</div>
              <h2 class="card-title interactive-text">${def.title} (${items.length})</h2>
            </div>
            <span class="badge">${def.key.toUpperCase()}</span>
          </div>

          <ul class="swot-list">
            ${items.map((item, idx) => `
              <li class="swot-item">
                <span class="interactive-text" style="flex:1;">${escapeHtml(item.text)}</span>
                <div class="swot-item-actions no-print">
                  <button type="button" class="badge swot-impact-btn" data-quad="${def.key}" data-idx="${idx}" title="Cycle impact level" style="cursor:pointer;">
                    ${escapeHtml(item.impact)}
                  </button>
                  <button type="button" class="icon-btn swot-del-btn" data-quad="${def.key}" data-idx="${idx}" aria-label="Remove item">✕</button>
                </div>
              </li>
            `).join("")}
          </ul>

          <form class="swot-add-form no-print" data-quad="${def.key}" style="display:flex; gap:6px; margin-top:auto;">
            <input class="input" type="text" placeholder="Add ${def.title.toLowerCase().slice(0, -1)} factor..." aria-label="Add item to ${def.title}" />
            <button class="btn btn-secondary btn-sm" type="submit">Add</button>
          </form>
        </article>
      `;
    }).join("");

    container.querySelectorAll(".swot-impact-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        const quad = btn.getAttribute("data-quad");
        const idx = parseInt(btn.getAttribute("data-idx"), 10);
        const order = ["HIGH", "MED", "LOW"];
        const item = state.swot.quadrants[quad]?.[idx];
        if (!item) return;
        item.impact = order[(order.indexOf(item.impact) + 1) % order.length];
        renderSwotQuadrants();
      });
    });

    container.querySelectorAll(".swot-del-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        const quad = btn.getAttribute("data-quad");
        const idx = parseInt(btn.getAttribute("data-idx"), 10);
        state.swot.quadrants[quad]?.splice(idx, 1);
        renderSwotQuadrants();
      });
    });

    container.querySelectorAll(".swot-add-form").forEach((form) => {
      form.addEventListener("submit", (e) => {
        e.preventDefault();
        const quad = form.getAttribute("data-quad");
        const input = form.querySelector("input");
        const val = input.value.trim();
        if (!val) return;
        state.swot.quadrants[quad].push({ text: val, impact: "MED" });
        input.value = "";
        renderSwotQuadrants();
      });
    });
  }

  function renderSwotActions() {
    const tbody = document.getElementById("swotActionRows");
    if (!tbody) return;

    tbody.innerHTML = state.swot.actions.map((act, idx) => `
      <tr>
        <td>
          <span class="badge" style="margin-bottom:4px;">${escapeHtml(act.sourceType)}</span>
          <div class="interactive-text" style="font-size:0.8rem; color:var(--text-muted);">${escapeHtml(act.sourceFactor)}</div>
        </td>
        <td class="interactive-text">${escapeHtml(act.action)}</td>
        <td class="interactive-text" style="font-family:var(--font-mono); font-size:0.78rem;">${escapeHtml(act.owner)}</td>
        <td><span class="badge">${escapeHtml(act.priority)}</span></td>
        <td>
          <button type="button" class="badge ${act.status === "Mitigated" ? "badge-solid" : ""} swot-status-btn" data-act-idx="${idx}" style="cursor:pointer;">
            ${escapeHtml(act.status)}
          </button>
        </td>
        <td class="no-print">
          <button type="button" class="icon-btn swot-act-del" data-act-idx="${idx}" aria-label="Delete action">✕</button>
        </td>
      </tr>
    `).join("");

    tbody.querySelectorAll(".swot-status-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        const idx = parseInt(btn.getAttribute("data-act-idx"), 10);
        const statuses = ["Planned", "In Progress", "Mitigated"];
        const act = state.swot.actions[idx];
        if (!act) return;
        act.status = statuses[(statuses.indexOf(act.status) + 1) % statuses.length];
        renderSwotActions();
      });
    });

    tbody.querySelectorAll(".swot-act-del").forEach((btn) => {
      btn.addEventListener("click", () => {
        const idx = parseInt(btn.getAttribute("data-act-idx"), 10);
        state.swot.actions.splice(idx, 1);
        renderSwotActions();
      });
    });
  }

  function generateCustomSwot(subject, industry) {
    state.swot.subject = subject.trim();
    state.swot.industry = industry.trim() || "Enterprise Operations";
    state.swot.quadrants = {
      strengths: [
        { text: `Focused value delivery tailored for ${state.swot.industry}`, impact: "HIGH" },
        { text: "Lean execution cadence & executive decision speed", impact: "HIGH" }
      ],
      weaknesses: [
        { text: `Initial resource constraints scaling ${state.swot.subject}`, impact: "HIGH" },
        { text: "Dependency on manual onboarding & specialist staff", impact: "MED" }
      ],
      opportunities: [
        { text: `Rising compliance & automation spend across ${state.swot.industry}`, impact: "HIGH" },
        { text: "Strategic channel partnerships reducing customer acquisition cost", impact: "MED" }
      ],
      threats: [
        { text: "Price pressure from multi-product regional incumbents", impact: "HIGH" },
        { text: "Regulatory shifts & cross-border contract delays", impact: "MED" }
      ]
    };
    renderSwotQuadrants();
    synthesizeTowsActions();
  }

  function initSwotModule() {
    const presetsEl = document.getElementById("swotPresets");
    if (presetsEl) {
      presetsEl.innerHTML = SWOT_PRESETS.map((p, idx) => `
        <button type="button" class="preset-pill ${idx === 0 ? "active" : ""}" data-swot-preset="${escapeHtml(p.id)}">
          ${escapeHtml(p.label)}
        </button>
      `).join("");

      presetsEl.addEventListener("click", (e) => {
        const pill = e.target.closest("[data-swot-preset]");
        if (!pill) return;
        presetsEl.querySelectorAll(".preset-pill").forEach((b) => b.classList.remove("active"));
        pill.classList.add("active");
        const preset = SWOT_PRESETS.find((p) => p.id === pill.getAttribute("data-swot-preset"));
        if (preset) {
          state.swot.subject = preset.subject;
          state.swot.industry = preset.industry;
          state.swot.quadrants = deepClone(preset.quadrants);
          document.getElementById("swotSubject").value = preset.subject;
          document.getElementById("swotIndustry").value = preset.industry;
          renderSwotQuadrants();
          synthesizeTowsActions();
        }
      });
    }

    document.getElementById("swotSubject").value = state.swot.subject;
    document.getElementById("swotIndustry").value = state.swot.industry;

    document.getElementById("swotContextForm")?.addEventListener("submit", (e) => {
      e.preventDefault();
      const subj = document.getElementById("swotSubject").value.trim() || "Strategic Initiative";
      const ind = document.getElementById("swotIndustry").value.trim() || "Enterprise";
      generateCustomSwot(subj, ind);
      showToast(`Synthesized SWOT matrix for ${subj}`);
    });

    document.getElementById("swotRegenActionsBtn")?.addEventListener("click", () => {
      synthesizeTowsActions();
      showToast("TOWS strategic mitigation actions refreshed.");
    });

    document.getElementById("swotAddActionBtn")?.addEventListener("click", () => {
      state.swot.actions.unshift({
        sourceType: "Custom",
        sourceFactor: "Executive Strategic Priority",
        action: "Launch 30-day executive mitigation sprint with measurable KPI gate",
        owner: "Strategy Lead",
        priority: "HIGH",
        status: "Planned"
      });
      renderSwotActions();
      showToast("Added custom strategic action row.");
    });

    document.getElementById("swotExportBtn")?.addEventListener("click", () => {
      const q = state.swot.quadrants;
      const md = [
        `# SWOT & TOWS Strategic Report: ${state.swot.subject}`,
        `Sector: ${state.swot.industry}`,
        "",
        `## Strengths\n${q.strengths.map((i) => `- [${i.impact}] ${i.text}`).join("\n")}`,
        `## Weaknesses\n${q.weaknesses.map((i) => `- [${i.impact}] ${i.text}`).join("\n")}`,
        `## Opportunities\n${q.opportunities.map((i) => `- [${i.impact}] ${i.text}`).join("\n")}`,
        `## Threats\n${q.threats.map((i) => `- [${i.impact}] ${i.text}`).join("\n")}`,
        "",
        `## TOWS Action Plan\n${state.swot.actions.map((a) => `- [${a.priority} | ${a.status}] (${a.owner}) ${a.action}`).join("\n")}`
      ].join("\n\n");
      exportTextOrFile("swot-strategic-report.md", md, "text/markdown");
    });

    renderSwotQuadrants();
    synthesizeTowsActions();
  }

  // ============================================================================
  // MULTILINGUAL VOICE & TEXT AI COPILOT (KA / EN / RU)
  // ============================================================================
  let browserRecognition = null;

  function detectScriptLanguage(text) {
    if (/[\u10A0-\u10FF]/.test(text)) return "ka-GE";
    if (/[\u0400-\u04FF]/.test(text)) return "ru-RU";
    return null;
  }

  function showChatNotice(msg) {
    const box = document.getElementById("chatNotice");
    const txt = document.getElementById("chatNoticeText");
    if (!box || !txt) return;
    txt.textContent = msg;
    box.classList.add("visible");
  }

  function hideChatNotice() {
    document.getElementById("chatNotice")?.classList.remove("visible");
  }

  function updateChatChrome() {
    const meta = LANG_META[state.chat.lang] || LANG_META["en-US"];

    const badge = document.getElementById("headerLangBadge");
    if (badge) badge.textContent = meta.short;

    document.querySelectorAll(".lang-btn").forEach((b) => {
      b.classList.toggle("active", b.getAttribute("data-lang") === state.chat.lang);
    });

    const toggleBtn = document.getElementById("voiceReplyToggle");
    const toggleLabel = document.getElementById("voiceToggleLabel");
    const voiceModeBadge = document.getElementById("voiceModeBadge");
    const stopBtn = document.getElementById("stopSpeechBtn");

    if (toggleBtn) toggleBtn.setAttribute("aria-pressed", String(state.chat.voiceOutputEnabled));
    if (toggleLabel) toggleLabel.textContent = state.chat.voiceOutputEnabled ? meta.speakOn : meta.speakOff;
    if (voiceModeBadge) voiceModeBadge.textContent = state.chat.voiceOutputEnabled ? meta.voiceOn : meta.textOnly;
    if (stopBtn) stopBtn.style.display = state.chat.speaking ? "inline-flex" : "none";

    const micBtn = document.getElementById("micBtn");
    if (micBtn) micBtn.classList.toggle("listening", state.chat.listening);

    const stateBadge = document.getElementById("chatStateBadge");
    if (stateBadge) {
      let label = meta.ready;
      let pulsing = false;
      if (state.chat.listening) { label = meta.listening; pulsing = true; }
      else if (state.chat.speaking) { label = meta.speaking; pulsing = true; }
      stateBadge.innerHTML = `<span class="status-dot ${pulsing ? "pulsing" : "active"}"></span>${escapeHtml(label)}`;
    }

    const input = document.getElementById("chatInput");
    const sendBtn = document.getElementById("chatSendBtn");
    if (input) input.placeholder = meta.placeholder;
    if (sendBtn) sendBtn.textContent = meta.send;

    const sugg = document.getElementById("chatSuggestions");
    if (sugg) {
      sugg.innerHTML = meta.suggestions.map((s) => `
        <button type="button" class="chat-chip" data-chip="${escapeHtml(s)}">${escapeHtml(s)}</button>
      `).join("");
    }
  }

  function renderChatMessages() {
    const list = document.getElementById("chatMessages");
    if (!list) return;
    list.innerHTML = state.chat.messages.map((m) => `
      <div class="chat-msg ${m.role}">
        <div class="${m.role === "ai" ? "interactive-text" : ""}">${escapeHtml(m.text)}</div>
        <div class="chat-msg-meta">
          <span>${m.role === "user" ? "YOU" : "COPILOT"} · ${escapeHtml(LANG_META[m.lang]?.short || "EN")}</span>
          <span>${escapeHtml(m.time)}</span>
        </div>
      </div>
    `).join("");
    list.scrollTop = list.scrollHeight;
  }

  function generateSampleCopilotReply(userText, lang) {
    const q = userText.toLowerCase();
    const dd = state.ddReport;
    const bp = state.bpPlan;
    const swot = state.swot;

    if (lang === "ka-GE") {
      if (q.includes("რისკ") || q.includes("პარტნიორ") || q.includes("dd") || state.activeModule === "diligence") {
        return `[სადემონსტრაციო AI პასუხი · Firebase გამორთულია]\n${dd ? `${dd.company}-ის ნდობის ქულაა ${dd.overallScore}/100 (${dd.riskLevel}). მთავარი რეკომენდაცია: ${dd.recommendations[0]}` : "გახსენით Due Diligence სკანერი პარტნიორის შესამოწმებლად."}`;
      }
      if (q.includes("გეგმ") || q.includes("ფინანს") || state.activeModule === "business-plan") {
        return `[სადემონსტრაციო AI პასუხი · Firebase გამორთულია]\nბიზნეს გეგმა "${bp?.name || ""}" გათვლილია ${bp?.timeline || "36 თვეზე"} (${bp?.budget || ""}). რეკომენდაცია: მკაცრად აკონტროლეთ CAC და პილოტების კონვერსია პირველ 2 კვარტალში.`;
      }
      return `[სადემონსტრაციო AI პასუხი · Firebase გამორთულია]\nSWOT მატრიცაში (${swot.subject}) იდენტიფიცირებულია ${swot.quadrants.weaknesses.length} სისუსტე და ${swot.quadrants.threats.length} საფრთხე, საიდანაც უკვე გენერირებულია ${swot.actions.length} სამოქმედო ნაბიჯი.`;
    }

    if (lang === "ru-RU") {
      if (q.includes("риск") || q.includes("партн") || q.includes("отч") || state.activeModule === "diligence") {
        return `[Демо-ответ ИИ · Firebase не подключён]\nПо отчёту ${dd?.company || "партнёра"} общий индекс доверия составляет ${dd?.overallScore ?? 84}/100 (${dd?.riskLevel || ""}). Главный шаг: ${dd?.recommendations?.[0] || "проверить реестр и SLA."}`;
      }
      if (q.includes("план") || q.includes("марж") || q.includes("фин") || state.activeModule === "business-plan") {
        return `[Демо-ответ ИИ · Firebase не подключён]\nПроект «${bp?.name || ""}» с бюджетом ${bp?.budget || ""} выходит на окупаемость к 16-му месяцу. Совет: проверьте 3-летний баланс Revenue vs OpEx в разделе плана.`;
      }
      return `[Демо-ответ ИИ · Firebase не подключён]\nВ студии SWOT («${swot.subject}») зафиксировано ${swot.actions.length} стратегических действий по нейтрализации угроз и слабых сторон.`;
    }

    // English
    if (q.includes("risk") || q.includes("score") || q.includes("partner") || state.activeModule === "diligence") {
      return `[Sample AI Reply · Firebase Not Connected]\n${dd ? `${dd.company} scores ${dd.overallScore}/100 (${dd.riskLevel}). Legal & Compliance: ${dd.pillars[0].score}/100, Financial Stability: ${dd.pillars[1].score}/100. Priority Action: ${dd.recommendations[0]}` : "Run a partner scan in Due Diligence to inspect live risk metrics."}`;
    }
    if (q.includes("margin") || q.includes("plan") || q.includes("budget") || q.includes("financial") || state.activeModule === "business-plan") {
      const y3 = bp?.projections?.[2];
      return `[Sample AI Reply · Firebase Not Connected]\nVenture "${bp?.name || "Draft"}" projects Year 3 Revenue of $${Math.round((y3?.revenue || 1500000) / 1000)}K against OpEx of $${Math.round((y3?.opex || 900000) / 1000)}K. Stress-test customer payback below 9 months.`;
    }
    return `[Sample AI Reply · Firebase Not Connected]\nIn SWOT Studio ("${swot.subject}"), you currently track ${swot.quadrants.weaknesses.length} weaknesses and ${swot.quadrants.threats.length} threats mapped to ${swot.actions.length} TOWS mitigation actions.`;
  }

  function stopSpeakingNow() {
    if (hasNativeBridge() && typeof window.AndroidBridge.stopSpeaking === "function") {
      try { window.AndroidBridge.stopSpeaking(); } catch (_) {}
    }
    if (window.speechSynthesis) {
      try { window.speechSynthesis.cancel(); } catch (_) {}
    }
    state.chat.speaking = false;
    updateChatChrome();
  }

  function speakTextIfEnabled(text, lang) {
    if (!state.chat.voiceOutputEnabled) return;

    const clean = text.replace(/\[[^\]]*\]/g, "").trim();
    if (!clean) return;

    if (hasNativeBridge() && typeof window.AndroidBridge.speakText === "function") {
      try {
        window.AndroidBridge.speakText(clean, lang);
        return;
      } catch (_) {}
    }

    if (!window.speechSynthesis) {
      showChatNotice(LANG_META[lang].noTtsBrowser);
      return;
    }

    try {
      window.speechSynthesis.cancel();
      const voices = window.speechSynthesis.getVoices ? window.speechSynthesis.getVoices() : [];
      const langPrefix = lang.split("-")[0].toLowerCase();
      const matchedVoice = voices.find((v) => (v.lang || "").toLowerCase().startsWith(langPrefix));
      if (voices.length > 0 && !matchedVoice) {
        showChatNotice(LANG_META[lang].noTtsBrowser);
      }

      const utter = new SpeechSynthesisUtterance(clean);
      utter.lang = lang;
      if (matchedVoice) utter.voice = matchedVoice;
      utter.onstart = () => {
        state.chat.speaking = true;
        updateChatChrome();
      };
      utter.onend = () => {
        state.chat.speaking = false;
        updateChatChrome();
      };
      utter.onerror = () => {
        state.chat.speaking = false;
        updateChatChrome();
        showChatNotice(LANG_META[lang].noTtsBrowser);
      };
      window.speechSynthesis.speak(utter);
    } catch (_) {
      showChatNotice(LANG_META[lang].noTtsBrowser);
    }
  }

  function submitChatMessage(rawText) {
    const text = (rawText || "").trim();
    if (!text) return;

    const detected = detectScriptLanguage(text);
    if (detected && detected !== state.chat.lang) {
      state.chat.lang = detected;
    }

    const now = new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
    state.chat.messages.push({ role: "user", text, lang: state.chat.lang, time: now });
    renderChatMessages();
    updateChatChrome();

    const stateBadge = document.getElementById("chatStateBadge");
    if (stateBadge) {
      stateBadge.innerHTML = `<span class="status-dot pulsing"></span>${escapeHtml(LANG_META[state.chat.lang].thinking)}`;
    }

    setTimeout(() => {
      const reply = generateSampleCopilotReply(text, state.chat.lang);
      state.chat.messages.push({
        role: "ai",
        text: reply,
        lang: state.chat.lang,
        time: new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })
      });
      renderChatMessages();
      updateChatChrome();
      speakTextIfEnabled(reply, state.chat.lang);
    }, 260);
  }

  function startVoiceInput() {
    hideChatNotice();
    if (state.chat.listening) {
      if (hasNativeBridge() && typeof window.AndroidBridge.stopVoiceInput === "function") {
        window.AndroidBridge.stopVoiceInput();
      }
      if (browserRecognition) {
        try { browserRecognition.stop(); } catch (_) {}
      }
      state.chat.listening = false;
      updateChatChrome();
      return;
    }

    if (hasNativeBridge() && typeof window.AndroidBridge.startVoiceInput === "function") {
      state.chat.listening = true;
      updateChatChrome();
      window.AndroidBridge.startVoiceInput(state.chat.lang);
      return;
    }

    const SpeechRec = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRec) {
      showChatNotice(LANG_META[state.chat.lang].noMicBrowser);
      return;
    }

    try {
      browserRecognition = new SpeechRec();
      browserRecognition.lang = state.chat.lang;
      browserRecognition.interimResults = true;
      browserRecognition.maxAlternatives = 1;

      browserRecognition.onstart = () => {
        state.chat.listening = true;
        updateChatChrome();
      };
      browserRecognition.onresult = (event) => {
        const res = event.results[event.results.length - 1];
        const transcript = res[0]?.transcript || "";
        const input = document.getElementById("chatInput");
        if (input) input.value = transcript;
        if (res.isFinal && transcript.trim()) {
          state.chat.listening = false;
          updateChatChrome();
          if (input) input.value = "";
          submitChatMessage(transcript);
        }
      };
      browserRecognition.onerror = () => {
        state.chat.listening = false;
        updateChatChrome();
        showChatNotice(LANG_META[state.chat.lang].noMicBrowser);
      };
      browserRecognition.onend = () => {
        state.chat.listening = false;
        updateChatChrome();
      };
      browserRecognition.start();
    } catch (_) {
      state.chat.listening = false;
      updateChatChrome();
      showChatNotice(LANG_META[state.chat.lang].noMicBrowser);
    }
  }

  function setChatOpen(open) {
    state.chat.open = open;
    const widget = document.getElementById("chatWidget");
    const launcher = document.getElementById("chatLauncher");
    if (widget) widget.classList.toggle("open", open);
    if (launcher) launcher.style.display = open ? "none" : "flex";
    if (!open) stopSpeakingNow();
  }

  function initCopilot() {
    state.chat.messages.push({
      role: "ai",
      text: LANG_META[state.chat.lang].greeting,
      lang: state.chat.lang,
      time: new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })
    });

    document.getElementById("chatLauncher")?.addEventListener("click", () => setChatOpen(true));
    document.getElementById("headerChatBtn")?.addEventListener("click", () => setChatOpen(!state.chat.open));
    document.getElementById("chatCloseBtn")?.addEventListener("click", () => setChatOpen(false));
    document.getElementById("chatDockBtn")?.addEventListener("click", () => {
      state.chat.docked = !state.chat.docked;
      document.getElementById("chatWidget")?.classList.toggle("docked", state.chat.docked);
    });

    document.querySelectorAll(".lang-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        const lang = btn.getAttribute("data-lang");
        if (!LANG_META[lang]) return;
        stopSpeakingNow();
        hideChatNotice();
        state.chat.lang = lang;
        state.chat.messages.push({
          role: "ai",
          text: LANG_META[lang].greeting,
          lang,
          time: new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })
        });
        renderChatMessages();
        updateChatChrome();
      });
    });

    // Opt-In Voice Output Toggle (OFF BY DEFAULT)
    document.getElementById("voiceReplyToggle")?.addEventListener("click", () => {
      state.chat.voiceOutputEnabled = !state.chat.voiceOutputEnabled;
      if (!state.chat.voiceOutputEnabled) {
        stopSpeakingNow();
      } else {
        showToast(`Voice replies enabled (${LANG_META[state.chat.lang].short})`);
      }
      updateChatChrome();
    });

    document.getElementById("stopSpeechBtn")?.addEventListener("click", stopSpeakingNow);
    document.getElementById("dismissNoticeBtn")?.addEventListener("click", hideChatNotice);
    document.getElementById("micBtn")?.addEventListener("click", startVoiceInput);

    document.getElementById("chatSuggestions")?.addEventListener("click", (e) => {
      const chip = e.target.closest("[data-chip]");
      if (chip) submitChatMessage(chip.getAttribute("data-chip"));
    });

    document.getElementById("chatForm")?.addEventListener("submit", (e) => {
      e.preventDefault();
      const input = document.getElementById("chatInput");
      if (!input) return;
      const val = input.value;
      input.value = "";
      submitChatMessage(val);
    });

    renderChatMessages();
    updateChatChrome();
  }

  // ============================================================================
  // NATIVE ANDROID BRIDGE CALLBACKS (SpeechRecognizer & TextToSpeech)
  // ============================================================================
  window.onNativeSpeechPartial = (text) => {
    const input = document.getElementById("chatInput");
    if (input && text) input.value = text;
  };

  window.onNativeSpeechResult = (text) => {
    state.chat.listening = false;
    updateChatChrome();
    const input = document.getElementById("chatInput");
    if (input) input.value = "";
    if (text && text.trim()) submitChatMessage(text.trim());
  };

  window.onNativeSpeechError = (msg) => {
    state.chat.listening = false;
    updateChatChrome();
    if (msg) showChatNotice(msg);
  };

  window.onNativeSpeechEnd = () => {
    state.chat.listening = false;
    updateChatChrome();
  };

  window.onNativeTtsState = (isSpeaking) => {
    state.chat.speaking = Boolean(isSpeaking);
    updateChatChrome();
  };

  window.onNativeTtsNotice = (msg) => {
    if (msg) showChatNotice(msg);
  };

  window.handleAndroidBack = () => {
    if (state.chat.open) {
      setChatOpen(false);
      return true;
    }
    if (state.moduleHistory.length > 1) {
      state.moduleHistory.pop();
      const prev = state.moduleHistory[state.moduleHistory.length - 1] || "overview";
      switchModule(prev, false);
      return true;
    }
    if (state.activeModule !== "overview") {
      switchModule("overview", false);
      return true;
    }
    return false;
  };

  // ============================================================================
  // BOOTSTRAP
  // ============================================================================
  document.addEventListener("DOMContentLoaded", () => {
    initThemeSwitcher();
    initInteractiveTextDelegation();
    initNavigation();
    initCarousel();
    initTiltCards();
    initDueDiligenceModule();
    initBusinessPlanModule();
    initSwotModule();
    initCopilot();
  });
})();
