package com.example.data.repository

import com.example.data.local.SensitivityDao
import com.example.data.local.SensitivityEntity
import com.example.data.local.StoredUserSettings
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.AppThemePalette
import com.example.data.model.DeviceInfo
import com.example.data.model.FreeFireVersion
import com.example.data.model.InstalledFreeFireStatus
import com.example.data.model.SensitivityProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SensitivityRepository(
    private val sensitivityDao: SensitivityDao,
    private val preferencesRepository: UserPreferencesRepository,
    private val telemetryProvider: DeviceTelemetryProvider
) {
    val userSettings: Flow<StoredUserSettings> = preferencesRepository.userSettings

    val historyProfiles: Flow<List<SensitivityProfile>> =
        sensitivityDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    fun readDeviceInfo(): DeviceInfo = telemetryProvider.readDeviceInfo()

    fun detectInstalledFreeFire(): InstalledFreeFireStatus = telemetryProvider.detectInstalledFreeFire()

    suspend fun saveProfile(profile: SensitivityProfile): Long {
        return sensitivityDao.insert(SensitivityEntity.fromDomain(profile))
    }

    suspend fun updateProfile(profile: SensitivityProfile) {
        sensitivityDao.update(SensitivityEntity.fromDomain(profile))
    }

    suspend fun deleteHistoryItem(id: Long) {
        sensitivityDao.deleteById(id)
    }

    suspend fun clearHistory() {
        sensitivityDao.clearAll()
    }

    suspend fun completeOnboarding(version: FreeFireVersion) {
        preferencesRepository.completeOnboarding(version)
    }

    suspend fun setFreeFireVersion(version: FreeFireVersion) {
        preferencesRepository.setFreeFireVersion(version)
    }

    suspend fun setThemePalette(palette: AppThemePalette) {
        preferencesRepository.setThemePalette(palette)
    }

    suspend fun setNeonEffectsEnabled(enabled: Boolean) {
        preferencesRepository.setNeonEffectsEnabled(enabled)
    }

    suspend fun setCompactModeEnabled(enabled: Boolean) {
        preferencesRepository.setCompactModeEnabled(enabled)
    }

    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        preferencesRepository.setHapticFeedbackEnabled(enabled)
    }
}
