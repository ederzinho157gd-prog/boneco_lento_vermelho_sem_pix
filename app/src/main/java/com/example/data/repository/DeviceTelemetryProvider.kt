package com.example.data.repository

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.view.Display
import com.example.data.model.DeviceInfo
import com.example.data.model.InstalledFreeFireStatus
import java.io.File
import java.util.Locale

class DeviceTelemetryProvider(private val context: Context) {

    fun readDeviceInfo(): DeviceInfo {
        val manufacturer = formatManufacturer(Build.MANUFACTURER)
        val rawModel = Build.MODEL.orEmpty().trim()
        val fullModel = buildFullModelName(manufacturer, rawModel)

        val memoryInfo = ActivityManager.MemoryInfo()
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val hasMemoryInfo = runCatching {
            activityManager?.getMemoryInfo(memoryInfo)
            activityManager != null && memoryInfo.totalMem > 0L
        }.getOrDefault(false)

        val totalRam = if (hasMemoryInfo) memoryInfo.totalMem else null
        val availRam = if (hasMemoryInfo) memoryInfo.availMem else null
        val isLowMem = if (hasMemoryInfo) memoryInfo.lowMemory else false

        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val processor = readProcessorName()

        val androidVersion = "Android ${Build.VERSION.RELEASE ?: "?"} (API ${Build.VERSION.SDK_INT})"

        val storagePair = readInternalStorageBytes()

        val displayMetrics = context.resources.displayMetrics
        val refreshRate = readRefreshRateHz()

        return DeviceInfo(
            manufacturer = manufacturer,
            model = rawModel.ifBlank { "Desconhecido" },
            fullModelName = fullModel,
            totalRamBytes = totalRam,
            availableRamBytes = availRam,
            isLowMemory = isLowMem,
            cpuCores = cores,
            processorInfo = processor,
            androidVersion = androidVersion,
            sdkInt = Build.VERSION.SDK_INT,
            availableStorageBytes = storagePair?.first,
            totalStorageBytes = storagePair?.second,
            screenWidthPx = displayMetrics.widthPixels,
            screenHeightPx = displayMetrics.heightPixels,
            densityDpi = displayMetrics.densityDpi,
            refreshRateHz = refreshRate
        )
    }

    fun detectInstalledFreeFire(): InstalledFreeFireStatus {
        return InstalledFreeFireStatus(
            originalInstalled = isPackageInstalled(PACKAGE_FREE_FIRE_ORIGINAL),
            maxInstalled = isPackageInstalled(PACKAGE_FREE_FIRE_MAX)
        )
    }

    private fun isPackageInstalled(packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    private fun formatManufacturer(raw: String?): String {
        val clean = raw.orEmpty().trim()
        if (clean.isBlank()) return "Android"
        return clean.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
    }

    private fun buildFullModelName(manufacturer: String, model: String): String {
        if (model.isBlank()) return manufacturer
        return if (model.startsWith(manufacturer, ignoreCase = true)) {
            model
        } else {
            "$manufacturer $model"
        }
    }

    private fun readProcessorName(): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val socModel = Build.SOC_MODEL.orEmpty().trim()
            val socManuf = Build.SOC_MANUFACTURER.orEmpty().trim()
            if (socModel.isNotBlank() && !socModel.equals("unknown", ignoreCase = true)) {
                return if (socManuf.isNotBlank() &&
                    !socManuf.equals("unknown", ignoreCase = true) &&
                    !socModel.contains(socManuf, ignoreCase = true)
                ) {
                    "$socManuf $socModel"
                } else {
                    socModel
                }
            }
        }

        val cpuInfoHardware = runCatching {
            File("/proc/cpuinfo").takeIf { it.canRead() }?.useLines { lines ->
                lines.firstOrNull { line ->
                    line.startsWith("Hardware", ignoreCase = true) ||
                        line.startsWith("model name", ignoreCase = true)
                }?.substringAfter(':')?.trim()
            }
        }.getOrNull()

        if (!cpuInfoHardware.isNullOrBlank()) {
            return cpuInfoHardware
        }

        val hardware = Build.HARDWARE.orEmpty().trim()
        val abi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty().trim()
        return when {
            hardware.isNotBlank() && !hardware.equals("unknown", ignoreCase = true) && abi.isNotBlank() ->
                "$hardware ($abi)"
            hardware.isNotBlank() && !hardware.equals("unknown", ignoreCase = true) ->
                hardware
            abi.isNotBlank() -> abi
            else -> "Não informado pelo sistema"
        }
    }

    private fun readInternalStorageBytes(): Pair<Long, Long>? {
        return runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            stat.availableBytes to stat.totalBytes
        }.getOrNull()
    }

    private fun readRefreshRateHz(): Int? {
        return runCatching {
            val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
            display?.refreshRate?.toInt()?.takeIf { it > 0 }
        }.getOrNull()
    }

    companion object {
        const val PACKAGE_FREE_FIRE_ORIGINAL = "com.dts.freefireth"
        const val PACKAGE_FREE_FIRE_MAX = "com.dts.freefiremax"

        fun formatBytes(bytes: Long?): String {
            if (bytes == null || bytes <= 0L) return "Indisponível"
            val gb = bytes / (1024.0 * 1024.0 * 1024.0)
            return if (gb >= 1.0) {
                String.format(Locale("pt", "BR"), "%.2f GB", gb)
            } else {
                val mb = bytes / (1024.0 * 1024.0)
                String.format(Locale("pt", "BR"), "%.0f MB", mb)
            }
        }
    }
}
