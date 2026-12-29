package com.awaazpay.soundbox

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.awaazpay.soundbox.data.PaymentTransaction
import com.awaazpay.soundbox.data.TxDirection
import com.awaazpay.soundbox.ui.components.LocalRemoteConfig
import com.awaazpay.soundbox.ui.components.TransactionDetailSheet
import com.awaazpay.soundbox.ui.screens.AdminPanelScreen
import com.awaazpay.soundbox.ui.screens.HisaabScreen
import com.awaazpay.soundbox.ui.screens.HomeScreen
import com.awaazpay.soundbox.ui.screens.LinkDeviceScreen
import com.awaazpay.soundbox.ui.screens.ManualEntrySheet
import com.awaazpay.soundbox.ui.screens.SettingsScreen
import com.awaazpay.soundbox.ui.screens.SimulateSheet
import com.awaazpay.soundbox.ui.screens.WalletsScreen
import com.awaazpay.soundbox.ui.state.MainViewModel
import com.awaazpay.soundbox.ui.theme.AwaazPayTheme
import com.awaazpay.soundbox.ui.theme.CardWhite
import com.awaazpay.soundbox.ui.theme.EmeraldPrimary
import com.awaazpay.soundbox.ui.theme.EmeraldSoft
import com.awaazpay.soundbox.ui.theme.SurfaceBg
import com.awaazpay.soundbox.util.PermissionUtils

