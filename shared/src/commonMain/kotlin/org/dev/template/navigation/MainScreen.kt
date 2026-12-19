package org.dev.template.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import compose.icons.FeatherIcons
import compose.icons.feathericons.Info
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.dev.template.core.auth.SessionManager
import org.dev.template.core.preferences.AppSettings
import org.dev.template.core.preferences.AppThemeMode
import org.dev.template.core.presentation.components.AuroraBackground
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.core.presentation.layout.ResponsiveLayout
import org.dev.template.core.presentation.layout.WindowSize
import org.dev.template.core.sync.SyncManager
import org.dev.template.core.update.UpdateManager
import org.dev.template.core.update.UpdateState
import org.dev.template.feature_auth.presentation.LoginScreen
import org.dev.template.navigation.components.*
import org.koin.compose.koinInject

class MainScreen : Screen {

    @Composable
    override fun Content() {
        val supabase = koinInject<SupabaseClient>()
        val sessionManager = koinInject<SessionManager>()
        val syncManager = koinInject<SyncManager>()
        val appSettings = koinInject<AppSettings>()
        val updateManager = koinInject<UpdateManager>()

        val themeMode by appSettings.themeMode.collectAsState()
        val colorPalette by appSettings.colorPalette.collectAsState()
        val bgStyle by appSettings.backgroundStyle.collectAsState()
        val userRole by sessionManager.userRole.collectAsState()
        val syncStatus by syncManager.syncStatus.collectAsState()
        val pendingCount by syncManager.pendingCount.collectAsState(initial = 0)
        val updateState by updateManager.state.collectAsState()

        val updateManifest = when (val s = updateState) {
            is UpdateState.Available -> s.manifest
            is UpdateState.Downloading -> s.manifest
            else -> null
        }
        val availableVersion = when (val s = updateState) {
            is UpdateState.Available -> "Actualizar v${s.manifest.latestVersion}"
            is UpdateState.Downloading -> "Descargando ${(s.progress * 100).toInt()}%"
            else -> null
        }

        val isDark = themeMode != AppThemeMode.LIGHT
        val isAdmin = userRole == "ADMIN"
        val toggleTheme = {
            appSettings.setThemeMode(if (isDark) AppThemeMode.LIGHT else AppThemeMode.DARK)
        }

        val currentUser = remember(userRole) {
            runCatching { supabase.auth.currentUserOrNull() }.getOrNull()
        }
        val userEmail = currentUser?.email ?: if (isAdmin) "admin@template.local" else "user@template.local"
        val userName = remember(currentUser, isAdmin) {
            val metaName = currentUser?.userMetadata?.get("full_name")?.toString()?.trim('"')
                ?: currentUser?.userMetadata?.get("name")?.toString()?.trim('"')
            if (!metaName.isNullOrBlank()) metaName
            else userEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
        }

        val appNavigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()

        var showLogoutConfirm by remember { mutableStateOf(false) }
        var isLoggingOut by remember { mutableStateOf(false) }
        var logoutError by remember { mutableStateOf<String?>(null) }
        var toastMessage by remember { mutableStateOf<String?>(null) }
        var currentTimeText by remember { mutableStateOf(formatCurrentTime()) }

        LaunchedEffect(toastMessage) {
            if (toastMessage != null) {
                delay(3200)
                toastMessage = null
            }
        }
        LaunchedEffect(Unit) {
            while (true) {
                currentTimeText = formatCurrentTime()
                delay(15_000)
            }
        }
        LaunchedEffect(Unit) { syncManager.startBackgroundSync(this) }
        LaunchedEffect(Unit) { updateManager.checkForUpdates(silent = true) }
        LaunchedEffect(Unit) { syncManager.syncEvents.collect { toastMessage = it } }

        fun logout() {
            if (isLoggingOut) return
            scope.launch {
                isLoggingOut = true
                logoutError = null
                try {
                    syncManager.stopBackgroundSync()
                    sessionManager.signOut()
                    isLoggingOut = false
                    appNavigator.replaceAll(LoginScreen())
                } catch (e: Exception) {
                    logoutError = e.message ?: "No se pudo cerrar la sesión."
                    isLoggingOut = false
                }
            }
        }

        AuroraBackground {
            TabNavigator(HomeTab) { tabNavigator ->
                val handleUpdateClick = {
                    if (tabNavigator.current != SettingsTab) {
                        tabNavigator.current = SettingsTab
                    } else if (updateState is UpdateState.Available && updateManifest != null) {
                        scope.launch { updateManager.startDownloadAndInstall(updateManifest) }
                    }
                }

                ResponsiveLayout { windowSize ->
                    if (windowSize == WindowSize.COMPACT) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        ) {
                            MobileTopBar(
                                title = tabNavigator.current.options.title,
                                syncStatus = syncStatus,
                                pendingCount = pendingCount,
                                isDark = isDark,
                                currentPalette = colorPalette,
                                onSelectPalette = { appSettings.setColorPalette(it) },
                                currentBgStyle = bgStyle,
                                onSelectBgStyle = { appSettings.setBackgroundStyle(it) },
                                availableVersion = availableVersion,
                                onOpenUpdate = handleUpdateClick,
                                onToggleTheme = toggleTheme,
                                isLoggingOut = isLoggingOut,
                                onForceSync = { scope.launch { syncManager.syncAll(isManual = true) } },
                                onLogout = { showLogoutConfirm = true }
                            )

                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                AnimatedTabContent(tabNavigator.current)
                            }

                            GlassCard(
                                cornerRadius = 20.dp,
                                strong = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceAround,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MobileNavItem(HomeTab, tabNavigator.current == HomeTab) {
                                        tabNavigator.current = HomeTab
                                    }
                                    MobileNavItem(SettingsTab, tabNavigator.current == SettingsTab) {
                                        tabNavigator.current = SettingsTab
                                    }
                                }
                            }
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Sidebar(
                                isAdmin = isAdmin,
                                userName = userName,
                                userEmail = userEmail,
                                isLoggingOut = isLoggingOut,
                                onLogout = { showLogoutConfirm = true },
                                onTabSelected = { tabNavigator.current = it }
                            )

                            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                TopHeaderBar(
                                    title = tabNavigator.current.options.title,
                                    subtitle = tabNavigator.current.subtitle(),
                                    currentTime = currentTimeText,
                                    syncStatus = syncStatus,
                                    pendingCount = pendingCount,
                                    isDark = isDark,
                                    currentPalette = colorPalette,
                                    onSelectPalette = { appSettings.setColorPalette(it) },
                                    currentBgStyle = bgStyle,
                                    onSelectBgStyle = { appSettings.setBackgroundStyle(it) },
                                    availableVersion = availableVersion,
                                    onOpenUpdate = handleUpdateClick,
                                    onToggleTheme = toggleTheme,
                                    onForceSync = { scope.launch { syncManager.syncAll(isManual = true) } }
                                )

                                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    AnimatedTabContent(tabNavigator.current)
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = toastMessage != null,
                enter = fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 2 },
                exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { it / 2 },
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
            ) {
                toastMessage?.let { msg ->
                    GlassCard(cornerRadius = 16.dp, strong = true) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = FeatherIcons.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        if (showLogoutConfirm) {
            LogoutConfirmDialog(
                isLoggingOut = isLoggingOut,
                onDismiss = { showLogoutConfirm = false },
                onConfirm = {
                    showLogoutConfirm = false
                    logout()
                }
            )
        }

        logoutError?.let { error ->
            AlertDialog(
                onDismissRequest = { logoutError = null },
                title = { Text("Error al cerrar sesión") },
                text = { Text(error) },
                confirmButton = {
                    TextButton(onClick = { logoutError = null }) { Text("Aceptar") }
                }
            )
        }
    }
}

@Composable
private fun AnimatedTabContent(currentTab: Tab) {
    AnimatedContent(
        targetState = currentTab,
        transitionSpec = {
            (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { 18 })
                .togetherWith(fadeOut(tween(150)))
        },
        label = "tab_transition"
    ) { tab ->
        tab.Content()
    }
}

private fun formatCurrentTime(): String {
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    val hour12 = when {
        now.hour == 0 -> 12
        now.hour > 12 -> now.hour - 12
        else -> now.hour
    }
    val amPm = if (now.hour >= 12) "PM" else "AM"
    val min = now.minute.toString().padStart(2, '0')
    return "$hour12:$min $amPm"
}