package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AccentPalette
import com.example.model.AppFontChoice
import com.example.model.AppearanceSettings
import com.example.model.CardDensityPreset
import com.example.model.DashboardSection
import com.example.model.TextSizePreset
import com.example.model.ThemeMode
import com.example.model.WalletLayoutStyle
import com.example.ui.theme.LocalKasFlowColors
import com.example.ui.theme.LocalKasFlowDimens
import com.example.ui.theme.fontFamilyFor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    userEmail: String,
    userName: String,
    settings: AppearanceSettings,
    isBusy: Boolean,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAccentPalette: (AccentPalette) -> Unit,
    onSetFontChoice: (AppFontChoice) -> Unit,
    onSetTextSize: (TextSizePreset) -> Unit,
    onSetCardDensity: (CardDensityPreset) -> Unit,
    onSetWalletLayoutStyle: (WalletLayoutStyle) -> Unit,
    onMoveSectionUp: (DashboardSection) -> Unit,
    onMoveSectionDown: (DashboardSection) -> Unit,
    onToggleSectionVisibility: (DashboardSection) -> Unit,
    onResetAppearance: () -> Unit,
    onImportNov2026: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val kasColors = LocalKasFlowColors.current
    val dimens = LocalKasFlowDimens.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(dimens.sectionSpacing)
    ) {
        item(key = "settings_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pengaturan Tampilan & Akun",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Atur tema, tata letak, warna, ukuran, dan font",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = onResetAppearance,
                    modifier = Modifier.testTag("settings_reset_button")
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reset")
                }
            }
        }

        // 1. Mode Tema
        item(key = "theme_mode") {
            SettingsCard(
                icon = Icons.Rounded.DarkMode,
                title = "Mode Tema"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            label = { Text(mode.label) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_mode_${mode.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // 2. Perubahan Warna Aksen
        item(key = "accent_color") {
            SettingsCard(
                icon = Icons.Rounded.ColorLens,
                title = "Warna Aksen Neon"
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AccentPalette.entries.forEach { palette ->
                        val primary = Color(palette.primaryHex)
                        val selected = settings.accentPalette == palette
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) primary else kasColors.cardBorder
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSetAccentPalette(palette) }
                                .testTag("accent_${palette.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(primary)
                                        .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.Black,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = palette.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Ukuran Teks & Kartu
        item(key = "size_scale") {
            SettingsCard(
                icon = Icons.Rounded.FormatSize,
                title = "Ukuran Teks & Kepadatan Kartu"
            ) {
                Text(
                    text = "Ukuran Teks",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextSizePreset.entries.forEach { preset ->
                        FilterChip(
                            selected = settings.textSizePreset == preset,
                            onClick = { onSetTextSize(preset) },
                            label = { Text(preset.label) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("text_size_${preset.name.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Ukuran & Lengkungan Kartu",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CardDensityPreset.entries.forEach { density ->
                        FilterChip(
                            selected = settings.cardDensity == density,
                            onClick = { onSetCardDensity(density) },
                            label = { Text(density.label) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("card_density_${density.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // 4. Pilihan Font
        item(key = "font_picker") {
            SettingsCard(
                icon = Icons.Rounded.TextFields,
                title = "Pilihan Font"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppFontChoice.entries.forEach { font ->
                        val selected = settings.fontChoice == font
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else kasColors.cardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSetFontChoice(font) }
                                .testTag("font_${font.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = font.label,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = fontFamilyFor(font)
                                        ),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = font.subtitle,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = fontFamilyFor(font)
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Aktif",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Editing Peletakan Layout Dashboard
        item(key = "layout_editor") {
            SettingsCard(
                icon = Icons.Rounded.DashboardCustomize,
                title = "Editing Peletakan Layout"
            ) {
                Text(
                    text = "Tampilan Kartu Dompet",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WalletLayoutStyle.entries.forEach { style ->
                        FilterChip(
                            selected = settings.walletLayoutStyle == style,
                            onClick = { onSetWalletLayoutStyle(style) },
                            label = { Text(style.label) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wallet_layout_${style.name.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Urutan & Visibilitas Bagian Beranda",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                settings.sectionOrder.forEachIndexed { index, section ->
                    val isVisible = section !in settings.hiddenSections
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${index + 1}. ${section.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = section.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            IconButton(
                                onClick = { onMoveSectionUp(section) },
                                enabled = index > 0,
                                modifier = Modifier.testTag("move_up_${section.name.lowercase()}")
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Naikkan posisi")
                            }

                            IconButton(
                                onClick = { onMoveSectionDown(section) },
                                enabled = index < settings.sectionOrder.lastIndex,
                                modifier = Modifier.testTag("move_down_${section.name.lowercase()}")
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = "Turunkan posisi")
                            }

                            Switch(
                                checked = isVisible,
                                onCheckedChange = { onToggleSectionVisibility(section) },
                                modifier = Modifier.testTag("toggle_vis_${section.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // 6. Data & Akun
        item(key = "account_data") {
            Surface(
                shape = RoundedCornerShape(dimens.cornerRadius),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, kasColors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(dimens.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Akun & Data Spreadsheet",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Masuk sebagai: ${userName.ifBlank { "Pengguna Google" }} ($userEmail)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        onClick = onImportNov2026,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Muat Ulang Data Nov 2026 (Lampiran)")
                    }

                    Button(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Keluar Akun Google", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    val kasColors = LocalKasFlowColors.current
    val dimens = LocalKasFlowDimens.current

    Surface(
        shape = RoundedCornerShape(dimens.cornerRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, kasColors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(dimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}
