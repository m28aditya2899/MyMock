package com.mymock.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mymock.app.domain.model.MapStyle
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
    mapStyle: MapStyle,
    mockSession: MockSessionState,
    isEnvironmentReady: Boolean,
    onMapCenterChanged: (Double, Double) -> Unit,
    onSelectMapStyle: (MapStyle) -> Unit,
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
        MyMockPalette.AccentBlue
    }
    var isMapReady by remember { mutableStateOf(false) }
    var showStylePicker by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MyMockPalette.SlateBg)
    ) {
        MyMockMapView(
            mapStyle = mapStyle,
            initialLatitude = mapState.selectedLat,
            initialLongitude = mapState.selectedLng,
            cameraCommand = mapState.cameraCommand,
            onCenterChanged = onMapCenterChanged,
            onMapReady = { isMapReady = true },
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
                    .background(pinColor.copy(alpha = 0.24f))
                    .border(1.5.dp, pinColor.copy(alpha = 0.8f), CircleShape)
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
                tint = Color.Black.copy(alpha = 0.35f),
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

        // Animasi transisi halus (radar pulse + fade-out) menutupi inisialisasi peta awal
        AnimatedVisibility(
            visible = !isMapReady,
            exit = fadeOut(
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            MapLoadingOverlay()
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
                .displayCutoutPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Pemilih Gaya Peta (Gelap Modern, Terang Modern, Satelit)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(
                    visible = showStylePicker,
                    enter = fadeIn(tween(180)) + expandHorizontally(expandFrom = Alignment.End),
                    exit = fadeOut(tween(150)) + shrinkHorizontally(shrinkTowards = Alignment.End)
                ) {
                    MapStylePickerPill(
                        selected = mapStyle,
                        onSelect = { style ->
                            onSelectMapStyle(style)
                            showStylePicker = false
                        }
                    )
                }

                Surface(
                    onClick = { showStylePicker = !showStylePicker },
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 8.dp,
                    color = if (showStylePicker) {
                        MyMockPalette.AccentContainerDark
                    } else {
                        MyMockPalette.SlateCard.copy(alpha = 0.96f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (showStylePicker) MyMockPalette.AccentBlue else MyMockPalette.SlateBorder
                    ),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = "Ubah Gaya Peta",
                            tint = if (showStylePicker) {
                                MyMockPalette.AccentBlue
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            LocationControlCard(
                label = mapState.selectedLabel,
                address = if (mapState.isResolvingAddress) "Memuat alamat..." else mapState.selectedAddress,
                latitude = mapState.selectedLat,
                longitude = mapState.selectedLng,
                isMocking = mockSession.isMocking,
                isEnvironmentReady = isEnvironmentReady,
                onPinClick = onPinCurrentClick,
                onToggleMockClick = onToggleMockClick,
                onSetupClick = onOpenSetupClick
            )
        }
    }
}

@Composable
private fun MapStylePickerPill(
    selected: MapStyle,
    onSelect: (MapStyle) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 8.dp,
        color = MyMockPalette.SlateCard.copy(alpha = 0.97f),
        border = BorderStroke(1.dp, MyMockPalette.SlateBorder)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MapStyle.entries.forEach { style ->
                val isSelected = style == selected
                val icon = when (style) {
                    MapStyle.DARK_MODERN -> Icons.Rounded.DarkMode
                    MapStyle.LIGHT_MODERN -> Icons.Rounded.LightMode
                    MapStyle.SATELLITE -> Icons.Rounded.SatelliteAlt
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) MyMockPalette.AccentContainerDark else Color.Transparent
                        )
                        .clickable { onSelect(style) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) {
                            MyMockPalette.AccentBlue
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = style.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) {
                            MyMockPalette.AccentBlue
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MapLoadingOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "mapRadar")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MyMockPalette.SlateBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .scale(pulseScale)
                        .alpha(pulseAlpha)
                        .clip(CircleShape)
                        .background(MyMockPalette.AccentBlue.copy(alpha = 0.35f))
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MyMockPalette.AccentContainerDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MyMockPalette.AccentBlue,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Text(
                text = "Menyiapkan peta...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
