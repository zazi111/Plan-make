package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppModuleRoute
import com.example.ui.StrategyHubViewModel
import com.example.ui.components.CopilotPanel
import com.example.ui.components.InteractiveText
import com.example.ui.screens.BusinessPlanScreen
import com.example.ui.screens.DueDiligenceScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.SwotStudioScreen
import com.example.ui.theme.StrategyHubTheme
import com.example.voice.VoiceInteractionManager
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: StrategyHubViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            StrategyHubTheme(themeMode = uiState.backgroundMode) {
                StrategyHubApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavItemMeta(
    val module: AppModuleRoute,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_ITEMS = listOf(
    NavItemMeta(AppModuleRoute.OVERVIEW, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavItemMeta(AppModuleRoute.DILIGENCE, Icons.Filled.VerifiedUser, Icons.Outlined.VerifiedUser),
    NavItemMeta(AppModuleRoute.BUSINESS_PLAN, Icons.Filled.Description, Icons.Outlined.Description),
    NavItemMeta(AppModuleRoute.SWOT, Icons.Filled.GridView, Icons.Outlined.GridView)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrategyHubApp(
    viewModel: StrategyHubViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppModuleRoute.OVERVIEW.route

    val voiceManager = remember { VoiceInteractionManager(context) }
    DisposableEffect(Unit) {
        onDispose { voiceManager.release() }
    }

    val isListening by voiceManager.isListening.collectAsStateWithLifecycle()
    val isSpeaking by voiceManager.isSpeaking.collectAsStateWithLifecycle()
    val partialTranscript by voiceManager.partialTranscript.collectAsStateWithLifecycle()
    val fallbackNotice by voiceManager.fallbackNotice.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun navigateTo(module: AppModuleRoute) {
        viewModel.setActiveModule(module)
        navController.navigate(module.route) {
            popUpTo(AppModuleRoute.OVERVIEW.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 840.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isExpandedWidth) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    header = {
                        Box(
                            modifier = Modifier
                                .padding(top = 12.dp, bottom = 8.dp)
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Layers, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                ) {
                    NAV_ITEMS.forEach { item ->
                        val selected = currentRoute == item.module.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTo(item.module) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.module.label
                                )
                            },
                            label = { Text(item.module.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_${item.module.route}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    Column {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (!isExpandedWidth) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Outlined.Layers,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        InteractiveText(
                                            text = stringResource(R.string.app_name),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            baseColor = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        InteractiveText(
                                            text = "DUE DILIGENCE & STRATEGY",
                                            style = MaterialTheme.typography.labelSmall,
                                            baseColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            },
                            actions = {
                                // Background Color Switcher Button (Dark Gray -> White -> Gray -> Black)
                                OutlinedButton(
                                    onClick = { viewModel.cycleBackgroundMode() },
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .testTag("bg_theme_cycle_button")
                                ) {
                                    Icon(
                                        Icons.Outlined.Contrast,
                                        contentDescription = "Switch background color",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = uiState.backgroundMode.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                OutlinedButton(
                                    onClick = { viewModel.setCopilotOpen(!uiState.copilotOpen) },
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .padding(end = 10.dp)
                                        .testTag("topbar_copilot_button")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Outlined.Chat,
                                        contentDescription = "Open AI Copilot",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = uiState.copilotLanguage.shortCode,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                    }
                },
                bottomBar = {
                    if (!isExpandedWidth) {
                        Column {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ) {
                                NAV_ITEMS.forEach { item ->
                                    val selected = currentRoute == item.module.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(item.module) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.module.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.module.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                            indicatorColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_${item.module.route}")
                                    )
                                }
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (!uiState.copilotOpen) {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.setCopilotOpen(true) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = RoundedCornerShape(99.dp),
                            icon = {
                                Icon(
                                    Icons.AutoMirrored.Outlined.Chat,
                                    contentDescription = "Open Multilingual AI Copilot"
                                )
                            },
                            text = {
                                Text(
                                    text = stringResource(R.string.copilot_fab_label),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            modifier = Modifier.testTag("copilot_fab")
                        )
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = AppModuleRoute.OVERVIEW.route,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(AppModuleRoute.OVERVIEW.route) {
                        OverviewScreen(
                            uiState = uiState,
                            onNavigate = ::navigateTo
                        )
                    }
                    composable(AppModuleRoute.DILIGENCE.route) {
                        DueDiligenceScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onShowMessage = ::showMessage
                        )
                    }
                    composable(AppModuleRoute.BUSINESS_PLAN.route) {
                        BusinessPlanScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onShowMessage = ::showMessage
                        )
                    }
                    composable(AppModuleRoute.SWOT.route) {
                        SwotStudioScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onShowMessage = ::showMessage
                        )
                    }
                }
            }

            if (isExpandedWidth && uiState.copilotOpen) {
                Surface(
                    modifier = Modifier
                        .width(380.dp)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    CopilotPanel(
                        uiState = uiState,
                        viewModel = viewModel,
                        isListening = isListening,
                        isSpeaking = isSpeaking,
                        partialTranscript = partialTranscript,
                        fallbackNotice = fallbackNotice,
                        onDismissNotice = { voiceManager.clearNotice() },
                        onStartListening = { lang ->
                            voiceManager.startListening(lang) { transcript ->
                                viewModel.sendCopilotMessage(transcript) { reply, replyLang, speakEnabled ->
                                    voiceManager.speakIfEnabled(reply, replyLang, speakEnabled)
                                }
                            }
                        },
                        onStopListening = { voiceManager.stopListening() },
                        onToggleVoiceOutput = {
                            val enabled = viewModel.toggleVoiceOutput()
                            if (!enabled) voiceManager.stopSpeaking()
                        },
                        onStopSpeaking = { voiceManager.stopSpeaking() },
                        onSendMessage = { msg ->
                            viewModel.sendCopilotMessage(msg) { reply, replyLang, speakEnabled ->
                                voiceManager.speakIfEnabled(reply, replyLang, speakEnabled)
                            }
                        },
                        onClose = {
                            voiceManager.stopSpeaking()
                            viewModel.setCopilotOpen(false)
                        }
                    )
                }
            }
        }

        if (!isExpandedWidth && uiState.copilotOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = {
                    voiceManager.stopSpeaking()
                    viewModel.setCopilotOpen(false)
                },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
                dragHandle = null
            ) {
                Box(modifier = Modifier.fillMaxHeight(0.88f)) {
                    CopilotPanel(
                        uiState = uiState,
                        viewModel = viewModel,
                        isListening = isListening,
                        isSpeaking = isSpeaking,
                        partialTranscript = partialTranscript,
                        fallbackNotice = fallbackNotice,
                        onDismissNotice = { voiceManager.clearNotice() },
                        onStartListening = { lang ->
                            voiceManager.startListening(lang) { transcript ->
                                viewModel.sendCopilotMessage(transcript) { reply, replyLang, speakEnabled ->
                                    voiceManager.speakIfEnabled(reply, replyLang, speakEnabled)
                                }
                            }
                        },
                        onStopListening = { voiceManager.stopListening() },
                        onToggleVoiceOutput = {
                            val enabled = viewModel.toggleVoiceOutput()
                            if (!enabled) voiceManager.stopSpeaking()
                        },
                        onStopSpeaking = { voiceManager.stopSpeaking() },
                        onSendMessage = { msg ->
                            viewModel.sendCopilotMessage(msg) { reply, replyLang, speakEnabled ->
                                voiceManager.speakIfEnabled(reply, replyLang, speakEnabled)
                            }
                        },
                        onClose = {
                            voiceManager.stopSpeaking()
                            viewModel.setCopilotOpen(false)
                        }
                    )
                }
            }
        }
    }
}
