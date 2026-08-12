package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FrameworkXmlPatchItem
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SysPermTheme {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}

enum class NavItem(val title: String, val icon: ImageVector, val tag: String) {
    STATUS("Status", Icons.Default.Adb, "nav_status"),
    PATCHES("Patches", Icons.Default.Extension, "nav_patches"),
    PERMISSIONS("App Perms", Icons.Default.Apps, "nav_permissions"),
    CONSOLE("Console", Icons.Default.Terminal, "nav_console"),
    BACKUPS("Backups", Icons.Default.Shield, "nav_backups")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: MainViewModel) {
    var selectedTab by remember { mutableStateOf(NavItem.STATUS) }

    val shizukuStatus by viewModel.shizukuStatus.collectAsStateWithLifecycle()
    val frameworkPatches by viewModel.frameworkPatches.collectAsStateWithLifecycle()
    val installedPackages by viewModel.installedPackages.collectAsStateWithLifecycle()
    val selectedPackage by viewModel.selectedPackage.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val preflightResult by viewModel.preflightResult.collectAsStateWithLifecycle()
    val commandLogs by viewModel.commandLogs.collectAsStateWithLifecycle()
    val safetyBackups by viewModel.safetyBackups.collectAsStateWithLifecycle()
    val isExecuting by viewModel.isExecuting.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = CyberCyanPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "SysPerm Shizuku",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                            Text(
                                text = "ADB & System Framework Manager",
                                fontSize = 10.sp,
                                color = TextSecondaryDark
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CyberBgDark,
                    titleContentColor = TextPrimaryDark
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = CyberSurfaceDark,
                contentColor = TextPrimaryDark,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavItem.values().forEach { item ->
                    NavigationBarItem(
                        selected = selectedTab == item,
                        onClick = { selectedTab = item },
                        icon = { Icon(imageVector = item.icon, contentDescription = item.title) },
                        label = { Text(item.title, fontSize = 10.sp, fontWeight = if (selectedTab == item) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberBgDark,
                            selectedTextColor = CyberCyanPrimary,
                            indicatorColor = CyberCyanPrimary,
                            unselectedIconColor = TextMutedDark,
                            unselectedTextColor = TextMutedDark
                        ),
                        modifier = Modifier.testTag(item.tag)
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = CyberBgDark
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                NavItem.STATUS -> ShizukuStatusScreen(
                    status = shizukuStatus,
                    onRefresh = { viewModel.refreshStatus() },
                    onRequestPermission = { viewModel.requestShizukuPermission() }
                )
                NavItem.PATCHES -> FrameworkPatchScreen(
                    patches = frameworkPatches,
                    preflightResult = preflightResult,
                    isExecuting = isExecuting,
                    onRunPreflight = { patch -> viewModel.runPreflightCheck(patch) },
                    onApplyPatch = { patch -> viewModel.applyPatch(patch) },
                    onClearPreflightResult = { viewModel.clearPreflightResult() }
                )
                NavItem.PERMISSIONS -> AppPermissionsScreen(
                    packages = installedPackages,
                    searchQuery = searchQuery,
                    selectedPackage = selectedPackage,
                    isExecuting = isExecuting,
                    onSearchQueryChange = { q -> viewModel.setSearchQuery(q) },
                    onSelectPackage = { pkg -> viewModel.selectPackage(pkg) },
                    onTogglePermission = { pkgName, permName, grant ->
                        viewModel.togglePermission(pkgName, permName, grant)
                    }
                )
                NavItem.CONSOLE -> ShizukuConsoleScreen(
                    commandLogs = commandLogs,
                    isExecuting = isExecuting,
                    onExecuteCommand = { cmd -> viewModel.executeConsoleCommand(cmd) },
                    onClearLogs = { viewModel.clearLogs() }
                )
                NavItem.BACKUPS -> SafetyBackupScreen(
                    backups = safetyBackups,
                    isExecuting = isExecuting,
                    onCreateBackup = { name -> viewModel.createBackup(name) },
                    onRestoreBackup = { backup -> viewModel.restoreBackup(backup) },
                    onDeleteBackup = { backup -> viewModel.deleteBackup(backup) }
                )
            }
        }
    }
}