private enum class NavTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    HISAAB("Hisaab", Icons.AutoMirrored.Rounded.ReceiptLong),
    LINK("Link", Icons.Rounded.Link),
    SETTINGS("Settings", Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AwaazPayTheme {
                AwaazPayRoot(viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissions()
    }
}

@Composable
private fun AwaazPayRoot(vm: MainViewModel) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val remoteConfig by vm.remoteConfig.collectAsStateWithLifecycle()
    val remoteSyncStatus by vm.remoteSyncStatus.collectAsStateWithLifecycle()
    val isRemoteSyncing by vm.isRemoteSyncing.collectAsStateWithLifecycle()
    val allTransactions by vm.allTransactions.collectAsStateWithLifecycle()
    val todayTransactions by vm.todayTransactions.collectAsStateWithLifecycle()
    val todaySummary by vm.todaySummary.collectAsStateWithLifecycle()
    val todayBreakdown by vm.todayBreakdown.collectAsStateWithLifecycle()
    val permissions by vm.permissions.collectAsStateWithLifecycle()
    val urduAvailable by vm.urduVoiceAvailable.collectAsStateWithLifecycle()
    val isSpeaking by vm.isSpeaking.collectAsStateWithLifecycle()
    val linkStatus by vm.linkStatus.collectAsStateWithLifecycle()
    val toast by vm.toastMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(NavTab.HOME) }
    var showWallets by remember { mutableStateOf(false) }
    var showAdmin by remember { mutableStateOf(false) }
    var showManualSheet by remember { mutableStateOf(false) }
    var showSimulateSheet by remember { mutableStateOf(false) }
    var selectedTx by remember { mutableStateOf<PaymentTransaction?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    val postNotifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { vm.refreshPermissions() }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissions.postNotificationsGranted) {
            postNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(toast) {
        toast?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearToast()
        }
    }

    CompositionLocalProvider(LocalRemoteConfig provides remoteConfig) {
        if (showWallets) {
            WalletsScreen(
                enabledIds = settings.enabledWalletIds,
                onToggleWallet = vm::toggleWallet,
                onSetAll = vm::setAllWallets,
                onBack = { showWallets = false }
            )
            return@CompositionLocalProvider
        }

        if (showAdmin) {
            AdminPanelScreen(
                config = remoteConfig,
                syncStatus = remoteSyncStatus,
                isSyncing = isRemoteSyncing,
                totalTxCount = allTransactions.size,
                todayTxCount = todayTransactions.size,
                activeWalletsCount = settings.enabledWalletIds.size,
                adminPin = vm.getAdminPin(),
                onSaveConfig = vm::saveRemoteConfigOverride,
                onSyncRemote = vm::syncRemoteConfigFromGitHub,
                onResetDefaults = vm::resetRemoteConfigDefaults,
                onChangePin = vm::saveAdminPin,
                onExportConfigJson = vm::exportRemoteConfigJson,
                onBack = { showAdmin = false }
            )
            return@CompositionLocalProvider
        }

        Scaffold(
            containerColor = SurfaceBg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                NavigationBar(containerColor = CardWhite) {
                    NavTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldSoft
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (currentTab) {
                    NavTab.HOME -> HomeScreen(
                        settings = settings,
                        summary = todaySummary,
                        breakdown = todayBreakdown,
                        recentTransactions = todayTransactions.ifEmpty { allTransactions },
                        permissions = permissions,
                        isSpeaking = isSpeaking,
                        onToggleSoundbox = vm::toggleSoundbox,
                        onOpenNotificationAccess = { PermissionUtils.openNotificationListenerSettings(context) },
                        onRequestBatteryExemption = { PermissionUtils.requestIgnoreBatteryOptimization(context) },
                        onOpenSimulate = { showSimulateSheet = true },
                        onOpenManualEntry = { showManualSheet = true },
                        onTestVoice = vm::speakSample,
                        onExportPdf = { vm.exportPdf("Today", todayTransactions.ifEmpty { allTransactions }) },
                        onViewAllHistory = { currentTab = NavTab.HISAAB },
                        onOpenWallets = { showWallets = true },
                        onSelectTransaction = { selectedTx = it }
                    )

                    NavTab.HISAAB -> HisaabScreen(
                        allTransactions = allTransactions,
                        onOpenManualEntry = { showManualSheet = true },
                        onExportPdf = vm::exportPdf,
                        onSelectTransaction = { selectedTx = it }
                    )

                    NavTab.LINK -> LinkDeviceScreen(
                        settings = settings,
                        status = linkStatus,
                        pairingPayload = vm.getPairingPayload(),
                        localIp = vm.getLocalIp(),
                        onSelectRole = vm::setLinkRole,
                        onRegeneratePin = vm::regenerateLinkPin,
                        onTestRelay = {
                            vm.simulatePayment(500.0, "easypaisa", "Counter Test", TxDirection.INCOMING)
                        }
                    )

                    NavTab.SETTINGS -> SettingsScreen(
                        settings = settings,
                        permissions = permissions,
                        urduVoiceAvailable = urduAvailable,
                        onUpdateSettings = vm::updateSettings,
                        onToggleGuardService = vm::toggleGuardService,
                        onSetLanguage = vm::setVoiceLanguage,
                        onTestVoice = vm::speakSample,
                        onInstallUrduVoice = vm::openInstallUrduVoice,
                        onOpenWallets = { showWallets = true },
                        onOpenAdminPanel = { showAdmin = true },
                        onOpenNotificationAccess = { PermissionUtils.openNotificationListenerSettings(context) },
                        onRequestBatteryExemption = { PermissionUtils.requestIgnoreBatteryOptimization(context) },
                        onExportPdf = { vm.exportPdf("All Time", allTransactions) },
                        onClearSimulated = vm::clearSimulated
                    )
                }
            }
        }

        if (showManualSheet) {
            ManualEntrySheet(
                onDismiss = { showManualSheet = false },
                onSave = vm::addManualEntry
            )
        }

        if (showSimulateSheet) {
            SimulateSheet(
                onDismiss = { showSimulateSheet = false },
                onSimulate = vm::simulatePayment
            )
        }

        selectedTx?.let { tx ->
            TransactionDetailSheet(
                tx = tx,
                onDismiss = { selectedTx = null },
                onReplayVoice = { vm.replayTransaction(tx) },
                onDelete = {
                    vm.deleteTransaction(tx)
                    selectedTx = null
                }
            )
        }
    }
}
