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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Panduan Pengaturan Awal",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Ikuti 3 langkah mudah berikut agar aplikasi dapat mengatur titik lokasi Anda tanpa perlu akses root.",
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
                icon = Icons.Rounded.DeveloperMode,
                title = "3. Pilih MyMock di Opsi Pengembang",
                subtitle = "Buka Opsi Pengembang → ketuk 'Pilih aplikasi lokasi palsu' → pilih MyMock. Jika menu Opsi Pengembang belum muncul, buka Pengaturan → Tentang Ponsel, lalu ketuk 'Nomor Bentukan' sebanyak 7 kali.",
                isDone = status.isMockLocationAppSelected,
                actionLabel = "Buka Pengaturan",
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
    onAction: () -> Unit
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
                    FilledTonalButton(
                        onClick = onAction,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(actionLabel)
                    }
                }
            }
        }
    }
}
