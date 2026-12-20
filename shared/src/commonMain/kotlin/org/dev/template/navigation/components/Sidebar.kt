package org.dev.template.navigation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import compose.icons.FeatherIcons
import compose.icons.feathericons.Layers
import org.dev.template.core.preferences.AppBackgroundStyle
import org.dev.template.core.preferences.AppColorPalette
import org.dev.template.navigation.ErrorsTab
import org.dev.template.navigation.PlanTab
import org.dev.template.navigation.SettingsTab
import org.dev.template.navigation.TopicsTab
import org.dev.template.navigation.VocabularyTab

@Composable
fun Sidebar(
    appName: String = "EnglishApp",
    currentPalette: AppColorPalette,
    currentBgStyle: AppBackgroundStyle,
    onTabSelected: (Tab) -> Unit
) {
    val tabNavigator = LocalTabNavigator.current
    val translucentSurface = when (currentBgStyle) {
        AppBackgroundStyle.MATTE -> MaterialTheme.colorScheme.surface
        AppBackgroundStyle.SOLID_GLASS -> MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.24f)
    }

    Box(
        modifier = Modifier
            .width(248.dp)
            .fillMaxHeight()
            .background(translucentSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            // 1. Logo + Nombre bicolor
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = FeatherIcons.Layers,
                    contentDescription = appName,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )

                Text(
                    text = buildAnnotatedString {
                        val mid = (appName.length / 2).coerceAtLeast(1)
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface)) {
                            append(appName.substring(0, mid))
                        }
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                            append(appName.substring(mid))
                        }
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Sección ESTUDIO
            SidebarSectionLabel("ESTUDIO")
            Spacer(modifier = Modifier.height(6.dp))
            SidebarItem(PlanTab, tabNavigator, currentPalette, onTabSelected)
            SidebarItem(TopicsTab, tabNavigator, currentPalette, onTabSelected)
            SidebarItem(VocabularyTab, tabNavigator, currentPalette, onTabSelected)
            SidebarItem(ErrorsTab, tabNavigator, currentPalette, onTabSelected)

            Spacer(modifier = Modifier.weight(1f))

            // 3. Sección SISTEMA
            SidebarSectionLabel("SISTEMA")
            Spacer(modifier = Modifier.height(6.dp))
            SidebarItem(SettingsTab, tabNavigator, currentPalette, onTabSelected)
        }
    }
}

@Composable
private fun SidebarSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.60f),
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
    )
}

@Composable
private fun SidebarItem(
    tab: Tab,
    tabNavigator: TabNavigator,
    currentPalette: AppColorPalette,
    onTabSelected: (Tab) -> Unit
) {
    val isSelected = tabNavigator.current == tab
    val isAtmospheric = currentPalette == AppColorPalette.ATMOSPHERIC

    val activeBg = if (isAtmospheric) Color.White else MaterialTheme.colorScheme.primary
    val activeContent = if (isAtmospheric) Color(0xFF142E38) else MaterialTheme.colorScheme.onPrimary

    val bgColor by animateColorAsState(
        targetValue = if (isSelected) activeBg else Color.Transparent,
        label = "sidebar_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) activeContent else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "sidebar_content"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .clickable { onTabSelected(tab) }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        tab.options.icon?.let { icon ->
            Icon(
                painter = icon,
                contentDescription = tab.options.title,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = tab.options.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor
        )
    }
}
