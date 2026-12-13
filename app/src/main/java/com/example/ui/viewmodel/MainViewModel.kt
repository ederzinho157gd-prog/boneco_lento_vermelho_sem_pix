package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.StoredUserSettings
import com.example.data.model.AppThemePalette
import com.example.data.model.DeviceInfo
import com.example.data.model.FreeFireVersion
import com.example.data.model.InstalledFreeFireStatus
import com.example.data.model.OptimizationReport
import com.example.data.model.SensitivityProfile
import com.example.data.model.SensitivityStyle
import com.example.data.repository.OptimizationAnalyzer
import com.example.data.repository.SensitivityEngine
import com.example.data.repository.SensitivityRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GeneratorStep {
    MODEL_CONFIRM,
    MANUAL_MODEL,
    STYLE_SELECT,
    GENERATING,
    RESULT
}

enum class OptimizerStep {
    READY,
    ANALYZING,
    COMPLETED
}

data class GeneratorUiState(
    val step: GeneratorStep = GeneratorStep.MODEL_CONFIRM,
    val selectedModel: String = "",
    val isUsingDetectedDevice: Boolean = true,
    val manualSearchQuery: String = "",
    val customModelInput: String = "",
    val selectedStyle: SensitivityStyle = SensitivityStyle.MEDIA,
    val generationProgress: Float = 0f,
    val generationStatusText: String = "INICIALIZANDO MÓDULO DE CALIBRAÇÃO...",
    val generationFinishedBanner: Boolean = false,
    val currentResult: SensitivityProfile? = null,
    val variationSeed: Int = 0,
    val autoSavedId: Long? = null
)

data class OptimizerUiState(
    val step: OptimizerStep = OptimizerStep.READY,
    val progress: Float = 0f,
    val statusText: String = "PRONTO PARA ANALISAR",
    val report: OptimizationReport? = null
)

data class MainUiState(
    val settings: StoredUserSettings = StoredUserSettings(),
    val deviceInfo: DeviceInfo? = null,
    val installedFreeFire: InstalledFreeFireStatus = InstalledFreeFireStatus(),
    val history: List<SensitivityProfile> = emptyList(),
    val generator: GeneratorUiState = GeneratorUiState(),
    val optimizer: OptimizerUiState = OptimizerUiState()
)

