package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SampleData
import com.example.data.SwotItem
import com.example.data.SwotQuadrantType
import com.example.data.TowsAction
import com.example.ui.StrategyHubUiState
import com.example.ui.StrategyHubViewModel
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.BadgeStyle
import com.example.ui.components.InteractiveText
import com.example.ui.components.MonochromeBadge

@Composable
fun SwotStudioScreen(
    uiState: StrategyHubUiState,
    viewModel: StrategyHubViewModel,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val swot = uiState.swotActiveAnalysis
    var showAddActionDialog by remember { mutableStateOf(false) }

    if (showAddActionDialog) {
        AddCustomActionDialog(
            onDismiss = { showAddActionDialog = false },
            onConfirm = { action, owner ->
                viewModel.addCustomTowsAction(action, owner)
                showAddActionDialog = false
                onShowMessage("Custom strategic action added")
            }
        )
    }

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
                    text = "MODULE 03 // STRATEGIC MATRIX & TOWS",
                    style = MaterialTheme.typography.labelMedium,
                    baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                InteractiveText(
                    text = "SWOT Analysis Studio",
                    style = MaterialTheme.typography.headlineLarge,
                    baseColor = MaterialTheme.colorScheme.onBackground
                )
                InteractiveText(
                    text = "Assess internal capabilities and external forces in a 4-quadrant grayscale matrix, and convert Weaknesses & Threats into action plans.",
                    style = MaterialTheme.typography.bodyMedium,
                    baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AiSampleNoticeBanner(visible = uiState.isPlaceholderAiMode || swot.isSampleAiOutput)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 4.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.synthesizeTowsActions()
                            onShowMessage("TOWS actions synthesized from Weaknesses & Threats")
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("swot_regen_actions_button")
                    ) {
                        Icon(Icons.Outlined.Autorenew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Synthesize TOWS")
                    }
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(viewModel.buildSwotExportText()))
                            onShowMessage("SWOT report copied")
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("swot_copy_button")
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Report")
                    }
                    OutlinedButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "SWOT Analysis: ${swot.subject}")
                                putExtra(Intent.EXTRA_TEXT, viewModel.buildSwotExportText())
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Export SWOT Report"))
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("swot_export_button")
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export")
                    }
                }
            }
        }

        // Generator & Sample Presets Card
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
                    InteractiveText(
                        text = "Sample Presets:",
                        style = MaterialTheme.typography.bodySmall,
                        baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SampleData.swotPresets.forEach { preset ->
                            FilterChip(
                                selected = swot.id == preset.id,
                                onClick = {
                                    viewModel.selectSwotPreset(preset)
                                    onShowMessage("Loaded SWOT: ${preset.presetLabel}")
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
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = uiState.swotSubjectInput,
                                    onValueChange = { viewModel.updateSwotContext(subject = it) },
                                    label = { Text("Organization / Initiative") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.2f).testTag("swot_subject_input")
                                )
                                OutlinedTextField(
                                    value = uiState.swotIndustryInput,
                                    onValueChange = { viewModel.updateSwotContext(industry = it) },
                                    label = { Text("Sector / Context") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("swot_industry_input")
                                )
                                Button(
                                    onClick = { viewModel.generateSwotAnalysis() },
                                    enabled = !uiState.swotGenerating,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(54.dp).testTag("swot_generate_button")
                                ) {
                                    Text("Generate SWOT")
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = uiState.swotSubjectInput,
                                    onValueChange = { viewModel.updateSwotContext(subject = it) },
                                    label = { Text("Organization / Initiative") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("swot_subject_input")
                                )
                                OutlinedTextField(
                                    value = uiState.swotIndustryInput,
                                    onValueChange = { viewModel.updateSwotContext(industry = it) },
                                    label = { Text("Sector / Context") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("swot_industry_input")
                                )
                                Button(
                                    onClick = { viewModel.generateSwotAnalysis() },
                                    enabled = !uiState.swotGenerating,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("swot_generate_button")
                                ) {
                                    if (uiState.swotGenerating) {
                                        CircularProgressIndicator(
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text("Generate SWOT")
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4-Quadrant Grayscale Matrix
        item {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp)
            ) {
                val isWide = maxWidth >= 700.dp
                val quads = listOf(
                    SwotQuadrantType.STRENGTHS to swot.strengths,
                    SwotQuadrantType.WEAKNESSES to swot.weaknesses,
                    SwotQuadrantType.OPPORTUNITIES to swot.opportunities,
                    SwotQuadrantType.THREATS to swot.threats
                )
                if (isWide) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        quads.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                pair.forEach { (type, items) ->
                                    SwotQuadrantCard(
                                        type = type,
                                        items = items,
                                        onAdd = { viewModel.addSwotItem(type, it) },
                                        onDelete = { viewModel.deleteSwotItem(type, it) },
                                        onCycleImpact = { viewModel.cycleSwotItemImpact(type, it) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        quads.forEach { (type, items) ->
                            SwotQuadrantCard(
                                type = type,
                                items = items,
                                onAdd = { viewModel.addSwotItem(type, it) },
                                onDelete = { viewModel.deleteSwotItem(type, it) },
                                onCycleImpact = { viewModel.cycleSwotItemImpact(type, it) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // TOWS Strategic Action Matrix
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
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            MonochromeBadge("TOWS MITIGATION ENGINE", BadgeStyle.SOLID)
                            InteractiveText(
                                text = "Strategic Action Plan (Weaknesses & Threats → Initiatives)",
                                style = MaterialTheme.typography.titleMedium,
                                baseColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        OutlinedButton(
                            onClick = { showAddActionDialog = true },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.testTag("swot_add_action_button")
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Action")
                        }
                    }

                    if (swot.actions.isEmpty()) {
                        InteractiveText(
                            text = "No strategic actions yet. Tap Synthesize TOWS or add a custom action.",
                            style = MaterialTheme.typography.bodySmall,
                            baseColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            swot.actions.forEach { action ->
                                TowsActionRowCard(
                                    action = action,
                                    onCycleStatus = { viewModel.cycleTowsActionStatus(action.id) },
                                    onDelete = { viewModel.deleteTowsAction(action.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwotQuadrantCard(
    type: SwotQuadrantType,
    items: List<SwotItem>,
    onAdd: (String) -> Unit,
    onDelete: (String) -> Unit,
    onCycleImpact: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember { mutableStateOf("") }
    val topAccent = if (type.isInternal) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(topAccent)
            )
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InteractiveText(
                        text = "${type.title} (${items.size})",
                        style = MaterialTheme.typography.titleMedium,
                        baseColor = MaterialTheme.colorScheme.onSurface
                    )
                    MonochromeBadge(type.tag, BadgeStyle.SUBTLE)
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            InteractiveText(
                                text = item.text,
                                style = MaterialTheme.typography.bodySmall,
                                baseColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            TextButton(
                                onClick = { onCycleImpact(item.id) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                MonochromeBadge(item.impact.name, BadgeStyle.OUTLINE)
                            }
                            IconButton(
                                onClick = { onDelete(item.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Close,
                                    contentDescription = "Delete item",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Add ${type.title.dropLast(1).lowercase()}...", style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("swot_add_input_${type.name.lowercase()}")
                    )
                    OutlinedButton(
                        onClick = {
                            if (draft.isNotBlank()) {
                                onAdd(draft)
                                draft = ""
                            }
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(48.dp).testTag("swot_add_btn_${type.name.lowercase()}")
                    ) {
                        Text("+ Add", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun TowsActionRowCard(
    action: TowsAction,
    onCycleStatus: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            InteractiveText(
                text = action.sourceFactor,
                style = MaterialTheme.typography.labelSmall,
                baseColor = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = "Remove action",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        InteractiveText(
            text = action.actionItem,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            baseColor = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            InteractiveText(
                text = "Owner: ${action.owner}",
                style = MaterialTheme.typography.labelSmall,
                baseColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                MonochromeBadge(action.priority.name, BadgeStyle.OUTLINE)
                TextButton(
                    onClick = onCycleStatus,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    MonochromeBadge(
                        text = action.status.display,
                        style = if (action.status.name == "COMPLETE") BadgeStyle.SOLID else BadgeStyle.SUBTLE
                    )
                }
            }
        }
    }
}

@Composable
private fun AddCustomActionDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var actionText by remember { mutableStateOf("") }
    var ownerText by remember { mutableStateOf("Executive Team") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Add Strategic Action", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = actionText,
                    onValueChange = { actionText = it },
                    label = { Text("Strategic Action Item") },
                    minLines = 2
                )
                OutlinedTextField(
                    value = ownerText,
                    onValueChange = { ownerText = it },
                    label = { Text("Assigned Owner") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (actionText.isNotBlank()) onConfirm(actionText, ownerText) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Add Action")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
