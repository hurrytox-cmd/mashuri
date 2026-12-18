package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SettingsRepository
import com.example.model.AccentPalette
import com.example.model.AppFontChoice
import com.example.model.AppearanceSettings
import com.example.model.CardDensityPreset
import com.example.model.DashboardSection
import com.example.model.TextSizePreset
import com.example.model.ThemeMode
import com.example.model.WalletLayoutStyle
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: SettingsRepository
) : ViewModel() {

    val settings: StateFlow<AppearanceSettings> = repository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AppearanceSettings()
        )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setAccentPalette(palette: AccentPalette) {
        viewModelScope.launch { repository.setAccentPalette(palette) }
    }

    fun setFontChoice(font: AppFontChoice) {
        viewModelScope.launch { repository.setFontChoice(font) }
    }

    fun setTextSizePreset(preset: TextSizePreset) {
        viewModelScope.launch { repository.setTextSizePreset(preset) }
    }

    fun setCardDensity(density: CardDensityPreset) {
        viewModelScope.launch { repository.setCardDensity(density) }
    }

    fun setWalletLayoutStyle(style: WalletLayoutStyle) {
        viewModelScope.launch { repository.setWalletLayoutStyle(style) }
    }

    fun moveSectionUp(section: DashboardSection) {
        val current = settings.value.sectionOrder.toMutableList()
        val idx = current.indexOf(section)
        if (idx > 0) {
            current[idx] = current[idx - 1]
            current[idx - 1] = section
            viewModelScope.launch { repository.updateSectionOrder(current) }
        }
    }

    fun moveSectionDown(section: DashboardSection) {
        val current = settings.value.sectionOrder.toMutableList()
        val idx = current.indexOf(section)
        if (idx in 0 until current.lastIndex) {
            current[idx] = current[idx + 1]
            current[idx + 1] = section
            viewModelScope.launch { repository.updateSectionOrder(current) }
        }
    }

    fun toggleSectionVisibility(section: DashboardSection) {
        viewModelScope.launch {
            repository.toggleSectionVisibility(section, settings.value.hiddenSections)
        }
    }

    fun resetDefaults() {
        viewModelScope.launch { repository.resetDefaults() }
    }
}