class MainViewModel(
    private val repository: SensitivityRepository
) : ViewModel() {

    private val _deviceInfo = MutableStateFlow(repository.readDeviceInfo())
    private val _installedFreeFire = MutableStateFlow(repository.detectInstalledFreeFire())
    private val _generator = MutableStateFlow(
        GeneratorUiState(selectedModel = _deviceInfo.value.fullModelName)
    )
    private val _optimizer = MutableStateFlow(
        OptimizerUiState(
            report = OptimizationAnalyzer.analyze(_deviceInfo.value, FreeFireVersion.ORIGINAL)
        )
    )

    private var generationJob: Job? = null
    private var optimizationJob: Job? = null

    private data class BaseAppData(
        val settings: StoredUserSettings,
        val deviceInfo: DeviceInfo,
        val installedFreeFire: InstalledFreeFireStatus,
        val history: List<SensitivityProfile>
    )

    private val baseDataFlow = combine(
        repository.userSettings,
        _deviceInfo,
        _installedFreeFire,
        repository.historyProfiles
    ) { settings, deviceInfo, installed, history ->
        BaseAppData(settings, deviceInfo, installed, history)
    }

    val uiState: StateFlow<MainUiState> = combine(
        baseDataFlow,
        _generator,
        _optimizer
    ) { base, generator, optimizer ->
        MainUiState(
            settings = base.settings,
            deviceInfo = base.deviceInfo,
            installedFreeFire = base.installedFreeFire,
            history = base.history,
            generator = generator,
            optimizer = optimizer
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(
            deviceInfo = _deviceInfo.value,
            installedFreeFire = _installedFreeFire.value
        )
    )

    fun refreshDeviceInfo() {
        val latest = repository.readDeviceInfo()
        _deviceInfo.value = latest
        _installedFreeFire.value = repository.detectInstalledFreeFire()
        if (_generator.value.isUsingDetectedDevice &&
            _generator.value.step == GeneratorStep.MODEL_CONFIRM
        ) {
            _generator.update { it.copy(selectedModel = latest.fullModelName) }
        }
    }

    fun detectAndApplyFreeFireIfSingle(): InstalledFreeFireStatus {
        val status = repository.detectInstalledFreeFire()
        _installedFreeFire.value = status
        status.singleInstalledVersion?.let { single ->
            setFreeFireVersion(single)
        }
        return status
    }

    fun completeOnboarding(version: FreeFireVersion) {
        viewModelScope.launch {
            repository.completeOnboarding(version)
        }
    }

    fun setFreeFireVersion(version: FreeFireVersion) {
        viewModelScope.launch {
            repository.setFreeFireVersion(version)
        }
    }

    fun setThemePalette(palette: AppThemePalette) {
        viewModelScope.launch {
            repository.setThemePalette(palette)
        }
    }

    fun setNeonEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNeonEffectsEnabled(enabled)
        }
    }

    fun setCompactModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setCompactModeEnabled(enabled)
        }
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHapticFeedbackEnabled(enabled)
        }
    }

    // --- Sensitivity Generator Flow ---

    fun resetGeneratorWizard() {
        generationJob?.cancel()
        val detectedName = _deviceInfo.value.fullModelName
        _generator.value = GeneratorUiState(
            step = GeneratorStep.MODEL_CONFIRM,
            selectedModel = detectedName,
            isUsingDetectedDevice = true
        )
    }

    fun confirmDetectedModel() {
        val detectedName = _deviceInfo.value.fullModelName
        _generator.update {
            it.copy(
                step = GeneratorStep.STYLE_SELECT,
                selectedModel = detectedName,
                isUsingDetectedDevice = true
            )
        }
    }

    fun chooseManualModelStep() {
        _generator.update {
            it.copy(
                step = GeneratorStep.MANUAL_MODEL,
                isUsingDetectedDevice = false
            )
        }
    }

    fun updateManualSearchQuery(query: String) {
        _generator.update { it.copy(manualSearchQuery = query) }
    }

    fun updateCustomModelInput(modelText: String) {
        _generator.update { it.copy(customModelInput = modelText) }
    }

    fun selectManualModel(modelName: String) {
        val clean = modelName.trim()
        if (clean.isBlank()) return
        _generator.update {
            it.copy(
                selectedModel = clean,
                isUsingDetectedDevice = false,
                step = GeneratorStep.STYLE_SELECT
            )
        }
    }

    fun goBackInGenerator(): Boolean {
        val currentStep = _generator.value.step
        return when (currentStep) {
            GeneratorStep.MANUAL_MODEL -> {
                _generator.update { it.copy(step = GeneratorStep.MODEL_CONFIRM) }
                true
            }
            GeneratorStep.STYLE_SELECT -> {
                val backTo = if (_generator.value.isUsingDetectedDevice) {
                    GeneratorStep.MODEL_CONFIRM
                } else {
                    GeneratorStep.MANUAL_MODEL
                }
                _generator.update { it.copy(step = backTo) }
                true
            }
            GeneratorStep.RESULT -> {
                _generator.update { it.copy(step = GeneratorStep.STYLE_SELECT) }
                true
            }
            GeneratorStep.GENERATING -> {
                generationJob?.cancel()
                _generator.update {
                    it.copy(
                        step = GeneratorStep.STYLE_SELECT,
                        generationProgress = 0f,
                        generationFinishedBanner = false
                    )
                }
                true
            }
            GeneratorStep.MODEL_CONFIRM -> false
        }
    }

    fun selectStyleAndGenerate(style: SensitivityStyle) {
        _generator.update {
            it.copy(
                selectedStyle = style,
                step = GeneratorStep.GENERATING,
                generationProgress = 0f,
                generationFinishedBanner = false,
                generationStatusText = "ANALISANDO PARÂMETROS DE HARDWARE..."
            )
        }
        runGenerationAnimation(style = style, incrementVariation = false)
    }

    fun regenerateCurrentStyle() {
        val currentStyle = _generator.value.selectedStyle
        _generator.update {
            it.copy(
                step = GeneratorStep.GENERATING,
                generationProgress = 0f,
                generationFinishedBanner = false,
                generationStatusText = "RECALIBRANDO EIXOS X / Y..."
            )
        }
        runGenerationAnimation(style = currentStyle, incrementVariation = true)
    }

    private fun runGenerationAnimation(style: SensitivityStyle, incrementVariation: Boolean) {
        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            val nextSeed = if (incrementVariation) _generator.value.variationSeed + 1 else 0
            val stages = listOf(
                0.18f to "IDENTIFICANDO DENSIDADE DE TELA...",
                0.42f to "CALCULANDO RESPOSTA DE TOQUE...",
                0.68f to "AJUSTANDO MIRAS RED DOT, 2X, 4X E AWM...",
                0.90f to "OTIMIZANDO SUGESTÃO DE DPI...",
                1.00f to "FINALIZANDO CONFIGURAÇÃO..."
            )
            for ((targetProgress, label) in stages) {
                _generator.update {
                    it.copy(
                        generationProgress = targetProgress,
                        generationStatusText = label
                    )
                }
                delay(380L)
            }

            val settings = uiState.value.settings
            val device = repository.readDeviceInfo()
            _deviceInfo.value = device

            val profile = SensitivityEngine.generateProfile(
                selectedModel = _generator.value.selectedModel.ifBlank { device.fullModelName },
                isUsingDetectedDevice = _generator.value.isUsingDetectedDevice,
                deviceInfo = device,
                freeFireVersion = settings.freeFireVersion,
                style = style,
                variationSeed = nextSeed
            )

            // Auto-save to persistent Room history
            val insertedId = repository.saveProfile(profile)
            val savedProfile = profile.copy(id = insertedId)

            _generator.update {
                it.copy(
                    generationFinishedBanner = true,
                    currentResult = savedProfile,
                    variationSeed = nextSeed,
                    autoSavedId = insertedId
                )
            }
            delay(700L)
            _generator.update {
                it.copy(
                    step = GeneratorStep.RESULT,
                    generationFinishedBanner = false
                )
            }
        }
    }

    fun updateSuggestedDpi(newDpi: Int) {
        val current = _generator.value.currentResult ?: return
        val clamped = newDpi.coerceIn(current.minDpiSuggestion, current.maxDpiSuggestion)
        val updated = current.copy(recommendedDpi = clamped)
        _generator.update { it.copy(currentResult = updated) }
    }

    fun saveCurrentProfileExplicitly() {
        val current = _generator.value.currentResult ?: return
        viewModelScope.launch {
            if (current.id > 0L) {
                repository.updateProfile(current)
            } else {
                val id = repository.saveProfile(current)
                _generator.update {
                    it.copy(
                        currentResult = current.copy(id = id),
                        autoSavedId = id
                    )
                }
            }
        }
    }

    fun openHistoryProfileInResult(profile: SensitivityProfile) {
        _generator.update {
            it.copy(
                step = GeneratorStep.RESULT,
                selectedModel = profile.deviceModel,
                selectedStyle = profile.style,
                currentResult = profile,
                autoSavedId = profile.id
            )
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // --- Device Optimizer Flow ---

    fun startDeviceOptimizationAnalysis() {
        optimizationJob?.cancel()
        optimizationJob = viewModelScope.launch {
            _optimizer.update {
                it.copy(
                    step = OptimizerStep.ANALYZING,
                    progress = 0.15f,
                    statusText = "LENDO MEMÓRIA RAM EM TEMPO REAL..."
                )
            }
            delay(360L)
            val freshDevice = repository.readDeviceInfo()
            _deviceInfo.value = freshDevice

            _optimizer.update {
                it.copy(
                    progress = 0.50f,
                    statusText = "VERIFICANDO NÚCLEOS E ARMAZENAMENTO..."
                )
            }
            delay(360L)

            _optimizer.update {
                it.copy(
                    progress = 0.85f,
                    statusText = "MONTANDO RECOMENDAÇÕES PERSONALIZADAS..."
                )
            }
            delay(360L)

            val report = OptimizationAnalyzer.analyze(
                deviceInfo = freshDevice,
                freeFireVersion = uiState.value.settings.freeFireVersion
            )

            _optimizer.update {
                it.copy(
                    step = OptimizerStep.COMPLETED,
                    progress = 1f,
                    statusText = "ANÁLISE CONCLUÍDA",
                    report = report
                )
            }
        }
    }

    fun resetOptimizerToReady() {
        optimizationJob?.cancel()
        val freshDevice = repository.readDeviceInfo()
        _deviceInfo.value = freshDevice
        _optimizer.update {
            it.copy(
                step = OptimizerStep.READY,
                progress = 0f,
                statusText = "PRONTO PARA ANALISAR",
                report = OptimizationAnalyzer.analyze(freshDevice, uiState.value.settings.freeFireVersion)
            )
        }
    }

    class Factory(private val repository: SensitivityRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
