package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppModuleRoute
import com.example.ui.StrategyHubUiState
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.BadgeStyle
import com.example.ui.components.InteractiveText
import com.example.ui.components.MonochromeBadge
import com.example.ui.components.TiltCard
import com.example.ui.theme.BlackDeep
import com.example.ui.theme.BlackInk
import com.example.ui.theme.Gray200
import com.example.ui.theme.Gray400
import com.example.ui.theme.Gray600
import com.example.ui.theme.Gray800
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

private data class BriefingSlide(
    val code: String,
    val title: String,
    val description: String,
    val cta: String,
    val targetModule: AppModuleRoute,
    val visualType: Int
)

private val BRIEFING_SLIDES = listOf(
    BriefingSlide(
        code = "01 // COUNTERPARTY VERIFICATION",
        title = "Multi-Layer Supplier & Partner Due Diligence",
        description = "Evaluate corporate registries, UBO structures, liquidity signals, and contract risk indicators with exportable audit trails.",
        cta = "Open Due Diligence Scanner",
        targetModule = AppModuleRoute.DILIGENCE,
        visualType = 0
    ),
    BriefingSlide(
        code = "02 // VENTURE ARCHITECTURE",
        title = "Structured AI Business Plan Synthesis",
        description = "Convert venture parameters—target geography, capital budget, and monetization logic—into an editable 6-part board blueprint.",
        cta = "Open Plan Generator",
        targetModule = AppModuleRoute.BUSINESS_PLAN,
        visualType = 1
    ),
    BriefingSlide(
        code = "03 // STRATEGIC MATRIX",
        title = "SWOT & TOWS Execution Studio",
        description = "Map internal capabilities and external market pressures in a 4-quadrant matrix, converting Weaknesses and Threats into action.",
        cta = "Open SWOT Studio",
        targetModule = AppModuleRoute.SWOT,
        visualType = 2
    )
)

