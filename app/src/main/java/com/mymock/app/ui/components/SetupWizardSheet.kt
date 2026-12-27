package com.mymock.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.mymock.app.domain.model.MockEnvironmentStatus
import com.mymock.app.ui.theme.MyMockPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupWizardSheet(
    status: MockEnvironmentStatus,
    onRequestLocationPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenAboutPhone: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MyMockPalette.SlateSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Panduan Pengaturan Awal",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Ikuti 4 langkah mudah berikut agar aplikasi dapat mengatur titik lokasi Anda tanpa perlu akses root.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(2.dp))

            SetupStepItem(
                icon = Icons.Rounded.LocationOn,
                title = "1. Izin Akses Lokasi",
                subtitle = "Dibutuhkan untuk menampilkan peta dan mengatur titik lokasi.",
                isDone = status.hasLocationPermission,
                actionLabel = "Berikan Izin",
                onAction = onRequestLocationPermission
            )

            SetupStepItem(
                icon = Icons.Rounded.Notifications,
                title = "2. Izin Pemberitahuan",
                subtitle = "Menampilkan penanda saat lokasi palsu aktif agar mudah dimatikan kapan saja.",
                isDone = status.hasNotificationPermission,
                actionLabel = "Berikan Izin",
                onAction = onRequestNotificationPermission
            )

            SetupStepItem(
                icon = Icons.Rounded.Build,
                title = "3. Aktifkan Opsi Pengembang",
                subtitle = if (status.isDeveloperOptionsEnabled) {
                    "Opsi Pengembang pada ponsel Anda sudah aktif."
                } else {
                    "Menu Opsi Pengembang belum terbuka. Ikuti cara berikut untuk membukanya:"
                },
                helperBoxText = if (status.isDeveloperOptionsEnabled) {
                    null
                } else {
                    "• Ketuk 'Buka Tentang Ponsel' di bawah.\n" +
                        "• Masuk ke 'Informasi Perangkat Lunak' (jika ada), lalu cari 'Nomor Bentukan' / 'Versi Perangkat Lunak' / 'Build Number'.\n" +
                        "• Ketuk tulisan tersebut 7 kali berturut-turut sampai muncul pesan \"Anda sekarang adalah pengembang!\" (masukkan PIN layar jika diminta).\n" +
                        "• Kembali ke MyMock — langkah ini akan otomatis tercentang."
                },
                isDone = status.isDeveloperOptionsEnabled,
                actionLabel = "Buka Tentang Ponsel",
                onAction = onOpenAboutPhone
            )

            SetupStepItem(
                icon = Icons.Rounded.DeveloperMode,
                title = "4. Pilih MyMock di Opsi Pengembang",
                subtitle = if (status.isDeveloperOptionsEnabled) {
                    "Ketuk 'Buka Opsi Pengembang', gulir ke bawah hingga menemukan 'Pilih aplikasi lokasi palsu', lalu pilih MyMock."
                } else {
                    "Selesaikan Langkah 3 terlebih dahulu agar menu Opsi Pengembang muncul di Pengaturan ponsel Anda."
                },
                isDone = status.isMockLocationAppSelected,
                actionLabel = "Buka Opsi Pengembang",
                actionEnabled = status.isDeveloperOptionsEnabled,
                onAction = onOpenDeveloperOptions
            )

            Spacer(Modifier.height(6.dp))

            Button(
                onClick = onDismiss,
                enabled = status.isReady,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MyMockPalette.AccentBlueDark,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (status.isReady) "Siap Digunakan" else "Lengkapi Langkah di Atas")
            }
        }
    }
}

@Composable
private fun SetupStepItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDone: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
    helperBoxText: String? = null,
    actionEnabled: Boolean = true
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MyMockPalette.SlateCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDone) MyMockPalette.ActiveEmerald.copy(alpha = 0.4f) else MyMockPalette.SlateBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isDone) MyMockPalette.ActiveEmerald else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(22.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!helperBoxText.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MyMockPalette.SlateSurface,
                        border = BorderStroke(1.dp, MyMockPalette.SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = helperBoxText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                if (!isDone) {
                    FilledTonalButton(
                        onClick = onAction,
                        enabled = actionEnabled,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(actionLabel)
                    }
                }
            }
        }
    }
}
