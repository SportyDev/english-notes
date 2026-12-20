package org.dev.template.feature_plan.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.ChevronLeft
import compose.icons.feathericons.ChevronRight
import compose.icons.feathericons.Upload
import org.dev.template.core.presentation.theme.LocalAppGlassColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanTopControls(
    activeWeek: Int,
    isCompact: Boolean,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onOpenImportModal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalAppGlassColors.current // (o LocalGlassColors según tu Theme.kt)
    val accentBorder = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.60f)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Izquierda: Selector de semana
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(glass.glassSurface)
                .border(1.dp, glass.glassBorderTop, RoundedCornerShape(50))
                .padding(horizontal = if (isCompact) 6.dp else 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 8.dp)
        ) {
            Icon(
                imageVector = FeatherIcons.ChevronLeft,
                contentDescription = "Semana anterior",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .size(if (isCompact) 24.dp else 28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable(onClick = onPreviousWeek)
                    .padding(4.dp)
            )
            Text(
                text = if (isCompact) "Sem $activeWeek/4" else "Semana $activeWeek de 4",
                style = if (isCompact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = if (isCompact) 2.dp else 6.dp)
            )
            Icon(
                imageVector = FeatherIcons.ChevronRight,
                contentDescription = "Semana siguiente",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .size(if (isCompact) 24.dp else 28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable(onClick = onNextWeek)
                    .padding(4.dp)
            )
        }

        // Derecha: Botón pill "+ Importar Plan IA"
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(glass.glassSurfaceStrong)
                .border(1.dp, accentBorder, RoundedCornerShape(50))
                .clickable(onClick = onOpenImportModal)
                .padding(
                    horizontal = if (isCompact) 12.dp else 18.dp,
                    vertical = if (isCompact) 8.dp else 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = FeatherIcons.Upload,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(if (isCompact) 14.dp else 15.dp)
            )
            Text(
                text = if (isCompact) "Importar IA" else "+ Importar Plan IA",
                style = if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

