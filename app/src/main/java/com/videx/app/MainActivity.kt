package com.videx.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.videx.app.security.SmsInboxScanner
import com.videx.app.ui.VidexTab
import com.videx.app.ui.VidexViewModel
import com.videx.app.ui.components.AboutVidexDialog
import com.videx.app.ui.components.VidexTopBar
import com.videx.app.ui.screens.CreateStudioScreen
import com.videx.app.ui.screens.GenerationStatusScreen
import com.videx.app.ui.screens.PhoneLoginScreen
import com.videx.app.ui.screens.ProjectsLibraryScreen
import com.videx.app.ui.screens.SettingsPremiumScreen
import com.videx.app.ui.screens.VideoPlayerScreen
import com.videx.app.ui.theme.CinemaCyan
import com.videx.app.ui.theme.CinemaCyanContainer
import com.videx.app.ui.theme.DeepSurface
import com.videx.app.ui.theme.ElevatedSurface
import com.videx.app.ui.theme.ObsidianBg
import com.videx.app.ui.theme.TextPrimary
import com.videx.app.ui.theme.TextSecondary
import com.videx.app.ui.theme.VidexTheme
import com.videx.app.util.PhoneNormalizer

class MainActivity : ComponentActivity() {
    private val viewModel: VidexViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                VidexTheme {
                    VidexRootApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun VidexRootApp(viewModel: VidexViewModel) {
    val context = LocalContext.current
    val accountState by viewModel.accountState.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val activeGenId by viewModel.activeGenerationProjectId.collectAsStateWithLifecycle()
    val activePlayerId by viewModel.selectedPlayerProjectId.collectAsStateWithLifecycle()
    val showAbout by viewModel.showAboutDialog.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var hasSmsPermissions by remember {
        mutableStateOf(
            SmsInboxScanner.hasReceiveSmsPermission(context) &&
                SmsInboxScanner.hasReadSmsPermission(context)
        )
    }

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = (result[Manifest.permission.RECEIVE_SMS] == true) &&
            (result[Manifest.permission.READ_SMS] == true)
        hasSmsPermissions = granted
        if (granted) {
            viewModel.scanSmsManuallyForRecovery()
        }
    }

    val requestSmsPermissions: () -> Unit = {
        val perms = buildList {
            add(Manifest.permission.RECEIVE_SMS)
            add(Manifest.permission.READ_SMS)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
        smsPermissionLauncher.launch(perms)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Gatekeeper: Mandatory phone login on first run before entering studio
    if (!accountState.isLoggedIn) {
        Scaffold(
            containerColor = ObsidianBg,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ElevatedSurface,
                        contentColor = TextPrimary
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                PhoneLoginScreen(
                    phoneError = formState.phoneError,
                    onClearError = viewModel::clearPhoneError,
                    onSubmitPhone = viewModel::savePhoneAndLogin
                )
            }
        }
        return
    }

    // Check SMS permission state when entering main app
    LaunchedEffect(accountState.isLoggedIn) {
        hasSmsPermissions = SmsInboxScanner.hasReceiveSmsPermission(context) &&
            SmsInboxScanner.hasReadSmsPermission(context)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBg,
            topBar = {
                VidexTopBar(
                    isPremium = accountState.isPremium,
                    onAboutClick = { viewModel.openAboutDialog(true) }
                )
            },
            bottomBar = {
                if (!useNavigationRail && activeGenId == null && activePlayerId == null) {
                    NavigationBar(
                        containerColor = DeepSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        VidexTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.labelAr
                                    )
                                },
                                label = { Text(tab.labelAr) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CinemaCyan,
                                    selectedTextColor = CinemaCyan,
                                    indicatorColor = CinemaCyanContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            },
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ElevatedSurface,
                        contentColor = TextPrimary
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail && activeGenId == null && activePlayerId == null) {
                    NavigationRail(containerColor = DeepSurface) {
                        VidexTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.labelAr
                                    )
                                },
                                label = { Text(tab.labelAr) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CinemaCyan,
                                    selectedTextColor = CinemaCyan,
                                    indicatorColor = CinemaCyanContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when {
                        activeGenId != null -> {
                            GenerationStatusScreen(
                                projectId = activeGenId!!,
                                viewModel = viewModel,
                                onOpenPlayer = { id -> viewModel.openPlayer(id) },
                                onBackToLibrary = { viewModel.closeGenerationStatus() }
                            )
                        }
                        activePlayerId != null -> {
                            VideoPlayerScreen(
                                projectId = activePlayerId!!,
                                isPremium = accountState.isPremium,
                                viewModel = viewModel,
                                onBack = { viewModel.closePlayer() }
                            )
                        }
                        currentTab == VidexTab.CREATE -> {
                            CreateStudioScreen(
                                formState = formState,
                                isPremium = accountState.isPremium,
                                isMockMode = viewModel.isMockMode,
                                onPromptChange = viewModel::updatePrompt,
                                onDurationSelect = viewModel::selectDuration,
                                onAspectSelect = viewModel::selectAspectRatio,
                                onResolutionSelect = viewModel::selectResolution,
                                onToggleMusic = viewModel::toggleMusic,
                                onToggleVoiceover = viewModel::toggleVoiceover,
                                onToggleTransitions = viewModel::toggleSmoothTransitions,
                                onCreateClick = viewModel::startVideoGeneration
                            )
                        }
                        currentTab == VidexTab.LIBRARY -> {
                            ProjectsLibraryScreen(
                                projects = projects,
                                onCreateNew = { viewModel.selectTab(VidexTab.CREATE) },
                                onOpenPlayer = { proj -> viewModel.openPlayer(proj.id) },
                                onOpenStatus = { proj -> viewModel.openGenerationStatus(proj.id) },
                                onResume = { proj -> viewModel.resumeProject(proj) },
                                onShare = { proj -> viewModel.shareVideo(proj) },
                                onDelete = { id -> viewModel.deleteProject(id) }
                            )
                        }
                        currentTab == VidexTab.SETTINGS -> {
                            SettingsPremiumScreen(
                                accountState = accountState,
                                hasSmsPermissions = hasSmsPermissions,
                                onRequestSmsPermissions = requestSmsPermissions,
                                onScanSmsHistory = {
                                    if (!hasSmsPermissions) {
                                        requestSmsPermissions()
                                    } else {
                                        viewModel.scanSmsManuallyForRecovery()
                                    }
                                },
                                onLogout = viewModel::logoutPhone
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAbout) {
        AboutVidexDialog(
            isPremium = accountState.isPremium,
            phoneDisplay = PhoneNormalizer.formatDisplay(accountState.phoneE164),
            onDismiss = { viewModel.openAboutDialog(false) }
        )
    }
}

private fun tabIcon(tab: VidexTab, selected: Boolean) = when (tab) {
    VidexTab.CREATE -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
    VidexTab.LIBRARY -> if (selected) Icons.Rounded.VideoLibrary else Icons.Outlined.VideoLibrary
    VidexTab.SETTINGS -> if (selected) Icons.Rounded.WorkspacePremium else Icons.Outlined.WorkspacePremium
}
