package com.vutheanh.baseandroid.presentation.settings

import com.vutheanh.baseandroid.core.locale.AppLanguage
import com.vutheanh.baseandroid.core.locale.LanguageSettings
import com.vutheanh.baseandroid.presentation.common.BaseViewModel

data class SettingsUiState(val language: AppLanguage)

class SettingsViewModel(
    private val languageSettings: LanguageSettings
) : BaseViewModel<SettingsUiState, Nothing>(SettingsUiState(languageSettings.current)) {
    fun selectLanguage(language: AppLanguage) {
        setState { copy(language = language) }
        languageSettings.set(language)
    }
}
