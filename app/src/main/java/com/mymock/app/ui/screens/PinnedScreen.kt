package com.mymock.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mymock.app.core.CoordinateParser
import com.mymock.app.domain.model.MockSessionState
import com.mymock.app.domain.model.SavedLocation
import com.mymock.app.ui.components.SavePinDialog
import com.mymock.app.ui.theme.MyMockPalette

@Composable
fun PinnedScreen(
    locations: List<SavedLocation>,
    mockSession: MockSessionState,
    filterQuery: String,
    onFilterChange: (String) -> Unit,
    onOpenOnMap: (SavedLocation) -> Unit,
    onTogglePlayLocation: (SavedLocation, Boolean) -> Unit,
    onTogglePin: (SavedLocation) -> Unit,
    onRename: (Long, String) -> Unit,
    onDelete: (SavedLocation) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingItem by remember { mutableStateOf<SavedLocation?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MyMockPalette.SlateBg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Lokasi Tersimpan",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 18.dp, bottom = 12.dp)
        )

        OutlinedTextField(
            value = filterQuery,
            onValueChange = onFilterChange,
            placeholder = { Text("Cari lokasi tersimpan...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (filterQuery.isNotEmpty()) {
                    IconButton(onClick = { onFilterChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MyMockPalette.SlateCard,
                unfocusedContainerColor = MyMockPalette.SlateCard,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MyMockPalette.SlateBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (locations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (filterQuery.isBlank()) {
                        "Belum ada lokasi tersimpan.\nPilih titik di Peta, lalu ketuk tombol Simpan untuk menandai lokasi favorit Anda."
                    } else {
                        "Tidak ditemukan lokasi dengan kata kunci \"$filterQuery\"."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(locations, key = { it.id }) { item ->
                    val isActive = mockSession.isMatchingLocation(
                        lat = item.latitude,
                        lng = item.longitude,
                        itemSavedId = item.id
                    )

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (isActive) Color(0xFF132620) else MyMockPalette.SlateCard,
                        border = BorderStroke(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = when {
                                isActive -> MyMockPalette.ActiveEmerald
                                item.isPinned -> MyMockPalette.PinAmber.copy(alpha = 0.35f)
                                else -> MyMockPalette.SlateBorder
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenOnMap(item) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(onClick = { onTogglePin(item) }) {
                                Icon(
                                    imageVector = if (item.isPinned) {
                                        Icons.Rounded.PushPin
                                    } else {
                                        Icons.Outlined.PushPin
                                    },
                                    contentDescription = if (item.isPinned) {
                                        "Lepas Tanda Atas"
                                    } else {
                                        "Tandai di Atas"
                                    },
                                    tint = if (item.isPinned) {
                                        MyMockPalette.PinAmber
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    }
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (isActive) {
                                        ActiveBadgePill()
                                    }
                                }
                                item.address?.takeIf { it.isNotBlank() }?.let { addr ->
                                    Text(
                                        text = addr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = CoordinateParser.format(item.latitude, item.longitude),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = FontFamily.Monospace
                                    ),
                                    color = if (isActive) {
                                        MyMockPalette.ActiveEmerald
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            }

                            FilledTonalIconButton(
                                onClick = { onTogglePlayLocation(item, isActive) },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = if (isActive) {
                                        MyMockPalette.StopCoral.copy(alpha = 0.22f)
                                    } else {
                                        MyMockPalette.ActiveEmeraldBg
                                    },
                                    contentColor = if (isActive) {
                                        MyMockPalette.StopCoral
                                    } else {
                                        MyMockPalette.ActiveEmerald
                                    }
                                ),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = if (isActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isActive) "Matikan Lokasi" else "Aktifkan Lokasi"
                                )
                            }

                            IconButton(
                                onClick = { editingItem = item },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Ubah Nama",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDelete(item) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Hapus",
                                    tint = MyMockPalette.StopCoral,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingItem?.let { target ->
        SavePinDialog(
            title = "Ubah Nama Lokasi",
            initialName = target.name,
            confirmText = "Simpan",
            onDismiss = { editingItem = null },
            onConfirm = { updatedName ->
                onRename(target.id, updatedName)
                editingItem = null
            }
        )
    }
}

@Composable
internal fun ActiveBadgePill() {
    Surface(
        shape = RoundedCornerShape(50),
        color = MyMockPalette.ActiveEmeraldBg,
        border = BorderStroke(1.dp, MyMockPalette.ActiveEmerald.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(MyMockPalette.ActiveEmerald)
            )
            Text(
                text = "Aktif",
                style = MaterialTheme.typography.labelMedium,
                color = MyMockPalette.ActiveEmerald
            )
        }
    }
}
