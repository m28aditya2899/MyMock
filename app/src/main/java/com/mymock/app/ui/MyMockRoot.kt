package com.mymock.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Map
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mymock.app.ui.components.SavePinDialog
import com.mymock.app.ui.components.SetupWizardSheet
import com.mymock.app.ui.screens.HistoryScreen
import com.mymock.app.ui.screens.MapScreen
import com.mymock.app.ui.screens.PinnedScreen
import com.mymock.app.ui.theme.MyMockPalette

private enum class MyMockTab(val label: String, val icon: ImageVector) {
    MAP("Peta", Icons.Rounded.Map),
    PINNED("Tersimpan", Icons.Rounded.Bookmark),
    HISTORY("Riwayat", Icons.Rounded.History)
}

@Composable
fun MyMockRoot(
    viewModel: MainViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapState by viewModel.mapState.collectAsStateWithLifecycle()
    val mockSession by viewModel.mockSession.collectAsStateWithLifecycle()
    val envStatus by viewModel.envStatus.collectAsStateWithLifecycle()
    val showSetupSheet by viewModel.showSetupSheet.collectAsStateWithLifecycle()
    val savedLocations by viewModel.savedLocations.collectAsStateWithLifecycle()
    val historyItems by viewModel.historyItems.collectAsStateWithLifecycle()
    val pinnedFilter by viewModel.pinnedFilter.collectAsStateWithLifecycle()
    val historyFilter by viewModel.historyFilter.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MyMockTab.MAP) }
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

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshEnvironmentStatus()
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
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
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
                mockSession = mockSession,
                isEnvironmentReady = envStatus.isReady,
                onMapCenterChanged = viewModel::onMapCenterChanged,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onClearSearch = viewModel::clearSearch,
                onSelectSearchResult = viewModel::selectSearchResult,
                onPinCurrentClick = { showSavePinDialog = true },
                onToggleMockClick = viewModel::toggleMockCurrentSelection,
                onOpenSetupClick = viewModel::openSetupSheet,
                modifier = Modifier.fillMaxSize()
            )

            AnimatedVisibility(
                visible = currentTab == MyMockTab.PINNED,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(180))
            ) {
                PinnedScreen(
                    locations = savedLocations,
                    filterQuery = pinnedFilter,
                    onFilterChange = viewModel::onPinnedFilterChange,
                    onActivateLocation = { saved ->
                        currentTab = MyMockTab.MAP
                        viewModel.startMock(
                            latitude = saved.latitude,
                            longitude = saved.longitude,
                            label = saved.name,
                            address = saved.address,
                            savedLocationId = saved.id
                        )
                    },
                    onTogglePin = viewModel::togglePin,
                    onRename = viewModel::renamePin,
                    onDelete = viewModel::deleteSaved,
                    modifier = Modifier.fillMaxSize()
                )
            }

            AnimatedVisibility(
                visible = currentTab == MyMockTab.HISTORY,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(180))
            ) {
                HistoryScreen(
                    items = historyItems,
                    filterQuery = historyFilter,
                    onFilterChange = viewModel::onHistoryFilterChange,
                    onActivateHistory = { history ->
                        currentTab = MyMockTab.MAP
                        viewModel.startMock(
                            latitude = history.latitude,
                            longitude = history.longitude,
                            label = history.label,
                            address = history.address,
                            savedLocationId = history.savedLocationId
                        )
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
            onOpenDeveloperOptions = {
                context.startActivity(viewModel.developerOptionsIntent())
            },
            onDismiss = viewModel::dismissSetupSheet
        )
    }
}
