package com.mymock.app.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mymock.app.domain.model.MockSessionState
import com.mymock.app.domain.model.SearchResult
import com.mymock.app.ui.MapUiState
import com.mymock.app.ui.components.LocationControlCard
import com.mymock.app.ui.components.MyMockMapView
import com.mymock.app.ui.components.SearchOverlayBar
import com.mymock.app.ui.theme.MyMockPalette

@Composable
fun MapScreen(
    mapState: MapUiState,
    mockSession: MockSessionState,
    isEnvironmentReady: Boolean,
    onMapCenterChanged: (Double, Double) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSelectSearchResult: (SearchResult) -> Unit,
    onPinCurrentClick: () -> Unit,
    onToggleMockClick: () -> Unit,
    onOpenSetupClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        MyMockMapView(
            cameraCommand = mapState.cameraCommand,
            onCenterChanged = onMapCenterChanged,
            modifier = Modifier.fillMaxSize()
        )

        // Center target pin fixed at viewport center (tip points precisely to center coordinate)
        Icon(
            imageVector = Icons.Rounded.LocationOn,
            contentDescription = "Pin Lokasi Target",
            tint = if (mockSession.isMocking) {
                MyMockPalette.MockActiveGreen
            } else {
                MaterialTheme.colorScheme.primary
            },
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-20).dp)
                .size(44.dp)
        )

        SearchOverlayBar(
            query = mapState.searchQuery,
            results = mapState.searchResults,
            isSearching = mapState.isSearching,
            onQueryChange = onSearchQueryChange,
            onClear = onClearSearch,
            onSelectResult = onSelectSearchResult,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        )

        LocationControlCard(
            label = mapState.selectedLabel,
            address = if (mapState.isResolvingAddress) "Memuat alamat..." else mapState.selectedAddress,
            latitude = mapState.selectedLat,
            longitude = mapState.selectedLng,
            isMocking = mockSession.isMocking,
            isEnvironmentReady = isEnvironmentReady,
            onPinClick = onPinCurrentClick,
            onToggleMockClick = onToggleMockClick,
            onSetupClick = onOpenSetupClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        )
    }
}
