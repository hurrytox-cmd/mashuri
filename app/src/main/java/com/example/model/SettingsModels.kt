package com.example.model

enum class ThemeMode(val label: String) {
    DARK("Mode Gelap"),
    LIGHT("Mode Terang"),
    SYSTEM("Ikuti Sistem");

    companion object {
        fun fromRaw(raw: String?): ThemeMode =
            entries.firstOrNull { it.name == raw } ?: DARK
    }
}

enum class AccentPalette(
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val tertiaryHex: Long
) {
    NEON_MINT("Neon Mint", 0xFF2EE59D, 0xFF38BDF8, 0xFFA78BFA),
    ELECTRIC_CYAN("Cyan Elektrik", 0xFF38BDF8, 0xFF2EE59D, 0xFFF472B6),
    SOFT_VIOLET("Violet Lembut", 0xFFA78BFA, 0xFF38BDF8, 0xFF34D399),
    CORAL_PEACH("Coral Neon", 0xFFFB7185, 0xFFFBBF24, 0xFF38BDF8),
    AMBER_GOLD("Emas Amber", 0xFFFBBF24, 0xFF2EE59D, 0xFF60A5FA);

    companion object {
        fun fromRaw(raw: String?): AccentPalette =
            entries.firstOrNull { it.name == raw } ?: NEON_MINT
    }
}

enum class AppFontChoice(val label: String, val subtitle: String) {
    PLUS_JAKARTA("Plus Jakarta Sans", "Modern & rapi untuk angka keuangan"),
    SPACE_GROTESK("Space Grotesk", "Geometris tegas & futuristik"),
    OUTFIT("Outfit", "Bulat halus & nyaman dibaca"),
    JETBRAINS_MONO("JetBrains Mono", "Monospace presisi ala terminal"),
    INTER("Inter", "Minimalis netral & jelas");

    companion object {
        fun fromRaw(raw: String?): AppFontChoice =
            entries.firstOrNull { it.name == raw } ?: PLUS_JAKARTA
    }
}

enum class TextSizePreset(val label: String, val scale: Float) {
    SMALL("Kecil", 0.90f),
    NORMAL("Normal", 1.00f),
    LARGE("Besar", 1.14f),
    EXTRA_LARGE("Ekstra", 1.26f);

    companion object {
        fun fromRaw(raw: String?): TextSizePreset =
            entries.firstOrNull { it.name == raw } ?: NORMAL
    }
}

enum class CardDensityPreset(
    val label: String,
    val cardPaddingDp: Int,
    val cornerRadiusDp: Int,
    val sectionSpacingDp: Int
) {
    COMPACT("Kompak", 12, 18, 12),
    STANDARD("Standar", 16, 24, 16),
    SPACIOUS("Lega", 20, 28, 20);

    companion object {
        fun fromRaw(raw: String?): CardDensityPreset =
            entries.firstOrNull { it.name == raw } ?: STANDARD
    }
}

enum class WalletLayoutStyle(val label: String) {
    CAROUSEL("Geser Kartu"),
    STACKED("Susun Vertikal"),
    GRID_TWO("Grid 2 Kolom");

    companion object {
        fun fromRaw(raw: String?): WalletLayoutStyle =
            entries.firstOrNull { it.name == raw } ?: CAROUSEL
    }
}

enum class DashboardSection(val title: String, val subtitle: String) {
    HERO_BALANCE("Total Saldo Gabungan", "Ringkasan likuiditas & tabungan"),
    WALLET_CARDS("Kartu Akun & Dompet", "Rincian saldo BCA, Mandiri, dan Cash"),
    BUDGET_PREVIEW("Pantauan Anggaran", "Kategori dengan pemakaian tertinggi"),
    RECENT_TRANSACTIONS("Transaksi Terbaru", "Catatan pemasukan & pengeluaran terakhir");

    companion object {
        val defaultOrder: List<DashboardSection> = entries.toList()
        fun fromRaw(raw: String): DashboardSection? =
            entries.firstOrNull { it.name == raw }
    }
}

data class AppearanceSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPalette: AccentPalette = AccentPalette.NEON_MINT,
    val fontChoice: AppFontChoice = AppFontChoice.PLUS_JAKARTA,
    val textSizePreset: TextSizePreset = TextSizePreset.NORMAL,
    val cardDensity: CardDensityPreset = CardDensityPreset.STANDARD,
    val walletLayoutStyle: WalletLayoutStyle = WalletLayoutStyle.CAROUSEL,
    val sectionOrder: List<DashboardSection> = DashboardSection.defaultOrder,
    val hiddenSections: Set<DashboardSection> = emptySet()
)
