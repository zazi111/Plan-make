package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.data.SampleData
import com.example.ui.StrategyHubUiState
import com.example.ui.StrategyHubViewModel
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.BadgeStyle
import com.example.ui.components.InteractiveText
import com.example.ui.components.MonochromeBadge
import com.example.ui.components.MonochromeFinancialChart
import com.example.ui.components.TiltCard

@Composable
fun BusinessPlanScreen(
    uiState: StrategyHubUiState,
    viewModel: StrategyHubViewModel,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val plan = uiState.bpActivePlan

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
                    text = "MODULE 02 // STRATEGIC VENTURE ARCHITECT",
                    style = MaterialTheme.typography.labelMedium,
                    baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                InteractiveText(
                    text = "AI Business Plan Generator",
                    style = MaterialTheme.typography.headlineLarge,
                    baseColor = MaterialTheme.colorScheme.onBackground
                )
                InteractiveText(
                    text = "Generate an executive 6-section business plan with market sizing, operations, and 3-year projections with inline editing.",
                    style = MaterialTheme.typography.bodyMedium,
                    baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AiSampleNoticeBanner(visible = uiState.isPlaceholderAiMode || plan.isSampleAiOutput)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 4.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.toggleEditAllPlanSections() },
                        border = BorderStroke(
                            1.dp,
                            if (uiState.bpEditAllSections) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("bp_toggle_edit_all_button")
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (uiState.bpEditAllSections) "Lock Editing" else "Edit All Sections")
                    }
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(viewModel.buildBusinessPlanMarkdown()))
                            onShowMessage("Business plan copied to clipboard")
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("bp_copy_button")
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Plan")
                    }
                    OutlinedButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/markdown"
                                putExtra(Intent.EXTRA_SUBJECT, "Business Plan: ${plan.input.name}")
                                putExtra(Intent.EXTRA_TEXT, viewModel.buildBusinessPlanMarkdown())
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Export Business Plan (.MD)"))
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("bp_export_button")
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export .MD")
                    }
                }
            }
        }

        // Venture Parameter Form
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
                            text = "Venture Parameters",
                            style = MaterialTheme.typography.titleMedium,
                            baseColor = MaterialTheme.colorScheme.onSurface
                        )
                        MonochromeBadge("AI SYNTHESIS", BadgeStyle.SUBTLE)
                    }

                    InteractiveText(
                        text = "Load Sample Venture:",
                        style = MaterialTheme.typography.bodySmall,
                        baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SampleData.businessPlanPresets.forEach { preset ->
                            val selected = plan.id == preset.id
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    viewModel.selectBpPreset(preset)
                                    onShowMessage("Loaded plan: ${preset.presetLabel}")
                                },
                                label = { Text(preset.presetLabel) },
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
                                        value = uiState.bpNameInput,
                                        onValueChange = { viewModel.updateBpInputs(name = it) },
                                        label = { Text("Venture / Business Idea") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("bp_name_input")
                                    )
                                    OutlinedTextField(
                                        value = uiState.bpMarketInput,
                                        onValueChange = { viewModel.updateBpInputs(market = it) },
                                        label = { Text("Target Market & Region") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("bp_market_input")
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = uiState.bpBudgetInput,
                                        onValueChange = { viewModel.updateBpInputs(budget = it) },
                                        label = { Text("Initial Capital Budget") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("bp_budget_input")
                                    )
                                    MonochromeSelectorField(
                                        label = "Revenue Model",
                                        value = uiState.bpRevenueInput,
                                        options = SampleData.revenueModels,
                                        onSelect = { viewModel.updateBpInputs(revenueModel = it) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = uiState.bpNameInput,
                                    onValueChange = { viewModel.updateBpInputs(name = it) },
                                    label = { Text("Venture / Business Idea") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("bp_name_input")
                                )
                                OutlinedTextField(
                                    value = uiState.bpMarketInput,
                                    onValueChange = { viewModel.updateBpInputs(market = it) },
                                    label = { Text("Target Market & Region") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("bp_market_input")
                                )
                                OutlinedTextField(
                                    value = uiState.bpBudgetInput,
                                    onValueChange = { viewModel.updateBpInputs(budget = it) },
                                    label = { Text("Initial Capital Budget") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("bp_budget_input")
                                )
                                MonochromeSelectorField(
                                    label = "Revenue Model",
                                    value = uiState.bpRevenueInput,
                                    options = SampleData.revenueModels,
                                    onSelect = { viewModel.updateBpInputs(revenueModel = it) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    MonochromeSelectorField(
                        label = "Execution Horizon",
                        value = uiState.bpTimelineInput,
                        options = SampleData.executionTimelines,
                        onSelect = { viewModel.updateBpInputs(timeline = it) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.bpNotesInput,
                        onValueChange = { viewModel.updateBpInputs(notes = it) },
                        label = { Text("Strategic Differentiator / Notes") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("bp_notes_input")
                    )

                    Button(
                        onClick = { viewModel.generateBusinessPlan() },
                        enabled = !uiState.bpGenerating,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("bp_generate_button")
                    ) {
                        if (uiState.bpGenerating) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Synthesizing Plan...")
                        } else {
                            Text("Generate Structured Plan")
                        }
                    }
                }
            }
        }

        // Executive Header + 3-Year Financial Chart Card
        item {
            TiltCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    MonochromeBadge(plan.input.timeline, BadgeStyle.SOLID)
                    MonochromeBadge("CAPITAL: ${plan.input.budget}", BadgeStyle.SUBTLE)
                }
                Spacer(Modifier.height(10.dp))
                InteractiveText(
                    text = plan.input.name,
                    style = MaterialTheme.typography.headlineMedium,
                    baseColor = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                InteractiveText(
                    text = "${plan.input.market} · ${plan.input.revenueModel}",
                    style = MaterialTheme.typography.bodySmall,
                    baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                MonochromeFinancialChart(projections = plan.projections)
            }
        }

        // 6 Editable Business Plan Sections
        items(plan.sections, key = { it.id }) { section ->
            val isEditing = uiState.bpEditAllSections || uiState.bpEditingSectionId == section.id
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(
                    1.dp,
                    if (isEditing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InteractiveText(
                            text = section.title,
                            style = MaterialTheme.typography.titleMedium,
                            baseColor = MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(
                            onClick = { viewModel.toggleSectionEditing(section.id) },
                            modifier = Modifier.testTag("bp_edit_section_${section.id}")
                        ) {
                            Text(if (isEditing) "Done" else "Edit", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    if (isEditing) {
                        OutlinedTextField(
                            value = section.body,
                            onValueChange = { viewModel.updatePlanSectionBody(section.id, it) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 4
                        )
                    } else {
                        InteractiveText(
                            text = section.body,
                            style = MaterialTheme.typography.bodyMedium,
                            baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonochromeSelectorField(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            }
            Icon(Icons.Outlined.ArrowDropDown, contentDescription = "Select $label", tint = MaterialTheme.colorScheme.primary)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        onSelect(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}
