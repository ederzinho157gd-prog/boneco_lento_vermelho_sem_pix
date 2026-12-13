package com.example.data.repository

import com.example.data.model.DeviceInfo
import com.example.data.model.FreeFireVersion
import com.example.data.model.SensitivityProfile
import com.example.data.model.SensitivityStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class DevicePreset(
    val brand: String,
    val modelName: String,
    val dpiBias: Int,
    val touchResponsivenessBias: Int
)

object SensitivityEngine {

    val popularDevicePresets: List<DevicePreset> = listOf(
        DevicePreset("Samsung", "Samsung Galaxy A14", dpiBias = 25, touchResponsivenessBias = 6),
        DevicePreset("Samsung", "Samsung Galaxy A15", dpiBias = 20, touchResponsivenessBias = 4),
        DevicePreset("Samsung", "Samsung Galaxy A24", dpiBias = 15, touchResponsivenessBias = 3),
        DevicePreset("Samsung", "Samsung Galaxy A34", dpiBias = 10, touchResponsivenessBias = 1),
        DevicePreset("Samsung", "Samsung Galaxy A54", dpiBias = 5, touchResponsivenessBias = 0),
        DevicePreset("Samsung", "Samsung Galaxy S23", dpiBias = -10, touchResponsivenessBias = -4),
        DevicePreset("Samsung", "Samsung Galaxy S24", dpiBias = -10, touchResponsivenessBias = -5),
        DevicePreset("Xiaomi", "Xiaomi Redmi Note 11", dpiBias = 15, touchResponsivenessBias = 3),
        DevicePreset("Xiaomi", "Xiaomi Redmi Note 12", dpiBias = 10, touchResponsivenessBias = 2),
        DevicePreset("Xiaomi", "Xiaomi Redmi Note 13", dpiBias = 10, touchResponsivenessBias = 1),
        DevicePreset("Xiaomi", "Xiaomi Redmi 12C", dpiBias = 35, touchResponsivenessBias = 8),
        DevicePreset("Xiaomi", "Xiaomi Redmi 13C", dpiBias = 30, touchResponsivenessBias = 7),
        DevicePreset("Xiaomi", "POCO X5 Pro", dpiBias = 0, touchResponsivenessBias = -2),
        DevicePreset("Xiaomi", "POCO X6 Pro", dpiBias = -10, touchResponsivenessBias = -5),
        DevicePreset("Xiaomi", "POCO M5", dpiBias = 20, touchResponsivenessBias = 5),
        DevicePreset("Motorola", "Motorola Moto G24", dpiBias = 30, touchResponsivenessBias = 7),
        DevicePreset("Motorola", "Motorola Moto G34", dpiBias = 20, touchResponsivenessBias = 4),
        DevicePreset("Motorola", "Motorola Moto G54", dpiBias = 15, touchResponsivenessBias = 2),
        DevicePreset("Motorola", "Motorola Moto G84", dpiBias = 5, touchResponsivenessBias = 0),
        DevicePreset("Motorola", "Motorola Edge 40", dpiBias = -5, touchResponsivenessBias = -3),
        DevicePreset("Realme", "Realme C55", dpiBias = 25, touchResponsivenessBias = 5),
        DevicePreset("Infinix", "Infinix Hot 30", dpiBias = 25, touchResponsivenessBias = 5),
        DevicePreset("ASUS", "ASUS ROG Phone", dpiBias = -15, touchResponsivenessBias = -6)
    )

