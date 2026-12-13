package com.example

import com.example.data.model.DeviceInfo
import com.example.data.model.FreeFireVersion
import com.example.data.model.InstalledFreeFireStatus
import com.example.data.model.RamStatusLevel
import com.example.data.model.SensitivityStyle
import com.example.data.repository.OptimizationAnalyzer
import com.example.data.repository.SensitivityEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SensiEngineTest {

    private val sampleDevice = DeviceInfo(
        manufacturer = "Samsung",
        model = "SM-A546E",
        fullModelName = "Samsung SM-A546E",
        totalRamBytes = 6L * 1024L * 1024L * 1024L,
        availableRamBytes = 2L * 1024L * 1024L * 1024L,
        isLowMemory = false,
        cpuCores = 8,
        processorInfo = "Exynos 1380",
        androidVersion = "Android 14 (API 34)",
        sdkInt = 34,
        availableStorageBytes = 32L * 1024L * 1024L * 1024L,
        totalStorageBytes = 128L * 1024L * 1024L * 1024L,
        screenWidthPx = 1080,
        screenHeightPx = 2340,
        densityDpi = 420,
        refreshRateHz = 120
    )

    @Test
    fun `generateProfile returns valid Free Fire 0 to 200 ranges and DPI`() {
        SensitivityStyle.entries.forEach { style ->
            val profile = SensitivityEngine.generateProfile(
                selectedModel = "Samsung Galaxy A54",
                isUsingDetectedDevice = false,
                deviceInfo = sampleDevice,
                freeFireVersion = FreeFireVersion.MAX,
                style = style
            )
            assertTrue(profile.geral in 90..200)
            assertTrue(profile.pontoVermelho in 85..200)
            assertTrue(profile.mira2x in 80..200)
            assertTrue(profile.mira4x in 75..200)
            assertTrue(profile.miraAwm in 30..160)
            assertTrue(profile.olhadinha in 70..200)
            assertTrue(profile.recommendedDpi in 380..760)
        }
    }

    @Test
    fun `formatForClipboard includes all required sensitivity fields`() {
        val profile = SensitivityEngine.generateProfile(
            selectedModel = "Redmi Note 13",
            isUsingDetectedDevice = false,
            deviceInfo = sampleDevice,
            freeFireVersion = FreeFireVersion.ORIGINAL,
            style = SensitivityStyle.ALTA
        )
        val text = SensitivityEngine.formatForClipboard(profile)
        assertTrue(text.contains("Geral:"))
        assertTrue(text.contains("Ponto Vermelho:"))
        assertTrue(text.contains("Mira 2x:"))
        assertTrue(text.contains("Mira 4x:"))
        assertTrue(text.contains("Mira AWM:"))
        assertTrue(text.contains("Olhadinha:"))
        assertTrue(text.contains("DPI Recomendada"))
    }

    @Test
    fun `optimizationAnalyzer classifies RAM and includes 0_5x animation steps`() {
        val report = OptimizationAnalyzer.analyze(sampleDevice, FreeFireVersion.ORIGINAL)
        assertEquals(RamStatusLevel.MODERADA, report.ramStatus)
        assertEquals(5, report.animationScaleSteps.size)
        assertTrue(report.animationScaleSteps.any { it.contains("0,5x") })
    }

    @Test
    fun `installedFreeFireStatus handles single, both, and none installed`() {
        val onlyOriginal = InstalledFreeFireStatus(originalInstalled = true, maxInstalled = false)
        assertEquals(FreeFireVersion.ORIGINAL, onlyOriginal.singleInstalledVersion)
        assertFalse(onlyOriginal.bothInstalled)

        val onlyMax = InstalledFreeFireStatus(originalInstalled = false, maxInstalled = true)
        assertEquals(FreeFireVersion.MAX, onlyMax.singleInstalledVersion)
        assertFalse(onlyMax.bothInstalled)

        val both = InstalledFreeFireStatus(originalInstalled = true, maxInstalled = true)
        assertNull(both.singleInstalledVersion)
        assertTrue(both.bothInstalled)

        val none = InstalledFreeFireStatus(originalInstalled = false, maxInstalled = false)
        assertNull(none.singleInstalledVersion)
        assertFalse(none.bothInstalled)
    }
}
