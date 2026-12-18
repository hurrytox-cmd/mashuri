package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentPalette
import com.example.model.AppFontChoice
import com.example.model.AppearanceSettings
import com.example.model.CardDensityPreset
import com.example.model.DashboardSection
import com.example.model.TextSizePreset
import com.example.model.ThemeMode
import com.example.model.WalletLayoutStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "kasflow_appearance_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val FONT_CHOICE = stringPreferencesKey("font_choice")
        val TEXT_SIZE = stringPreferencesKey("text_size")
        val CARD_DENSITY = stringPreferencesKey("card_density")
        val WALLET_LAYOUT = stringPreferencesKey("wallet_layout")
        val SECTION_ORDER = stringPreferencesKey("section_order")
        val HIDDEN_SECTIONS = stringPreferencesKey("hidden_sections")
    }

    val settingsFlow: Flow<AppearanceSettings> = context.settingsDataStore.data.map { prefs ->
        val rawOrder = prefs[Keys.SECTION_ORDER]
        val parsedOrder = if (rawOrder.isNullOrBlank()) {
            DashboardSection.defaultOrder
        } else {
            val fromPrefs = rawOrder.split(",").mapNotNull { DashboardSection.fromRaw(it) }
            val missing = DashboardSection.defaultOrder.filterNot { it in fromPrefs }
            fromPrefs + missing
        }

        val rawHidden = prefs[Keys.HIDDEN_SECTIONS]
        val parsedHidden = if (rawHidden.isNullOrBlank()) {
            emptySet()
        } else {
            rawHidden.split(",").mapNotNull { DashboardSection.fromRaw(it) }.toSet()
        }

        AppearanceSettings(
            themeMode = ThemeMode.fromRaw(prefs[Keys.THEME_MODE]),
            accentPalette = AccentPalette.fromRaw(prefs[Keys.ACCENT_PALETTE]),
            fontChoice = AppFontChoice.fromRaw(prefs[Keys.FONT_CHOICE]),
            textSizePreset = TextSizePreset.fromRaw(prefs[Keys.TEXT_SIZE]),
            cardDensity = CardDensityPreset.fromRaw(prefs[Keys.CARD_DENSITY]),
            walletLayoutStyle = WalletLayoutStyle.fromRaw(prefs[Keys.WALLET_LAYOUT]),
            sectionOrder = parsedOrder,
            hiddenSections = parsedHidden
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentPalette(palette: AccentPalette) {
        context.settingsDataStore.edit { it[Keys.ACCENT_PALETTE] = palette.name }
    }

    suspend fun setFontChoice(font: AppFontChoice) {
        context.settingsDataStore.edit { it[Keys.FONT_CHOICE] = font.name }
    }

    suspend fun setTextSizePreset(preset: TextSizePreset) {
        context.settingsDataStore.edit { it[Keys.TEXT_SIZE] = preset.name }
    }

    suspend fun setCardDensity(density: CardDensityPreset) {
        context.settingsDataStore.edit { it[Keys.CARD_DENSITY] = density.name }
    }

    suspend fun setWalletLayoutStyle(style: WalletLayoutStyle) {
        context.settingsDataStore.edit { it[Keys.WALLET_LAYOUT] = style.name }
    }

    suspend fun updateSectionOrder(order: List<DashboardSection>) {
        context.settingsDataStore.edit {
            it[Keys.SECTION_ORDER] = order.joinToString(",") { sec -> sec.name }
        }
    }

    suspend fun toggleSectionVisibility(section: DashboardSection, currentHidden: Set<DashboardSection>) {
        val next = if (section in currentHidden) currentHidden - section else currentHidden + section
        context.settingsDataStore.edit {
            it[Keys.HIDDEN_SECTIONS] = next.joinToString(",") { sec -> sec.name }
        }
    }

    suspend fun resetDefaults() {
        context.settingsDataStore.edit { it.clear() }
    }
}
