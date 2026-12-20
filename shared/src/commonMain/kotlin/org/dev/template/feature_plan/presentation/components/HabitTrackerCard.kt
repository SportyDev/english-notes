package org.dev.template.feature_plan.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.core.presentation.theme.LocalMonoFontFamily
import org.dev.template.feature_plan.domain.DailyHabitItem

private val MONTH_LABELS = listOf("Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic")

private data class ContributionCell(
    val level: Int,
    val isToday: Boolean,
    val isFuture: Boolean
)

@Composable
fun HabitTrackerCard(
    streakDays: Int,
    totalWeekMinutes: Int,
    todayIso: String,
    habitLogs: Map<String, DailyHabitItem>,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    GlassCard(
        cornerRadius = 22.dp,
        strong = false,
        modifier = modifier.fillMaxWidth()
    ) {
        if (isCompact) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                StreakMetrics(streakDays, totalWeekMinutes, isCompact = true)
                AnnualContributionGrid(todayIso, habitLogs)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(0.32f)) {
                    StreakMetrics(streakDays, totalWeekMinutes, isCompact = false)
                }
                Box(modifier = Modifier.weight(0.68f)) {
                    AnnualContributionGrid(todayIso, habitLogs)
                }
            }
        }
    }
}

@Composable
private fun StreakMetrics(
    streakDays: Int,
    totalWeekMinutes: Int,
    isCompact: Boolean
) {
    val monoFont = LocalMonoFontFamily.current

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Racha actual",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = "$streakDays DÍAS",
            fontFamily = monoFont,
            fontSize = if (isCompact) 34.sp else 44.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = Color.White
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "$totalWeekMinutes min",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = "acumulados esta semana",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = if (streakDays > 0) {
                "Constancia silenciosa, progreso visible."
            } else {
                "Completa una sesión hoy para iniciar tu racha."
            },
            style = MaterialTheme.typography.bodySmall,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AnnualContributionGrid(
    todayIso: String,
    habitLogs: Map<String, DailyHabitItem>
) {
    val scrollState = rememberScrollState()
    val accent = MaterialTheme.colorScheme.secondary
    val today = remember(todayIso) { runCatching { LocalDate.parse(todayIso) }.getOrNull() }

    LaunchedEffect(todayIso) {
        scrollState.scrollTo(scrollState.maxValue)
    }

    if (today == null) return

    val weeksCount = 52
    val currentMonday = today.minus(today.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
    val startMonday = currentMonday.minus((weeksCount - 1) * 7, DateTimeUnit.DAY)

    val columns: List<List<ContributionCell>> = remember(todayIso, habitLogs) {
        (0 until weeksCount).map { w ->
            (0..6).map { d ->
                val date = startMonday.plus(w * 7 + d, DateTimeUnit.DAY)
                val iso = date.toString()
                ContributionCell(
                    level = habitLogs[iso]?.intensityLevel ?: 0,
                    isToday = iso == todayIso,
                    isFuture = date > today
                )
            }
        }
    }

    val cellSize = 11.dp
    val cellGap = 4.dp

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Etiquetas de meses + cuadrícula sincronizadas en el mismo scroll horizontal
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // Columna fija izquierda: Lun / Mié / Vie
            Column(
                modifier = Modifier.height(cellSize * 7 + cellGap * 6),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Lun", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Mié", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Vie", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Meses alineados proporcionalmente al ancho de las 52 semanas
                Row(
                    modifier = Modifier.width((cellSize + cellGap) * weeksCount),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MONTH_LABELS.forEach { month ->
                        Text(
                            text = month,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Matriz 52 x 7
                Row(horizontalArrangement = Arrangement.spacedBy(cellGap)) {
                    columns.forEach { weekCol ->
                        Column(verticalArrangement = Arrangement.spacedBy(cellGap)) {
                            weekCol.forEach { cell ->
                                ContributionSquare(
                                    level = if (cell.isFuture) -1 else cell.level,
                                    isToday = cell.isToday,
                                    accent = accent,
                                    sizeDp = 11
                                )
                            }
                        }
                    }
                }
            }
        }

        // Leyenda: Menos ■ ■ ■ ■ ■ Más
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Menos",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (0..4).forEach { lvl ->
                    ContributionSquare(level = lvl, isToday = false, accent = accent, sizeDp = 11)
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Más",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ContributionSquare(
    level: Int,
    isToday: Boolean,
    accent: Color,
    sizeDp: Int
) {
    val bgColor = when (level) {
        -1 -> Color.White.copy(alpha = 0.03f)
        0 -> Color.White.copy(alpha = 0.09f)
        1 -> accent.copy(alpha = 0.30f)
        2 -> accent.copy(alpha = 0.56f)
        3 -> accent.copy(alpha = 0.86f)
        else -> Color.White
    }

    val borderColor = if (isToday) MaterialTheme.colorScheme.tertiary else Color.Transparent

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(bgColor)
            .then(
                if (isToday) Modifier.border(1.2.dp, borderColor, RoundedCornerShape(3.dp))
                else Modifier
            )
    )
}