    fun generateProfile(
        selectedModel: String,
        isUsingDetectedDevice: Boolean,
        deviceInfo: DeviceInfo,
        freeFireVersion: FreeFireVersion,
        style: SensitivityStyle,
        variationSeed: Int = 0
    ): SensitivityProfile {
        val cleanModel = selectedModel.trim().ifBlank { deviceInfo.fullModelName }
        val matchedPreset = popularDevicePresets.firstOrNull {
            cleanModel.contains(it.modelName, ignoreCase = true) ||
                it.modelName.contains(cleanModel, ignoreCase = true)
        }

        val modelHash = abs(cleanModel.lowercase(Locale.ROOT).hashCode())
        val microHashOffset = (modelHash % 5) - 2 // -2 .. +2 deterministic nuance per model
        val variationOffset = if (variationSeed == 0) 0 else ((variationSeed * 3) % 7) - 3

        val densityOffset = if (isUsingDetectedDevice) {
            when {
                deviceInfo.densityDpi <= 320 -> 8
                deviceInfo.densityDpi <= 420 -> 4
                deviceInfo.densityDpi >= 520 -> -4
                else -> 0
            }
        } else {
            matchedPreset?.touchResponsivenessBias ?: 2
        }

        val refreshOffset = if (isUsingDetectedDevice && (deviceInfo.refreshRateHz ?: 60) >= 120) {
            -4
        } else if (isUsingDetectedDevice && (deviceInfo.refreshRateHz ?: 60) >= 90) {
            -2
        } else {
            0
        }

        val versionGeralOffset = if (freeFireVersion == FreeFireVersion.MAX) -3 else 2
        val versionScopeOffset = if (freeFireVersion == FreeFireVersion.MAX) -2 else 1

        // Free Fire modern 0-200 sensitivity scale
        val baseGeral: Int
        val baseRedDot: Int
        val base2x: Int
        val base4x: Int
        val baseAwm: Int
        val baseOlhadinha: Int
        val baseDpi: Int

        when (style) {
            SensitivityStyle.ALTA -> {
                baseGeral = 186
                baseRedDot = 178
                base2x = 169
                base4x = 158
                baseAwm = 92
                baseOlhadinha = 165
                baseDpi = 560
            }
            SensitivityStyle.MEDIA -> {
                baseGeral = 162
                baseRedDot = 154
                base2x = 146
                base4x = 136
                baseAwm = 74
                baseOlhadinha = 140
                baseDpi = 480
            }
            SensitivityStyle.GRANDE -> {
                baseGeral = 195
                baseRedDot = 189
                base2x = 182
                base4x = 174
                baseAwm = 108
                baseOlhadinha = 178
                baseDpi = 640
            }
        }

        val totalOffset = densityOffset + refreshOffset + microHashOffset + variationOffset

        val geral = (baseGeral + totalOffset + versionGeralOffset).coerceIn(90, 200)
        val pontoVermelho = (baseRedDot + totalOffset + versionScopeOffset).coerceIn(85, 200)
        val mira2x = (base2x + totalOffset + versionScopeOffset).coerceIn(80, 200)
        val mira4x = (base4x + totalOffset + versionScopeOffset).coerceIn(75, 200)
        val miraAwm = (baseAwm + (totalOffset / 2) + versionScopeOffset).coerceIn(30, 160)
        val olhadinha = (baseOlhadinha + totalOffset).coerceIn(70, 200)

        val dpiBias = matchedPreset?.dpiBias ?: when {
            isUsingDetectedDevice && deviceInfo.densityDpi <= 320 -> 30
            isUsingDetectedDevice && deviceInfo.densityDpi >= 520 -> -20
            else -> 0
        }
        val dpiMaxBoost = if (freeFireVersion == FreeFireVersion.MAX) 15 else 0
        val rawDpi = baseDpi + dpiBias + dpiMaxBoost + ((modelHash % 5) * 5) + (variationSeed * 5 % 15)
        val roundedDpi = ((rawDpi + 2) / 5) * 5
        val clampedDpi = roundedDpi.coerceIn(380, 760)

        return SensitivityProfile(
            deviceModel = cleanModel,
            freeFireVersion = freeFireVersion,
            style = style,
            geral = geral,
            pontoVermelho = pontoVermelho,
            mira2x = mira2x,
            mira4x = mira4x,
            miraAwm = miraAwm,
            olhadinha = olhadinha,
            recommendedDpi = clampedDpi,
            minDpiSuggestion = 360,
            maxDpiSuggestion = 800,
            createdAt = System.currentTimeMillis()
        )
    }

    fun formatForClipboard(profile: SensitivityProfile): String {
        val dateText = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
            .format(Date(profile.createdAt))
        return buildString {
            appendLine("=== SENSI GENERATOR - FREE FIRE ===")
            appendLine("Aparelho: ${profile.deviceModel}")
            appendLine("Versão: ${profile.freeFireVersion.displayName}")
            appendLine("Estilo: ${profile.style.title}")
            appendLine("-----------------------------------")
            appendLine("Geral: ${profile.geral} / 200")
            appendLine("Ponto Vermelho: ${profile.pontoVermelho} / 200")
            appendLine("Mira 2x: ${profile.mira2x} / 200")
            appendLine("Mira 4x: ${profile.mira4x} / 200")
            appendLine("Mira AWM: ${profile.miraAwm} / 200")
            appendLine("Olhadinha: ${profile.olhadinha} / 200")
            appendLine("DPI Recomendada (manual): ${profile.recommendedDpi}")
            appendLine("-----------------------------------")
            append("Gerado em: $dateText")
        }
    }
}