@Composable
fun OverviewScreen(
    uiState: StrategyHubUiState,
    onNavigate: (AppModuleRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { BRIEFING_SLIDES.size })
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InteractiveText(
                    text = "ENTERPRISE INTELLIGENCE SUITE // V4.2",
                    style = MaterialTheme.typography.labelMedium,
                    baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                InteractiveText(
                    text = "Executive Risk & Strategy Command",
                    style = MaterialTheme.typography.headlineLarge,
                    baseColor = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.testTag("overview_hero_title")
                )
                InteractiveText(
                    text = "Verify counterparties, architect investor-grade business plans, and convert strategic vulnerabilities into measurable action—supported by a multilingual voice & text copilot.",
                    style = MaterialTheme.typography.bodyMedium,
                    baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AiSampleNoticeBanner(visible = uiState.isPlaceholderAiMode)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Button(
                        onClick = { onNavigate(AppModuleRoute.DILIGENCE) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("overview_launch_scan_button")
                    ) {
                        Text("Launch Partner Scan")
                    }
                    OutlinedButton(
                        onClick = { onNavigate(AppModuleRoute.BUSINESS_PLAN) },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("overview_draft_plan_button")
                    ) {
                        Text("Draft Business Plan")
                    }
                }
            }
        }

        // Interactive 3D & Slide Transition Carousel (always high-contrast dark briefing showcase)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp),
                shape = RoundedCornerShape(14.dp),
                color = BlackDeep,
                contentColor = PureWhite,
                border = BorderStroke(1.dp, Gray800)
            ) {
                Column {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val slide = BRIEFING_SLIDES[page]
                        BoxWithConstraints(modifier = Modifier.padding(20.dp)) {
                            val isWide = maxWidth >= 680.dp
                            if (isWide) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SlideCopyBlock(
                                        slide = slide,
                                        onNavigate = onNavigate,
                                        modifier = Modifier.weight(1.1f)
                                    )
                                    SlideVisualDiagram(
                                        visualType = slide.visualType,
                                        modifier = Modifier.weight(0.9f)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    SlideCopyBlock(slide = slide, onNavigate = onNavigate)
                                    SlideVisualDiagram(visualType = slide.visualType)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BlackInk)
                            .border(BorderStroke(1.dp, Gray800))
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(BRIEFING_SLIDES.size) { index ->
                                val active = pagerState.currentPage == index
                                Box(
                                    modifier = Modifier
                                        .width(if (active) 28.dp else 18.dp)
                                        .height(4.dp)
                                        .background(
                                            if (active) PureWhite else Gray600,
                                            RoundedCornerShape(2.dp)
                                        )
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        val prev = (pagerState.currentPage - 1 + BRIEFING_SLIDES.size) % BRIEFING_SLIDES.size
                                        pagerState.animateScrollToPage(prev)
                                    }
                                },
                                modifier = Modifier.testTag("carousel_prev_button")
                            ) {
                                Text("← Prev", color = PureWhite)
                            }
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        val next = (pagerState.currentPage + 1) % BRIEFING_SLIDES.size
                                        pagerState.animateScrollToPage(next)
                                    }
                                },
                                modifier = Modifier.testTag("carousel_next_button")
                            ) {
                                Text("Next →", color = PureWhite)
                            }
                        }
                    }
                }
            }
        }

        // KPI Row (3D Tilt Cards)
        item {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp)
            ) {
                val twoCol = maxWidth < 760.dp
                val kpis = listOf(
                    Triple("COUNTERPARTIES INDEXED", "1,482", "4 active presets loaded"),
                    Triple("AVG TRUST SCORE", "78.4 / 100", "4-pillar weighted audit"),
                    Triple("STRATEGY BLUEPRINTS", "6 Sections", "Inline editable + chart"),
                    Triple("VOICE & TEXT COPILOT", "KA / EN / RU", "AI Speak muted default")
                )
                if (twoCol) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        kpis.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { (eyebrow, value, meta) ->
                                    KpiTiltCard(eyebrow, value, meta, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        kpis.forEach { (eyebrow, value, meta) ->
                            KpiTiltCard(eyebrow, value, meta, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 3 Core Module Cards
        item {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp)
            ) {
                val isWide = maxWidth >= 820.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ModuleLaunchCard(
                            moduleNo = "MODULE 01",
                            tag = "AUDIT READY",
                            title = "Due Diligence Scanner",
                            body = "Screen suppliers by Name, Country, URL, Tax ID, or attached contract. Inspect 4 risk pillars and recommendations.",
                            cta = "Run Partner Scan",
                            onClick = { onNavigate(AppModuleRoute.DILIGENCE) },
                            tagId = "overview_card_diligence",
                            modifier = Modifier.weight(1f)
                        )
                        ModuleLaunchCard(
                            moduleNo = "MODULE 02",
                            tag = "EDITABLE",
                            title = "AI Business Plan Generator",
                            body = "Synthesize Executive Summary, Market, Value Prop, GTM, Operations, and 3-Year Projections with inline editing.",
                            cta = "Generate Plan",
                            onClick = { onNavigate(AppModuleRoute.BUSINESS_PLAN) },
                            tagId = "overview_card_plan",
                            modifier = Modifier.weight(1f)
                        )
                        ModuleLaunchCard(
                            moduleNo = "MODULE 03",
                            tag = "TOWS MATRIX",
                            title = "SWOT Analysis Studio",
                            body = "Structure Strengths, Weaknesses, Opportunities, and Threats and convert Weaknesses & Threats into action items.",
                            cta = "Open SWOT Studio",
                            onClick = { onNavigate(AppModuleRoute.SWOT) },
                            tagId = "overview_card_swot",
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ModuleLaunchCard(
                            moduleNo = "MODULE 01",
                            tag = "AUDIT READY",
                            title = "Due Diligence Scanner",
                            body = "Screen suppliers by Name, Country, URL, Tax ID, or attached contract. Inspect 4 risk pillars and recommendations.",
                            cta = "Run Partner Scan",
                            onClick = { onNavigate(AppModuleRoute.DILIGENCE) },
                            tagId = "overview_card_diligence",
                            modifier = Modifier.fillMaxWidth()
                        )
                        ModuleLaunchCard(
                            moduleNo = "MODULE 02",
                            tag = "EDITABLE",
                            title = "AI Business Plan Generator",
                            body = "Synthesize Executive Summary, Market, Value Prop, GTM, Operations, and 3-Year Projections with inline editing.",
                            cta = "Generate Plan",
                            onClick = { onNavigate(AppModuleRoute.BUSINESS_PLAN) },
                            tagId = "overview_card_plan",
                            modifier = Modifier.fillMaxWidth()
                        )
                        ModuleLaunchCard(
                            moduleNo = "MODULE 03",
                            tag = "TOWS MATRIX",
                            title = "SWOT Analysis Studio",
                            body = "Structure Strengths, Weaknesses, Opportunities, and Threats and convert Weaknesses & Threats into action items.",
                            cta = "Open SWOT Studio",
                            onClick = { onNavigate(AppModuleRoute.SWOT) },
                            tagId = "overview_card_swot",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideCopyBlock(
    slide: BriefingSlide,
    onNavigate: (AppModuleRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .background(Gray800, RoundedCornerShape(4.dp))
                .border(1.dp, Gray600, RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(slide.code, style = MaterialTheme.typography.labelSmall, color = PureWhite)
        }
        InteractiveText(
            text = slide.title,
            style = MaterialTheme.typography.headlineMedium,
            baseColor = PureWhite
        )
        InteractiveText(
            text = slide.description,
            style = MaterialTheme.typography.bodyMedium,
            baseColor = Gray400
        )
        OutlinedButton(
            onClick = { onNavigate(slide.targetModule) },
            border = BorderStroke(1.dp, Gray400),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text("${slide.cta} →")
        }
    }
}

@Composable
private fun SlideVisualDiagram(
    visualType: Int,
    modifier: Modifier = Modifier
) {
    TiltCard(
        darkSurface = true,
        modifier = modifier.fillMaxWidth()
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            when (visualType) {
                0 -> {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    drawLine(
                        color = Gray600,
                        start = Offset(20f, size.height / 2f),
                        end = Offset(size.width - 20f, size.height / 2f),
                        strokeWidth = 2f,
                        pathEffect = dash
                    )
                    drawRoundRect(
                        color = BlackDeep,
                        topLeft = Offset(12f, 24f),
                        size = Size(size.width * 0.28f, 44.dp.toPx()),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = Gray400,
                        topLeft = Offset(12f, 24f),
                        size = Size(size.width * 0.28f, 44.dp.toPx()),
                        cornerRadius = CornerRadius(8f, 8f),
                        style = Stroke(2f)
                    )
                    drawRoundRect(
                        color = PureWhite,
                        topLeft = Offset(size.width * 0.36f, size.height / 2f - 24.dp.toPx()),
                        size = Size(size.width * 0.28f, 48.dp.toPx()),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = Gray800,
                        topLeft = Offset(size.width * 0.70f, 14f),
                        size = Size(size.width * 0.26f, 40.dp.toPx()),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = Gray800,
                        topLeft = Offset(size.width * 0.70f, size.height - 44.dp.toPx()),
                        size = Size(size.width * 0.26f, 40.dp.toPx()),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
                1 -> {
                    val baseY = size.height - 18f
                    drawLine(Gray600, Offset(18f, baseY), Offset(size.width - 18f, baseY), 2f)
                    val heights = listOf(0.28f, 0.48f, 0.70f, 0.90f)
                    val shades = listOf(Gray600, Gray400, Gray200, PureWhite)
                    val step = (size.width - 60f) / 4f
                    val path = Path()
                    heights.forEachIndexed { idx, ratio ->
                        val h = (size.height - 34f) * ratio
                        val x = 30f + idx * step
                        drawRoundRect(
                            color = shades[idx],
                            topLeft = Offset(x, baseY - h),
                            size = Size(step * 0.58f, h),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        val pt = Offset(x + step * 0.29f, baseY - h - 8f)
                        if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                    }
                    drawPath(
                        path = path,
                        color = PureWhite,
                        style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                    )
                }
                else -> {
                    val pad = 14f
                    val halfW = (size.width - pad * 3f) / 2f
                    val halfH = (size.height - pad * 3f) / 2f
                    drawRoundRect(PureWhite, Offset(pad, pad), Size(halfW, halfH), CornerRadius(8f, 8f))
                    drawRoundRect(Gray800, Offset(pad * 2 + halfW, pad), Size(halfW, halfH), CornerRadius(8f, 8f))
                    drawRoundRect(Gray800, Offset(pad, pad * 2 + halfH), Size(halfW, halfH), CornerRadius(8f, 8f))
                    drawRoundRect(BlackDeep, Offset(pad * 2 + halfW, pad * 2 + halfH), Size(halfW, halfH), CornerRadius(8f, 8f))
                    drawRoundRect(Gray400, Offset(pad * 2 + halfW, pad * 2 + halfH), Size(halfW, halfH), CornerRadius(8f, 8f), style = Stroke(2f))
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        InteractiveText(
            text = when (visualType) {
                0 -> "REGISTRY  →  RISK ENGINE (86/100)  →  COMPLIANCE & SUPPLY"
                1 -> "Q1 PILOT  ·  Q4 BREAK-EVEN  ·  Y2 SCALE  ·  Y3 EXPANSION"
                else -> "INTERNAL [S / W]  ×  EXTERNAL [O / T]  →  TOWS ACTIONS"
            },
            style = MaterialTheme.typography.labelSmall,
            baseColor = Gray400
        )
    }
}

@Composable
private fun KpiTiltCard(
    eyebrow: String,
    value: String,
    meta: String,
    modifier: Modifier = Modifier
) {
    TiltCard(modifier = modifier) {
        InteractiveText(
            text = eyebrow,
            style = MaterialTheme.typography.labelSmall,
            baseColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        InteractiveText(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            baseColor = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(2.dp))
        InteractiveText(
            text = meta,
            style = MaterialTheme.typography.labelSmall,
            baseColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ModuleLaunchCard(
    moduleNo: String,
    tag: String,
    title: String,
    body: String,
    cta: String,
    onClick: () -> Unit,
    tagId: String,
    modifier: Modifier = Modifier
) {
    TiltCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MonochromeBadge(moduleNo, style = BadgeStyle.SOLID)
            MonochromeBadge(tag, style = BadgeStyle.SUBTLE)
        }
        Spacer(Modifier.height(12.dp))
        InteractiveText(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            baseColor = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(6.dp))
        InteractiveText(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            baseColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.testTag(tagId)
        ) {
            Text(cta)
        }
    }
}
