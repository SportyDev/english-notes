package org.dev.template.feature_auth.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import io.github.jan.supabase.SupabaseClient
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import org.dev.template.core.auth.SessionManager
import org.dev.template.core.preferences.AppBackgroundStyle
import org.dev.template.core.preferences.AppSettings
import org.dev.template.core.preferences.AppThemeMode
import org.dev.template.core.presentation.components.AuroraBackground
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.core.presentation.layout.ResponsiveLayout
import org.dev.template.core.presentation.layout.WindowSize
import org.dev.template.feature_auth.presentation.components.BrandLogo
import org.dev.template.feature_auth.presentation.components.DatabaseStatusCard
import org.dev.template.feature_auth.presentation.components.FloatingThemeSelector
import org.dev.template.feature_auth.presentation.components.LoginFormContent
import org.dev.template.navigation.MainScreen
import org.koin.compose.koinInject

class LoginScreen : Screen {
    @Composable
    override fun Content() {
        val supabase = koinInject<SupabaseClient>()
        val sessionManager = koinInject<SessionManager>()
        val appSettings = koinInject<AppSettings>()

        val screenModel = remember { LoginScreenModel(supabase, sessionManager) }
        val uiState by screenModel.uiState.collectAsState()
        val themeMode by appSettings.themeMode.collectAsState()
        val colorPalette by appSettings.colorPalette.collectAsState()
        val bgStyle by appSettings.backgroundStyle.collectAsState()

        val navigator = LocalNavigator.currentOrThrow
        val focusManager = LocalFocusManager.current

        var isDbOnline by remember { mutableStateOf<Boolean?>(null) }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var passwordVisible by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            val baseUrl = if (supabase.supabaseUrl.startsWith("http")) {
                supabase.supabaseUrl
            } else {
                "https://${supabase.supabaseUrl}"
            }
            val pingClient = HttpClient()
            try {
                while (true) {
                    isDbOnline = try {
                        withTimeout(4000) { pingClient.get("$baseUrl/auth/v1/health") }
                        true
                    } catch (_: Exception) {
                        false
                    }
                    delay(8000)
                }
            } finally {
                pingClient.close()
            }
        }

        LaunchedEffect(uiState) {
            if (uiState is LoginState.Success) {
                navigator.replace(MainScreen())
            }
        }

        val isDark = themeMode != AppThemeMode.LIGHT
        val submitLogin = {
            focusManager.clearFocus()
            if (uiState !is LoginState.Loading) {
                screenModel.login(email.trim(), password)
            }
        }

        AuroraBackground {
            ResponsiveLayout { windowSize ->
                if (windowSize == WindowSize.COMPACT) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 72.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BrandLogo(size = 64.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "AppTemplate",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Inicia sesión para continuar",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(32.dp))

                        GlassCard(
                            cornerRadius = 26.dp,
                            strong = true,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LoginFormContent(
                                email = email,
                                onEmailChange = { email = it },
                                password = password,
                                onPasswordChange = { password = it },
                                passwordVisible = passwordVisible,
                                onTogglePassword = { passwordVisible = !passwordVisible },
                                uiState = uiState,
                                onNextFocus = { focusManager.moveFocus(FocusDirection.Down) },
                                onSubmit = submitLogin,
                                showHeader = false
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 56.dp, vertical = 40.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 48.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BrandLogo(size = 88.dp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "AppTemplate",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Plataforma multiplataforma con sincronización en tiempo real.",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.widthIn(max = 420.dp)
                            )
                            Spacer(modifier = Modifier.height(28.dp))
                            DatabaseStatusCard(isOnline = isDbOnline)
                        }

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            GlassCard(
                                cornerRadius = 28.dp,
                                strong = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 430.dp)
                            ) {
                                LoginFormContent(
                                    email = email,
                                    onEmailChange = { email = it },
                                    password = password,
                                    onPasswordChange = { password = it },
                                    passwordVisible = passwordVisible,
                                    onTogglePassword = { passwordVisible = !passwordVisible },
                                    uiState = uiState,
                                    onNextFocus = { focusManager.moveFocus(FocusDirection.Down) },
                                    onSubmit = submitLogin,
                                    showHeader = true
                                )
                            }
                        }
                    }
                }
            }

            FloatingThemeSelector(
                isDark = isDark,
                colorPalette = colorPalette,
                bgStyle = bgStyle,
                onCycleBgStyle = {
                    val styles = AppBackgroundStyle.entries
                    val next = styles[(styles.indexOf(bgStyle) + 1) % styles.size]
                    appSettings.setBackgroundStyle(next)
                },
                onSelectPalette = { appSettings.setColorPalette(it) },
                onToggleTheme = {
                    appSettings.setThemeMode(if (isDark) AppThemeMode.LIGHT else AppThemeMode.DARK)
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
            )
        }
    }
}