package org.dev.template.navigation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import compose.icons.feathericons.LogOut
import org.dev.template.navigation.HomeTab
import org.dev.template.navigation.SettingsTab

@Composable
fun Sidebar(
    appName: String = "AppTemplate",
    isAdmin: Boolean,
    userName: String,
    userEmail: String,
    isLoggingOut: Boolean,
    onLogout: () -> Unit,
    onTabSelected: (Tab) -> Unit
) {
    val tabNavigator = LocalTabNavigator.current
    val translucentSurface = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
    val dividerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)
    val initials = remember(userName) {
        userName.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { if (isAdmin) "AD" else "US" }
    }

    Box(
        modifier = Modifier
            .width(236.dp)
            .fillMaxHeight()
            .background(translucentSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 16.dp)
        ) {
            // 1. Logo genérico + Nombre bicolor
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
                    modifier = Modifier.size(32.dp)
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

            // 2. Sección PRINCIPAL
            SidebarSectionLabel("PRINCIPAL")
            Spacer(modifier = Modifier.height(6.dp))
            SidebarItem(HomeTab, tabNavigator, onTabSelected)

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Sección SISTEMA
            SidebarSectionLabel("SISTEMA")
            Spacer(modifier = Modifier.height(6.dp))
            SidebarItem(SettingsTab, tabNavigator, onTabSelected)

            Spacer(modifier = Modifier.weight(1f))

            HorizontalDivider(
                color = dividerColor,
                modifier = Modifier.padding(vertical = 14.dp)
            )

            // 4. Footer con Rol + Botón Cerrar Sesión
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val primary = MaterialTheme.colorScheme.primary

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(primary.copy(alpha = 0.14f))
                        .border(1.dp, primary.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = primary
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = userEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(primary.copy(alpha = 0.12f))
                            .border(0.8.dp, primary.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (isAdmin) "ADMINISTRADOR" else "USUARIO",
                            style = MaterialTheme.typography.labelSmall,
                            color = primary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                        .border(1.dp, dividerColor, RoundedCornerShape(10.dp))
                        .clickable(enabled = !isLoggingOut, onClick = onLogout),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoggingOut) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Icon(
                            imageVector = FeatherIcons.LogOut,
                            contentDescription = "Cerrar sesión",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}

@Composable
private fun SidebarItem(
    tab: Tab,
    tabNavigator: TabNavigator,
    onTabSelected: (Tab) -> Unit
) {
    val isSelected = tabNavigator.current == tab
    val primary = MaterialTheme.colorScheme.primary

    val bgColor by animateColorAsState(
        targetValue = if (isSelected) primary.copy(alpha = 0.14f) else Color.Transparent,
        label = "sidebar_bg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "sidebar_icon"
    )
    val borderColor = if (isSelected) primary.copy(alpha = 0.35f) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onTabSelected(tab) }
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        tab.options.icon?.let { icon ->
            Icon(
                painter = icon,
                contentDescription = tab.options.title,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = tab.options.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}