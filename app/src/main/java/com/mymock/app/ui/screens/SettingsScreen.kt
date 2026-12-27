package com.mymock.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mymock.app.BuildConfig
import com.mymock.app.domain.model.MockEnvironmentStatus
import com.mymock.app.ui.UpdateUiState
import com.mymock.app.ui.theme.MyMockPalette

@Composable
fun SettingsScreen(
    envStatus: MockEnvironmentStatus,
    updateState: UpdateUiState,
    onOpenSetupWizard: () -> Unit,
    onCheckUpdateClick: () -> Unit,
    onDownloadUpdateClick: (String) -> Unit,
    onOpenReleasesPageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MyMockPalette.SlateBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Pengaturan",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
        )

        // Kartu 1: Status Pengaturan Awal (Tanpa Root)
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MyMockPalette.SlateCard,
            border = BorderStroke(1.dp, MyMockPalette.SlateBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (envStatus.isReady) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.WarningAmber
                        },
                        contentDescription = null,
                        tint = if (envStatus.isReady) {
                            MyMockPalette.ActiveEmerald
                        } else {
                            MyMockPalette.PinAmber
                        }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Status Pengaturan Lokasi Palsu",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (envStatus.isReady) {
                                "Semua izin dan Opsi Pengembang sudah siap digunakan."
                            } else {
                                "Masih ada pengaturan yang perlu dilengkapi agar lokasi palsu dapat berjalan."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                FilledTonalButton(
                    onClick = onOpenSetupWizard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Buka Panduan Pengaturan Awal")
                }
            }
        }

        // Kartu 2: Pembaruan Aplikasi (Check Update)
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MyMockPalette.SlateCard,
            border = BorderStroke(
                width = 1.dp,
                color = if (updateState.availableRelease != null) {
                    MyMockPalette.AccentBlue.copy(alpha = 0.55f)
                } else {
                    MyMockPalette.SlateBorder
                }
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pembaruan Aplikasi",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MyMockPalette.SlateSurfaceHigh
                    ) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                val statusText = when {
                    updateState.isChecking -> "Sedang memeriksa pembaruan terbaru..."
                    updateState.availableRelease != null ->
                        "Tersedia versi baru v${updateState.availableRelease.latestVersion}. Unduh untuk mendapatkan fitur dan perbaikan terbaru."
                    updateState.statusMessage != null -> updateState.statusMessage
                    else -> "Periksa secara berkala untuk memastikan Anda memakai versi MyMock terbaru."
                }

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (updateState.availableRelease != null) {
                        MyMockPalette.ActiveEmerald
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )

                if (updateState.availableRelease != null) {
                    Button(
                        onClick = { onDownloadUpdateClick(updateState.availableRelease.downloadUrl) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MyMockPalette.AccentBlueDark,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Unduh Versi v${updateState.availableRelease.latestVersion}")
                    }
                }

                OutlinedButton(
                    onClick = onCheckUpdateClick,
                    enabled = !updateState.isChecking,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    if (updateState.isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Memeriksa...")
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Periksa Pembaruan")
                    }
                }
            }
        }

        // Kartu 3: Tentang Aplikasi
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MyMockPalette.SlateCard,
            border = BorderStroke(1.dp, MyMockPalette.SlateBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Tentang MyMock",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = "Aplikasi pengaturan titik lokasi GPS tanpa akses root dengan peta vektor modern 2D & 3D (OpenFreeMap), pencarian alamat/koordinat, lokasi tersimpan, dan riwayat lokal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                OutlinedButton(
                    onClick = onOpenReleasesPageClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Lihat Halaman Rilis")
                }
            }
        }
    }
}
