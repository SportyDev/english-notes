package org.dev.template.feature_settings.presentation

import cafe.adriel.voyager.core.model.ScreenModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.dev.template.shared.database.AppLocalDatabase

class SettingsScreenModel(
    private val db: AppLocalDatabase
) : ScreenModel {
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage = _statusMessage.asStateFlow()

    fun showMessage(message: String) {
        _statusMessage.value = message
    }

    fun clearMessage() {
        _statusMessage.value = null
    }
}
