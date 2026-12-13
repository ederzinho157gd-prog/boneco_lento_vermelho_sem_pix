package com.example.data.model

enum class FreeFireVersion(
    val displayName: String,
    val shortLabel: String,
    val description: String
) {
    ORIGINAL(
        displayName = "Free Fire (Original)",
        shortLabel = "FF Original",
        description = "Versão clássica leve, otimizada para máxima fluidez e resposta rápida em qualquer aparelho."
    ),
    MAX(
        displayName = "Free Fire MAX",
        shortLabel = "FF MAX",
        description = "Versão com gráficos aprimorados, efeitos detalhados e resposta de mira ajustada."
    );

    companion object {
        fun fromStored(value: String?): FreeFireVersion {
            return entries.firstOrNull { it.name == value } ?: ORIGINAL
        }
    }
}

enum class SensitivityStyle(
    val title: String,
    val badge: String,
    val description: String
) {
    ALTA(
        title = "SENSIBILIDADE ALTA",
        badge = "ALTA",
        description = "Movimentação ágil e subida rápida de capa para trocação intensa de curta e média distância."
    ),
    MEDIA(
        title = "SENSIBILIDADE MÉDIA",
        badge = "MÉDIA",
        description = "Equilíbrio preciso entre velocidade e estabilidade para controlar qualquer mira em ranqueadas."
    ),
    GRANDE(
        title = "SENSIBILIDADE GRANDE",
        badge = "GRANDE",
        description = "Giro máximo e resposta agressiva para puxadas rápidas, ideal para telas com menor DPI nativa."
    );

    companion object {
        fun fromStored(value: String?): SensitivityStyle {
            return entries.firstOrNull { it.name == value } ?: MEDIA
        }
    }
}

data class DeviceInfo(
    val manufacturer: String,
    val model: String,
    val fullModelName: String,
    val totalRamBytes: Long?,
    val availableRamBytes: Long?,
    val isLowMemory: Boolean,
    val cpuCores: Int,
    val processorInfo: String,
    val androidVersion: String,
    val sdkInt: Int,
    val availableStorageBytes: Long?,
    val totalStorageBytes: Long?,
    val screenWidthPx: Int,
    val screenHeightPx: Int,
    val densityDpi: Int,
    val refreshRateHz: Int?
)

data class SensitivityProfile(
    val id: Long = 0L,
    val deviceModel: String,
    val freeFireVersion: FreeFireVersion,
    val style: SensitivityStyle,
    val geral: Int,
    val pontoVermelho: Int,
    val mira2x: Int,
    val mira4x: Int,
    val miraAwm: Int,
    val olhadinha: Int,
    val recommendedDpi: Int,
    val minDpiSuggestion: Int = 360,
    val maxDpiSuggestion: Int = 800,
    val createdAt: Long = System.currentTimeMillis()
)

data class InterfacePreferences(
    val neonEffectsEnabled: Boolean = true,
    val compactModeEnabled: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true
)

enum class RamStatusLevel(val label: String) {
    SAUDAVEL("MEMÓRIA SAUDÁVEL"),
    MODERADA("USO MODERADO"),
    ALTA("USO ELEVADO")
}

data class OptimizationReport(
    val ramUsagePercent: Int,
    val availableRamFormatted: String,
    val totalRamFormatted: String,
    val availableStorageFormatted: String,
    val ramStatus: RamStatusLevel,
    val ramSummary: String,
    val manualAppsToClose: List<String>,
    val performanceRecommendations: List<String>,
    val stutterReductionTips: List<String>,
    val stabilityRecommendations: List<String>,
    val animationScaleSteps: List<String>,
    val developerActivationSteps: List<String>
)

enum class AppThemePalette(
    val displayName: String,
    val primaryHex: Long,
    val glowHex: Long,
    val darkHex: Long,
    val deepHex: Long,
    val useDarkOnPrimary: Boolean = false
) {
    CARMESIM_GAMER(
        displayName = "Vermelho",
        primaryHex = 0xFFFF1E2DL,
        glowHex = 0xFFFF4D5AL,
        darkHex = 0xFFB80012L,
        deepHex = 0xFF47080FL,
        useDarkOnPrimary = false
    ),
    CIANO_CYBER(
        displayName = "Azul Cyber",
        primaryHex = 0xFF00D8FFL,
        glowHex = 0xFF5CEEFFL,
        darkHex = 0xFF008CA8L,
        deepHex = 0xFF062B36L,
        useDarkOnPrimary = true
    ),
    ESMERALDA_TATICA(
        displayName = "Verde Neon",
        primaryHex = 0xFF00E676L,
        glowHex = 0xFF69F0AEL,
        darkHex = 0xFF00A152L,
        deepHex = 0xFF062E1CL,
        useDarkOnPrimary = true
    ),
    ROXO_PLASMA(
        displayName = "Roxo Plasma",
        primaryHex = 0xFFA855F7L,
        glowHex = 0xFFC084FCL,
        darkHex = 0xFF7E22CEL,
        deepHex = 0xFF2A0D45L,
        useDarkOnPrimary = false
    ),
    AMBAR_FURIA(
        displayName = "Laranja",
        primaryHex = 0xFFFF9100L,
        glowHex = 0xFFFFB74DL,
        darkHex = 0xFFC66900L,
        deepHex = 0xFF3B1E04L,
        useDarkOnPrimary = true
    ),
    TITANIO_PURO(
        displayName = "Monocromático",
        primaryHex = 0xFFFFFFFFL,
        glowHex = 0xFFD1D5DBL,
        darkHex = 0xFF6B7280L,
        deepHex = 0xFF232630L,
        useDarkOnPrimary = true
    );

    companion object {
        fun fromStored(value: String?): AppThemePalette {
            return entries.firstOrNull { it.name == value } ?: CARMESIM_GAMER
        }
    }
}

data class InstalledFreeFireStatus(
    val originalInstalled: Boolean = false,
    val maxInstalled: Boolean = false
) {
    val installedCount: Int
        get() = (if (originalInstalled) 1 else 0) + (if (maxInstalled) 1 else 0)

    val singleInstalledVersion: FreeFireVersion?
        get() = when {
            originalInstalled && !maxInstalled -> FreeFireVersion.ORIGINAL
            !originalInstalled && maxInstalled -> FreeFireVersion.MAX
            else -> null
        }

    val bothInstalled: Boolean
        get() = originalInstalled && maxInstalled
}
