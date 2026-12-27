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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mymock.app.core.CoordinateParser
import com.mymock.app.domain.model.MockHistoryItem
import com.mymock.app.domain.model.MockSessionState
import com.mymock.app.ui.theme.MyMockPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    items: List<MockHistoryItem>,
    mockSession: MockSessionState,
    filterQuery: String,
    onFilterChange: (String) -> Unit,
    onOpenOnMap: (MockHistoryItem) -> Unit,
    onTogglePlayHistory: (MockHistoryItem, Boolean) -> Unit,
    onPinHistoryItem: (MockHistoryItem) -> Unit,
    onDeleteItem: (MockHistoryItem) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = remember {
        SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.forLanguageTag("id-ID"))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MyMockPalette.SlateBg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Riwayat Lokasi",
                style = MaterialTheme.typography.titleLarge
            )
            if (items.isNotEmpty()) {
                TextButton(onClick = onClearAll) {
                    Text("Hapus Semua", color = MyMockPalette.StopCoral)
                }
            }
        }

        OutlinedTextField(
            value = filterQuery,
            onValueChange = onFilterChange,
            placeholder = { Text("Cari riwayat lokasi...") },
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

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (filterQuery.isBlank()) {
                        "Belum ada riwayat.\nLokasi yang pernah Anda aktifkan akan tercatat otomatis di sini."
                    } else {
                        "Tidak ditemukan riwayat dengan kata kunci \"$filterQuery\"."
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
                items(items, key = { it.id }) { item ->
                    val isActive = mockSession.isMatchingLocation(
                        lat = item.latitude,
                        lng = item.longitude,
                        itemSavedId = item.savedLocationId
                    )

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (isActive) Color(0xFF132620) else MyMockPalette.SlateCard,
                        border = BorderStroke(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = if (isActive) MyMockPalette.ActiveEmerald else MyMockPalette.SlateBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenOnMap(item) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (isActive) {
                                        ActiveBadgePill()
                                    }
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
                                Text(
                                    text = formatter.format(Date(item.usedAt)),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            FilledTonalIconButton(
                                onClick = { onTogglePlayHistory(item, isActive) },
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
                                    contentDescription = if (isActive) "Matikan Lokasi" else "Aktifkan Kembali"
                                )
                            }

                            IconButton(
                                onClick = { onPinHistoryItem(item) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkAdd,
                                    contentDescription = "Simpan ke Favorit",
                                    tint = MyMockPalette.PinAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteItem(item) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Hapus Riwayat",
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
}
