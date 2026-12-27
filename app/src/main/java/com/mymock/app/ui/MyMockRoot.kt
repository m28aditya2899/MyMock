package com.mymock.app.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mymock.app.data.remote.UpdateChecker
import com.mymock.app.ui.components.SavePinDialog
import com.mymock.app.ui.components.SetupWizardSheet
import com.mymock.app.ui.components.UpdateDialog
import com.mymock.app.ui.screens.HistoryScreen
import com.mymock.app.ui.screens.MapScreen
import com.mymock.app.ui.screens.PinnedScreen
import com.mymock.app.ui.screens.SettingsScreen
import com.mymock.app.ui.theme.MyMockPalette

private enum class MyMockTab(val label: String, val icon: ImageVector) {
    MAP("Peta", Icons.Rounded.Map),
    PINNED("Tersimpan", Icons.Rounded.Bookmark),
    HISTORY("Riwayat", Icons.Rounded.History),
    SETTINGS("Pengaturan", Icons.Rounded.Settings)
}

@Composable
fun MyMockRoot(
    viewModel: MainViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapState by viewModel.mapState.collectAsStateWithLifecycle()
    val mapStyle by viewModel.mapStyle.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val mockSession by viewModel.mockSession.collectAsStateWithLifecycle()
    val envStatus by viewModel.envStatus.collectAsStateWithLifecycle()
    val showSetupSheet by viewModel.showSetupSheet.collectAsStateWithLifecycle()
    val savedLocations by viewModel.savedLocations.collectAsStateWithLifecycle()
    val historyItems by viewModel.historyItems.collectAsStateWithLifecycle()
    val pinnedFilter by viewModel.pinnedFilter.collectAsStateWithLifecycle()
    val historyFilter by viewModel.historyFilter.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MyMockTab.MAP) }
    var lastOverlayTab by remember { mutableStateOf(MyMockTab.PINNED) }
    var showSavePinDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshEnvironmentStatus()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshEnvironmentStatus()
    }

    fun applyStatusBarForTab(tab: MyMockTab) {
        val window = (context as? Activity)?.window ?: return
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = false
        if (tab == MyMockTab.MAP) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.statusBars())
        } else {
            controller.show(WindowInsetsCompat.Type.statusBars())
        }
    }

    LaunchedEffect(currentTab) {
        applyStatusBarForTab(currentTab)
    }

    DisposableEffect(lifecycleOwner, currentTab) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshEnvironmentStatus()
                applyStatusBarForTab(currentTab)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(mockSession.errorMessage) {
        val error = mockSession.errorMessage
        if (!error.isNullOrBlank()) {
            snackbarHostState.showSnackbar(error)
            viewModel.clearServiceError()
            viewModel.openSetupSheet()
        }
    }

    Scaffold(
        containerColor = MyMockPalette.SlateBg,
        contentWindowInsets = WindowInsets.navigationBars,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Column {
                HorizontalDivider(color = MyMockPalette.SlateBorder)
                NavigationBar(
                    containerColor = MyMockPalette.SlateSurface
                ) {
                    MyMockTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentTab == tab,
                            onClick = {
                                if (tab != MyMockTab.MAP) {
                                    lastOverlayTab = tab
                                }
                                currentTab = tab
                            },
                            icon = {
                                if (tab == MyMockTab.SETTINGS && updateState.availableRelease != null) {
                                    BadgedBox(
                                        badge = {
                                            Badge(containerColor = MyMockPalette.ActiveEmerald)
                                        }
                                    ) {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(tab.icon, contentDescription = tab.label)
                                }
                            },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MyMockPalette.AccentBlue,
                                selectedTextColor = MyMockPalette.AccentBlue,
                                indicatorColor = MyMockPalette.AccentContainerDark,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        Box(modifier = contentModifier) {
            // Pertahankan peta tetap aktif di latar agar kembali ke tab Peta langsung mulus tanpa blink
            MapScreen(
                mapState = mapState,
                mapStyle = mapStyle,
                mockSession = mockSession,
                isEnvironmentReady = envStatus.isReady,
                onMapCenterChanged = viewModel::onMapCenterChanged,
                onSelectMapStyle = viewModel::selectMapStyle,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onClearSearch = viewModel::clearSearch,
                onSelectSearchResult = viewModel::selectSearchResult,
                onPinCurrentClick = { showSavePinDialog = true },
                onToggleMockClick = viewModel::toggleMockCurrentSelection,
                onOpenSetupClick = viewModel::openSetupSheet,
                modifier = Modifier.fillMaxSize()
            )

            // Satu kontainer gelap solid untuk tab non-peta sehingga saat pindah Tersimpan <-> Riwayat
            // latar peta di belakang tidak pernah terlihat tembus sekilas.
            AnimatedVisibility(
                visible = currentTab != MyMockTab.MAP,
                enter = fadeIn(tween(220, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(200, easing = FastOutSlowInEasing)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MyMockPalette.SlateBg)
                ) {
                    AnimatedContent(
                        targetState = lastOverlayTab,
                        transitionSpec = {
                            val toRight = targetState.ordinal > initialState.ordinal
                            val slideOffset = { fullWidth: Int ->
                                if (toRight) fullWidth / 10 else -fullWidth / 10
                            }
                            (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(220, easing = FastOutSlowInEasing), slideOffset)) togetherWith
                                (fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                                    slideOutHorizontally(tween(160, easing = FastOutSlowInEasing)) { -slideOffset(it) })
                        },
                        label = "secondaryTabTransition"
                    ) { overlayTab ->
                        when (overlayTab) {
                            MyMockTab.PINNED -> PinnedScreen(
                                locations = savedLocations,
                                mockSession = mockSession,
                                filterQuery = pinnedFilter,
                                onFilterChange = viewModel::onPinnedFilterChange,
                                onOpenOnMap = { saved ->
                                    currentTab = MyMockTab.MAP
                                    viewModel.focusLocation(
                                        latitude = saved.latitude,
                                        longitude = saved.longitude,
                                        label = saved.name,
                                        address = saved.address
                                    )
                                },
                                onTogglePlayLocation = { saved, isCurrentlyActive ->
                                    if (isCurrentlyActive) {
                                        viewModel.stopMock()
                                    } else {
                                        viewModel.startMock(
                                            latitude = saved.latitude,
                                            longitude = saved.longitude,
                                            label = saved.name,
                                            address = saved.address,
                                            savedLocationId = saved.id
                                        )
                                    }
                                },
                                onTogglePin = viewModel::togglePin,
                                onRename = viewModel::renamePin,
                                onDelete = viewModel::deleteSaved,
                                modifier = Modifier.fillMaxSize()
                            )

                            MyMockTab.HISTORY -> HistoryScreen(
                                items = historyItems,
                                mockSession = mockSession,
                                filterQuery = historyFilter,
                                onFilterChange = viewModel::onHistoryFilterChange,
                                onOpenOnMap = { history ->
                                    currentTab = MyMockTab.MAP
                                    viewModel.focusLocation(
                                        latitude = history.latitude,
                                        longitude = history.longitude,
                                        label = history.label,
                                        address = history.address
                                    )
                                },
                                onTogglePlayHistory = { history, isCurrentlyActive ->
                                    if (isCurrentlyActive) {
                                        viewModel.stopMock()
                                    } else {
                                        viewModel.startMock(
                                            latitude = history.latitude,
                                            longitude = history.longitude,
                                            label = history.label,
                                            address = history.address,
                                            savedLocationId = history.savedLocationId
                                        )
                                    }
                                },
                                onPinHistoryItem = { history ->
                                    viewModel.saveAsPin(
                                        name = history.label,
                                        address = history.address,
                                        latitude = history.latitude,
                                        longitude = history.longitude
                                    )
                                },
                                onDeleteItem = viewModel::deleteHistoryItem,
                                onClearAll = viewModel::clearAllHistory,
                                modifier = Modifier.fillMaxSize()
                            )

                            MyMockTab.SETTINGS -> SettingsScreen(
                                envStatus = envStatus,
                                updateState = updateState,
                                onOpenSetupWizard = viewModel::openSetupSheet,
                                onCheckUpdateClick = { viewModel.checkForUpdate(isManual = true) },
                                onDownloadUpdateClick = { url ->
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                },
                                onOpenReleasesPageClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(UpdateChecker.RELEASES_PAGE_URL))
                                    )
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            MyMockTab.MAP -> Unit
                        }
                    }
                }
            }
        }
    }

    if (showSavePinDialog) {
        SavePinDialog(
            title = "Simpan Lokasi Favorit",
            initialName = mapState.selectedLabel,
            onDismiss = { showSavePinDialog = false },
            onConfirm = { customName ->
                viewModel.saveCurrentAsPin(customName)
                showSavePinDialog = false
            }
        )
    }

    if (showSetupSheet) {
        SetupWizardSheet(
            status = envStatus,
            onRequestLocationPermission = {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            onRequestNotificationPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.refreshEnvironmentStatus()
                }
            },
            onOpenAboutPhone = {
                context.startActivity(viewModel.aboutPhoneIntent())
            },
            onOpenDeveloperOptions = {
                context.startActivity(viewModel.developerOptionsIntent())
            },
            onDismiss = viewModel::dismissSetupSheet
        )
    }

    val pendingRelease = updateState.availableRelease
    if (updateState.showDialog && pendingRelease != null) {
        UpdateDialog(
            release = pendingRelease,
            onDownloadClick = { url ->
                viewModel.dismissUpdateDialog()
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            },
            onDismiss = viewModel::dismissUpdateDialog
        )
    }
}
