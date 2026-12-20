package org.dev.template.feature_plan.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.dev.template.core.presentation.theme.LocalAppGlassColors

private val DAY_LABELS = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")

@Composable
fun DaySlidingTabStrip(
    selectedDay: Int, // 1..7
    todayDayOfWeek: Int, // 1..7
    isCompact: Boolean,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalAppGlassColors.current
    val selectedIndex = (selectedDay - 1).coerceIn(0, 6)
    val outerPadding = 5.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(glass.glassSurface)
            .border(1.dp, glass.glassBorderTop, RoundedCornerShape(50))
            .padding(outerPadding)
    ) {
        val tabWidth = maxWidth / 7
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedIndex,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "day_slider_offset"
        )

        // Píldora deslizante blanca (o primary en otras paletas)
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .height(if (isCompact) 38.dp else 44.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White)
        )

        // 7 pestañas
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DAY_LABELS.forEachIndexed { idx, label ->
                val dayNum = idx + 1
                val isSelected = dayNum == selectedDay
                val isToday = dayNum == todayDayOfWeek

                val textColor by animateColorAsState(
                    targetValue = if (isSelected) Color(0xFF0E2A35) else MaterialTheme.colorScheme.onSurface,
                    label = "day_tab_text"
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(if (isCompact) 38.dp else 44.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelectDay(dayNum) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isCompact) label.take(2) else label,
                        style = if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                        color = textColor
                    )
                    if (isToday) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.tertiary
                                    else MaterialTheme.colorScheme.tertiary
                                )
                        )
                    }
                }
            }
        }
    }
}
