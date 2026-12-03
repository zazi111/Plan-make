package com.example.ui.screens

import android.content.Intent
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DueDiligenceReport
import com.example.data.RiskPillar
import com.example.data.SampleData
import com.example.ui.StrategyHubUiState
import com.example.ui.StrategyHubViewModel
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.BadgeStyle
import com.example.ui.components.InteractiveText
import com.example.ui.components.MonochromeBadge
import com.example.ui.components.MonochromeRiskGauge
import com.example.ui.components.TiltCard
import com.example.ui.theme.Gray200
import com.example.ui.theme.PureWhite

@Composable
fun DueDiligenceScreen(
    uiState: StrategyHubUiState,
    viewModel: StrategyHubViewModel,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            var fileName = "attached-document"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) {
                    fileName = cursor.getString(nameIndex) ?: fileName
                }
            }
            val snippet = runCatching {
                if (fileName.endsWith(".txt", true) || fileName.endsWith(".csv", true) || fileName.endsWith(".json", true)) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText().take(240) }
                } else null
            }.getOrNull()
            viewModel.attachDueDiligenceDocument(fileName, snippet)
            onShowMessage("Document attached: $fileName")
        }
    }

    val report = uiState.ddActiveReport

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InteractiveText(
                    text = "MODULE 01 // RISK & COMPLIANCE",
                    style = MaterialTheme.typography.labelMedium,
                    baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                InteractiveText(
                    text = "Due Diligence Scanner",
                    style = MaterialTheme.typography.headlineLarge,
                    baseColor = MaterialTheme.colorScheme.onBackground
                )
                InteractiveText(
                    text = "Analyze partners and suppliers across corporate registries, financial stability, public sentiment, and supply chain exposure.",
                    style = MaterialTheme.typography.bodyMedium,
                    baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AiSampleNoticeBanner(visible = uiState.isPlaceholderAiMode || report.isSampleAiOutput)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(viewModel.buildDueDiligenceSummaryText()))
                            onShowMessage("Due Diligence summary copied")
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("dd_copy_summary_button")
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy Summary", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Summary")
                    }
                    OutlinedButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Due Diligence Report: ${report.company}")
                                putExtra(Intent.EXTRA_TEXT, viewModel.buildDueDiligenceJson())
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Export JSON Report"))
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("dd_export_json_button")
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = "Export JSON", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export JSON")
                    }
                }
            }
        }

        // Scan Parameters Card + Quick Presets
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InteractiveText(
                            text = "Target Entity Parameters",
                            style = MaterialTheme.typography.titleMedium,
                            baseColor = MaterialTheme.colorScheme.onSurface
                        )
                        MonochromeBadge("LIVE SCAN", BadgeStyle.SUBTLE)
                    }

                    InteractiveText(
                        text = "Quick Demo Entities:",
                        style = MaterialTheme.typography.bodySmall,
                        baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SampleData.dueDiligencePresets.forEach { preset ->
                            val selected = report.id == preset.id
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    viewModel.selectDdPreset(preset)
                                    onShowMessage("Loaded scan: ${preset.company}")
                                },
                                label = { Text(preset.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }

                    BoxWithConstraints {
                        val isWide = maxWidth >= 640.dp
                        if (isWide) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = uiState.ddCompanyInput,
                                        onValueChange = { viewModel.updateDdInputs(company = it) },
                                        label = { Text("Company / Partner Name") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("dd_company_input")
                                    )
                                    OutlinedTextField(
                                        value = uiState.ddCountryInput,
                                        onValueChange = { viewModel.updateDdInputs(country = it) },
                                        label = { Text("Jurisdiction / Country") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("dd_country_input")
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = uiState.ddUrlInput,
                                        onValueChange = { viewModel.updateDdInputs(url = it) },
                                        label = { Text("Corporate Website URL") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("dd_url_input")
                                    )
                                    OutlinedTextField(
                                        value = uiState.ddTaxIdInput,
                                        onValueChange = { viewModel.updateDdInputs(taxId = it) },
                                        label = { Text("Registration / Tax ID") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("dd_tax_input")
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = uiState.ddCompanyInput,
                                    onValueChange = { viewModel.updateDdInputs(company = it) },
                                    label = { Text("Company / Partner Name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("dd_company_input")
                                )
                                OutlinedTextField(
                                    value = uiState.ddCountryInput,
                                    onValueChange = { viewModel.updateDdInputs(country = it) },
                                    label = { Text("Jurisdiction / Country") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("dd_country_input")
                                )
                                OutlinedTextField(
                                    value = uiState.ddUrlInput,
                                    onValueChange = { viewModel.updateDdInputs(url = it) },
                                    label = { Text("Corporate Website URL") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("dd_url_input")
                                )
                                OutlinedTextField(
                                    value = uiState.ddTaxIdInput,
                                    onValueChange = { viewModel.updateDdInputs(taxId = it) },
                                    label = { Text("Registration / Tax ID") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("dd_tax_input")
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Outlined.AttachFile,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            InteractiveText(
                                text = uiState.ddAttachedDocName?.let { "Attached: $it" }
                                    ?: "Attach profile or contract (PDF, DOCX, TXT, CSV)",
                                style = MaterialTheme.typography.bodySmall,
                                baseColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (uiState.ddAttachedDocName != null) {
                            IconButton(onClick = { viewModel.clearAttachedDocument() }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Remove attached document")
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                documentPickerLauncher.launch(
                                    arrayOf(
                                        "text/plain",
                                        "text/csv",
                                        "application/json",
                                        "application/pdf",
                                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                                    )
                                )
                            },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.testTag("dd_attach_doc_button")
                        ) {
                            Text("Attach File")
                        }
                    }

                    uiState.ddError?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = { viewModel.runDueDiligenceScan() },
                        enabled = !uiState.ddScanning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dd_run_scan_button")
                    ) {
                        if (uiState.ddScanning) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Scanning Counterparty...")
                        } else {
                            Text("Run Comprehensive Scan")
                        }
                    }
                }
            }
        }

        // Overall Risk Gauge & Summary Card
        item {
            TiltCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp)
            ) {
                BoxWithConstraints {
                    val isWide = maxWidth >= 600.dp
                    if (isWide) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MonochromeRiskGauge(score = report.score)
                            ReportSummaryHeader(report = report, modifier = Modifier.weight(1f))
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            MonochromeRiskGauge(score = report.score)
                            ReportSummaryHeader(report = report, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }

        // 4 Structured Pillar Cards
        item {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp)
            ) {
                val isWide = maxWidth >= 680.dp
                val pillars = listOf(report.legal, report.financial, report.reputation, report.supplyChain)
                if (isWide) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        pillars.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                pair.forEach { pillar ->
                                    PillarBreakdownCard(pillar = pillar, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        pillars.forEach { pillar ->
                            PillarBreakdownCard(pillar = pillar, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }

        // Actionable Recommendations Card
        item {
            TiltCard(
                darkSurface = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InteractiveText(
                        text = "Actionable Executive Recommendations",
                        style = MaterialTheme.typography.titleMedium,
                        baseColor = PureWhite
                    )
                    MonochromeBadge("MITIGATION PLAN", BadgeStyle.OUTLINE)
                }
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    report.recommendations.forEach { rec ->
                        InteractiveText(
                            text = "▪  $rec",
                            style = MaterialTheme.typography.bodyMedium,
                            baseColor = Gray200
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportSummaryHeader(
    report: DueDiligenceReport,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            MonochromeBadge(report.riskLevel, BadgeStyle.SOLID)
            MonochromeBadge(report.country, BadgeStyle.SUBTLE)
            MonochromeBadge("ID: ${report.taxId}", BadgeStyle.SUBTLE)
        }
        InteractiveText(
            text = report.company,
            style = MaterialTheme.typography.headlineMedium,
            baseColor = MaterialTheme.colorScheme.onSurface
        )
        InteractiveText(
            text = report.summary,
            style = MaterialTheme.typography.bodyMedium,
            baseColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        InteractiveText(
            text = buildString {
                append("Domain: ${report.url}")
                if (report.attachedDocName != null) append(" · Doc: ${report.attachedDocName}")
            },
            style = MaterialTheme.typography.labelSmall,
            baseColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PillarBreakdownCard(
    pillar: RiskPillar,
    modifier: Modifier = Modifier
) {
    TiltCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            InteractiveText(
                text = pillar.title,
                style = MaterialTheme.typography.titleMedium,
                baseColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            MonochromeBadge("${pillar.score}/100 · ${pillar.status}", BadgeStyle.OUTLINE)
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(MaterialTheme.colorScheme.outline, RoundedCornerShape(99.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((pillar.score / 100f).coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(99.dp))
            )
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            pillar.findings.forEach { finding ->
                InteractiveText(
                    text = "▪  $finding",
                    style = MaterialTheme.typography.bodySmall,
                    baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
