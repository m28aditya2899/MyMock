package com.mymock.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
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
    onOpenDeveloperOptions: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Panduan Aktifkan Mock (Tanpa Root)",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Lengkapi langkah di bawah agar MyMock dapat mengubah lokasi GPS tanpa akses root.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(4.dp))

            SetupStepItem(
                icon = Icons.Rounded.LocationOn,
                title = "1. Izin Lokasi Perangkat",
                subtitle = "Diperlukan untuk menampilkan posisi & mengaktifkan layanan mock.",
                isDone = status.hasLocationPermission,
                actionLabel = "Izinkan",
                onAction = onRequestLocationPermission
            )

            SetupStepItem(
                icon = Icons.Rounded.Notifications,
                title = "2. Izin Notifikasi",
                subtitle = "Menampilkan status aktif dan tombol Stop cepat saat mock berjalan.",
                isDone = status.hasNotificationPermission,
                actionLabel = "Izinkan",
                onAction = onRequestNotificationPermission
            )

            SetupStepItem(
                icon = Icons.Rounded.DeveloperMode,
                title = "3. Pilih MyMock di Opsi Pengembang",
                subtitle = "Buka Opsi Pengembang → Pilih aplikasi lokasi palsu → pilih MyMock. (Belum ada Opsi Pengembang? Ketuk 'Nomor Bentukan / Build Number' 7x di Tentang Ponsel).",
                isDone = status.isMockLocationAppSelected,
                actionLabel = "Buka Pengaturan",
                onAction = onOpenDeveloperOptions
            )

            Spacer(Modifier.height(6.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                enabled = status.isReady
            ) {
                Text(if (status.isReady) "Siap Digunakan" else "Selesaikan Langkah di Atas")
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
    onAction: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 2.dp,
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
                tint = if (isDone) MyMockPalette.MockActiveGreen else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(22.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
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
                if (!isDone) {
                    Spacer(Modifier.height(4.dp))
                    FilledTonalButton(onClick = onAction) {
                        Text(actionLabel)
                    }
                }
            }
        }
    }
}
