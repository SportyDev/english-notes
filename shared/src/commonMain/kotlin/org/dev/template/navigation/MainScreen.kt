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
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import compose.icons.FeatherIcons
import compose.icons.feathericons.Info
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.dev.template.core.preferences.AppSettings
import org.dev.template.core.presentation.components.AppBackground
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.core.presentation.layout.ResponsiveLayout
import org.dev.template.core.presentation.layout.WindowSize
import org.dev.template.core.update.UpdateManager
import org.dev.template.core.update.UpdateState
import org.dev.template.feature_session.domain.StudySessionState
import org.dev.template.feature_session.presentation.SessionWorkspaceScreen
import org.dev.template.feature_session.presentation.StudySessionController
import org.dev.template.feature_session.presentation.components.FloatingSessionPill
import org.dev.template.navigation.components.*
import org.koin.compose.koinInject

class MainScreen : Screen {

    @Composable
    override fun Content() {
        val appSettings = koinInject<AppSettings>()
        val updateManager = koinInject<UpdateManager>()
        val sessionController = koinInject<StudySessionController>()

        val colorPalette by appSettings.colorPalette.collectAsState()
        val bgStyle by appSettings.backgroundStyle.collectAsState()
        val updateState by updateManager.state.collectAsState()
        val sessionState by sessionController.state.collectAsState()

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

        val scope = rememberCoroutineScope()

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
        LaunchedEffect(Unit) { updateManager.checkForUpdates(silent = true) }

        AppBackground {
            TabNavigator(PlanTab) { tabNavigator ->
                val isWorkspaceOpen = sessionState.isActive && sessionState.isWorkspaceVisible

                val selectTab: (Tab) -> Unit = { tab ->
                    if (sessionState.isWorkspaceVisible) {
                        sessionController.minimizeWorkspace()
                    }
                    tabNavigator.current = tab
                }

                val handleUpdateClick = {
                    if (sessionState.isWorkspaceVisible) {
                        sessionController.minimizeWorkspace()
                    }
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
                                title = if (isWorkspaceOpen) "Sesión de Estudio" else tabNavigator.current.options.title,
                                currentPalette = colorPalette,
                                onSelectPalette = { appSettings.setColorPalette(it) },
                                currentBgStyle = bgStyle,
                                onSelectBgStyle = { appSettings.setBackgroundStyle(it) },
                                availableVersion = availableVersion,
                                onOpenUpdate = handleUpdateClick
                            )

                            MainContentArea(
                                currentTab = tabNavigator.current,
                                sessionState = sessionState,
                                sessionController = sessionController,
                                isCompact = true,
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            )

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
                                    listOf(PlanTab, TopicsTab, VocabularyTab, ErrorsTab, SettingsTab).forEach { tab ->
                                        MobileNavItem(tab, !isWorkspaceOpen && tabNavigator.current == tab) {
                                            selectTab(tab)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Sidebar(
                                currentPalette = colorPalette,
                                currentBgStyle = bgStyle,
                                onTabSelected = selectTab
                            )

                            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                TopHeaderBar(
                                    title = if (isWorkspaceOpen) "Sesión de Estudio" else tabNavigator.current.options.title,
                                    subtitle = if (isWorkspaceOpen) "${sessionState.dayName} · Enfoque sin distracciones" else tabNavigator.current.subtitle(),
                                    currentTime = currentTimeText,
                                    currentPalette = colorPalette,
                                    onSelectPalette = { appSettings.setColorPalette(it) },
                                    currentBgStyle = bgStyle,
                                    onSelectBgStyle = { appSettings.setBackgroundStyle(it) },
                                    availableVersion = availableVersion,
                                    onOpenUpdate = handleUpdateClick
                                )

                                MainContentArea(
                                    currentTab = tabNavigator.current,
                                    sessionState = sessionState,
                                    sessionController = sessionController,
                                    isCompact = false,
                                    modifier = Modifier.weight(1f).fillMaxWidth()
                                )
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
    }
}

@Composable
private fun MainContentArea(
    currentTab: Tab,
    sessionState: StudySessionState,
    sessionController: StudySessionController,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        if (sessionState.isActive && sessionState.isWorkspaceVisible) {
            SessionWorkspaceScreen(controller = sessionController)
        } else {
            AnimatedTabContent(currentTab)
        }

        // Píldora flotante SOLO cuando hay sesión activa y estás en otra pestaña
        AnimatedVisibility(
            visible = sessionState.isActive && !sessionState.isWorkspaceVisible,
            enter = fadeIn(tween(200)) + slideInVertically(tween(220)) { it / 2 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 2 },
            modifier = Modifier
                .align(if (isCompact) Alignment.BottomCenter else Alignment.BottomEnd)
                .padding(if (isCompact) 12.dp else 20.dp)
        ) {
            FloatingSessionPill(
                state = sessionState,
                onResumeWorkspace = { sessionController.openWorkspace() },
                onTogglePause = { sessionController.togglePauseResume() }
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
