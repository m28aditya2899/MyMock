package com.mymock.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    val pinColor = if (mockSession.isMocking) {
        MyMockPalette.ActiveEmerald
    } else {
        MyMockPalette.AccentBlueDark
    }

    Box(modifier = modifier.fillMaxSize()) {
        MyMockMapView(
            cameraCommand = mapState.cameraCommand,
            onCenterChanged = onMapCenterChanged,
            modifier = Modifier.fillMaxSize()
        )

        // Penanda titik target presisi di tengah peta (lingkaran target + pin)
        Box(
            modifier = Modifier.align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(pinColor.copy(alpha = 0.22f))
                    .border(1.5.dp, pinColor.copy(alpha = 0.7f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(pinColor)
            )
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = "Titik Lokasi Pilihan",
                tint = Color.Black.copy(alpha = 0.25f),
                modifier = Modifier
                    .offset(x = 1.dp, y = (-20).dp)
                    .size(46.dp)
            )
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = "Titik Lokasi Pilihan",
                tint = pinColor,
                modifier = Modifier
                    .offset(y = (-22).dp)
                    .size(44.dp)
            )
        }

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
