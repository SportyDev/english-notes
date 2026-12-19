package org.dev.template.feature_settings.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.AlertTriangle
import compose.icons.feathericons.Database
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.core.presentation.components.GlassDialog

@Composable
fun MaintenanceSettingsCard(
    pendingCount: Int,
    isSyncing: Boolean,
    onConfirmFullResync: () -> Unit
) {
    var showFullResyncDialog by remember { mutableStateOf(false) }

    GlassCard(
        cornerRadius = 14.dp,
        strong = true,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Mantenimiento del Dispositivo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Re-sincronizar base de datos desde cero",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Úsalo si notas datos desfasados en este equipo. Vuelve a descargar toda la información desde la nube reemplazando la copia local.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = { showFullResyncDialog = true },
                    enabled = !isSyncing,
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF59E0B))
                ) {
                    Icon(FeatherIcons.Database, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Re-sincronizar")
                }
            }
        }
    }

    if (showFullResyncDialog) {
        GlassDialog(onDismissRequest = { showFullResyncDialog = false }, maxWidth = 430.dp) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = FeatherIcons.AlertTriangle,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "¿Re-sincronizar desde cero?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = buildString {
                        append("Se volverán a descargar todos los registros desde la nube para sobrescribir la copia local de este equipo.")
                        if (pendingCount > 0) {
                            append("\n\nAtención: Tienes $pendingCount cambio(s) pendiente(s) por subir.")
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showFullResyncDialog = false },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Text("Cancelar", color = MaterialTheme.colorScheme.onSurface)
                    }
                    Button(
                        onClick = {
                            showFullResyncDialog = false
                            onConfirmFullResync()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Text("Sí, re-sincronizar", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}