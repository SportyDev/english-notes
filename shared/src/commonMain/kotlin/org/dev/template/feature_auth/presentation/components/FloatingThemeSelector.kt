package org.dev.template.feature_auth.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Moon
import compose.icons.feathericons.Sun
import org.dev.template.core.preferences.AppBackgroundStyle
import org.dev.template.core.preferences.AppColorPalette
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.core.presentation.theme.palettePreviewColor

@Composable
fun FloatingThemeSelector(
    isDark: Boolean,
    colorPalette: AppColorPalette,
    bgStyle: AppBackgroundStyle,
    onCycleBgStyle: () -> Unit,
    onSelectPalette: (AppColorPalette) -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        cornerRadius = 50.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(
                onClick = onCycleBgStyle,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Text(
                    text = bgStyle.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            AppColorPalette.entries.forEach { palette ->
                val dotColor = palettePreviewColor(palette)
                val isSelected = palette == colorPalette
                Box(
                    modifier = Modifier
                        .size(if (isSelected) 18.dp else 14.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                        .then(
                            if (isSelected) {
                                Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                            } else Modifier
                        )
                        .clickable { onSelectPalette(palette) }
                )
            }

            Spacer(modifier = Modifier.width(2.dp))

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (isDark) FeatherIcons.Sun else FeatherIcons.Moon,
                    contentDescription = "Cambiar tema",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}