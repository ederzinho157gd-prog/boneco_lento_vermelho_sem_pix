package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DeviceInfo
import com.example.data.model.FreeFireVersion
import com.example.data.model.InterfacePreferences
import com.example.data.model.SensitivityProfile
import com.example.data.model.SensitivityStyle
import com.example.data.repository.SensitivityEngine
import com.example.ui.components.FuturisticRadarPulse
import com.example.ui.components.SensiGamerCard
import com.example.ui.components.SensiPrimaryButton
import com.example.ui.components.SensiProgressBar
import com.example.ui.components.SensiSecondaryButton
import com.example.ui.components.SensiSectionHeader
import com.example.ui.theme.SensiBorderSubtle
import com.example.ui.theme.SensiCarbon
import com.example.ui.theme.SensiMutedGray
import com.example.ui.theme.SensiObsidian
import com.example.ui.theme.SensiSuccessGreen
import com.example.ui.theme.SensiSurfaceCard
import com.example.ui.theme.SensiSurfaceElevated
import com.example.ui.theme.SensiWhite
import com.example.ui.viewmodel.GeneratorStep
import com.example.ui.viewmodel.GeneratorUiState
import kotlin.math.roundToInt

@Composable
fun GeneratorScreen(
    state: GeneratorUiState,
    deviceInfo: DeviceInfo?,
    activeVersion: FreeFireVersion,
    preferences: InterfacePreferences,
    onConfirmDetectedModel: () -> Unit,
    onChooseManualModel: () -> Unit,
    onManualSearchChanged: (String) -> Unit,
    onCustomModelChanged: (String) -> Unit,
    onSelectManualModel: (String) -> Unit,
    onSelectStyleAndGenerate: (SensitivityStyle) -> Unit,
    onRegenerate: () -> Unit,
    onUpdateDpi: (Int) -> Unit,
    onCopyProfile: (SensitivityProfile) -> Unit,
    onSaveProfile: () -> Unit,
    onBackStep: () -> Boolean,
    onRestartWizard: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = state.step != GeneratorStep.MODEL_CONFIRM) {
        onBackStep()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SensiObsidian)
    ) {
        AnimatedContent(
            targetState = state.step,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
            label = "generator_step_transition"
        ) { step ->
            when (step) {
                GeneratorStep.MODEL_CONFIRM -> ModelConfirmStep(
                    detectedModel = deviceInfo?.fullModelName ?: state.selectedModel,
                    deviceInfo = deviceInfo,
                    activeVersion = activeVersion,
                    preferences = preferences,
                    onConfirm = onConfirmDetectedModel,
                    onIncorrect = onChooseManualModel
                )
                GeneratorStep.MANUAL_MODEL -> ManualModelStep(
                    searchQuery = state.manualSearchQuery,
                    customModelInput = state.customModelInput,
                    onSearchChanged = onManualSearchChanged,
                    onCustomModelChanged = onCustomModelChanged,
                    onSelectModel = onSelectManualModel,
                    onBack = { onBackStep() },
                    preferences = preferences
                )
                GeneratorStep.STYLE_SELECT -> StyleSelectStep(
                    selectedModel = state.selectedModel,
                    activeVersion = activeVersion,
                    initialStyle = state.selectedStyle,
                    preferences = preferences,
                    onGenerateWithStyle = onSelectStyleAndGenerate,
                    onBack = { onBackStep() }
                )
                GeneratorStep.GENERATING -> GeneratingAnimationStep(
                    progress = state.generationProgress,
                    statusText = state.generationStatusText,
                    isCompletedBanner = state.generationFinishedBanner,
                    selectedModel = state.selectedModel,
                    style = state.selectedStyle,
                    neon = preferences.neonEffectsEnabled
                )
                GeneratorStep.RESULT -> {
                    val profile = state.currentResult
                    if (profile != null) {
                        SensitivityResultStep(
                            profile = profile,
                            preferences = preferences,
                            onUpdateDpi = onUpdateDpi,
                            onCopy = { onCopyProfile(profile) },
                            onRegenerate = onRegenerate,
                            onSave = onSaveProfile,
                            onNewGeneration = onRestartWizard
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModelConfirmStep(
    detectedModel: String,
    deviceInfo: DeviceInfo?,
    activeVersion: FreeFireVersion,
    preferences: InterfacePreferences,
    onConfirm: () -> Unit,
    onIncorrect: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StepIndicatorRow(currentStep = 1, totalSteps = 3, label = "ETAPA 1 DE 3 • IDENTIFICAÇÃO")

            SensiGamerCard(
                highlighted = true,
                neonGlow = preferences.neonEffectsEnabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhoneAndroid,
                            contentDescription = "Modelo detectado",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "ESSE É O MODELO DO SEU CELULAR?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SensiWhite,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SensiObsidian,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = detectedModel.ifBlank { "Dispositivo Android" },
                                style = MaterialTheme.typography.headlineLarge,
                                color = SensiWhite,
                                textAlign = TextAlign.Center
                            )
                            if (deviceInfo != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${deviceInfo.screenWidthPx}x${deviceInfo.screenHeightPx} px • ${deviceInfo.densityDpi} DPI • ${activeVersion.displayName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SensiMutedGray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    SensiPrimaryButton(
                        text = "SIM, ESTÁ CORRETO",
                        icon = Icons.Filled.Check,
                        onClick = onConfirm,
                        neonGlow = preferences.neonEffectsEnabled,
                        hapticEnabled = preferences.hapticFeedbackEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "generator_model_correct_button"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SensiSecondaryButton(
                        text = "NÃO, ESTÁ INCORRETO",
                        icon = Icons.Filled.Close,
                        onClick = onIncorrect,
                        accentRed = false,
                        hapticEnabled = preferences.hapticFeedbackEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "generator_model_incorrect_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun ManualModelStep(
    searchQuery: String,
    customModelInput: String,
    onSearchChanged: (String) -> Unit,
    onCustomModelChanged: (String) -> Unit,
    onSelectModel: (String) -> Unit,
    onBack: () -> Unit,
    preferences: InterfacePreferences
) {
    val filteredPresets = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            SensitivityEngine.popularDevicePresets
        } else {
            SensitivityEngine.popularDevicePresets.filter {
                it.modelName.contains(searchQuery, ignoreCase = true) ||
                    it.brand.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = SensiWhite
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                SensiSectionHeader(
                    title = "INFORMAR MODELO MANUALMENTE",
                    subtitle = "Digite o modelo exato ou escolha da lista compatível"
                )
            }

            SensiGamerCard(highlighted = false) {
                Text(
                    text = "DIGITE O MODELO DO SEU CELULAR",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = customModelInput,
                    onValueChange = onCustomModelChanged,
                    placeholder = { Text("Ex: Samsung Galaxy A54, Redmi Note 13...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = SensiBorderSubtle,
                        focusedTextColor = SensiWhite,
                        unfocusedTextColor = SensiWhite,
                        cursorColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generator_custom_model_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                SensiPrimaryButton(
                    text = "USAR ESTE MODELO",
                    icon = Icons.Filled.Check,
                    enabled = customModelInput.trim().length >= 2,
                    onClick = { onSelectModel(customModelInput) },
                    neonGlow = preferences.neonEffectsEnabled,
                    hapticEnabled = preferences.hapticFeedbackEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "generator_confirm_custom_model_button"
                )
            }

            SensiSectionHeader(title = "OU SELECIONE UM APARELHO POPULAR")

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChanged,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Buscar modelo",
                        tint = SensiMutedGray
                    )
                },
                placeholder = { Text("Filtrar marca ou modelo (Samsung, Redmi, Moto...)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = SensiBorderSubtle,
                    focusedTextColor = SensiWhite,
                    unfocusedTextColor = SensiWhite,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            filteredPresets.forEach { preset ->
                SensiGamerCard(
                    highlighted = false,
                    onClick = { onSelectModel(preset.modelName) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.modelName,
                                style = MaterialTheme.typography.titleMedium,
                                color = SensiWhite
                            )
                            Text(
                                text = preset.brand,
                                style = MaterialTheme.typography.labelSmall,
                                color = SensiMutedGray
                            )
                        }
                        Text(
                            text = "SELECIONAR",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            if (filteredPresets.isEmpty()) {
                Text(
                    text = "Nenhum modelo encontrado no filtro. Digite o nome do seu aparelho no campo acima.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SensiMutedGray
                )
            }
        }
    }
}

@Composable
private fun StyleSelectStep(
    selectedModel: String,
    activeVersion: FreeFireVersion,
    initialStyle: SensitivityStyle,
    preferences: InterfacePreferences,
    onGenerateWithStyle: (SensitivityStyle) -> Unit,
    onBack: () -> Unit
) {
    var chosenStyle by remember(initialStyle) { mutableStateOf(initialStyle) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = SensiWhite
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                StepIndicatorRow(
                    currentStep = 2,
                    totalSteps = 3,
                    label = "ETAPA 2 DE 3 • ESTILO DE JOGO",
                    modifier = Modifier.weight(1f)
                )
            }

            SensiSectionHeader(
                title = "ESCOLHA SEU ESTILO DE SENSIBILIDADE",
                subtitle = "Aparelho: $selectedModel • ${activeVersion.displayName}"
            )

            SensitivityStyle.entries.forEach { style ->
                val isSelected = chosenStyle == style
                SensiGamerCard(
                    highlighted = isSelected,
                    neonGlow = preferences.neonEffectsEnabled,
                    onClick = { chosenStyle = style },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generator_style_${style.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = style.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SensiWhite
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else SensiObsidian,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                ) {
                                    Text(
                                        text = style.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else SensiWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = style.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SensiMutedGray
                            )
                        }
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Estilo selecionado",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            SensiPrimaryButton(
                text = "GERAR SENSIBILIDADE",
                icon = Icons.Filled.LocalFireDepartment,
                onClick = { onGenerateWithStyle(chosenStyle) },
                neonGlow = preferences.neonEffectsEnabled,
                hapticEnabled = preferences.hapticFeedbackEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "generator_start_generation_button"
            )
        }
    }
}

@Composable
private fun GeneratingAnimationStep(
    progress: Float,
    statusText: String,
    isCompletedBanner: Boolean,
    selectedModel: String,
    style: SensitivityStyle,
    neon: Boolean
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 340),
        label = "gen_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        SensiGamerCard(
            highlighted = true,
            neonGlow = neon,
            contentPadding = PaddingValues(24.dp),
            modifier = Modifier.widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FuturisticRadarPulse(
                    isDone = isCompletedBanner,
                    neonEnabled = neon
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = if (isCompletedBanner) {
                        "SENSIBILIDADE GERADA COM SUCESSO!"
                    } else {
                        "GERANDO SENSIBILIDADE..."
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isCompletedBanner) SensiSuccessGreen else SensiWhite,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isCompletedBanner) {
                        "Configuração calibrada para $selectedModel (${style.badge})."
                    } else {
                        statusText
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                SensiProgressBar(
                    progress = animatedProgress,
                    height = 10.dp,
                    barColor = if (isCompletedBanner) SensiSuccessGreen else MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${(animatedProgress * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = SensiWhite
                )
            }
        }
    }
}

@Composable
private fun SensitivityResultStep(
    profile: SensitivityProfile,
    preferences: InterfacePreferences,
    onUpdateDpi: (Int) -> Unit,
    onCopy: () -> Unit,
    onRegenerate: () -> Unit,
    onSave: () -> Unit,
    onNewGeneration: () -> Unit
) {
    val metrics = listOf(
        "Geral" to profile.geral,
        "Ponto Vermelho" to profile.pontoVermelho,
        "Mira 2x" to profile.mira2x,
        "Mira 4x" to profile.mira4x,
        "Mira AWM" to profile.miraAwm,
        "Olhadinha" to profile.olhadinha
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val isWide = maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SensiSectionHeader(
                        title = "SENSIBILIDADE GERADA",
                        subtitle = "${profile.deviceModel} • ${profile.freeFireVersion.displayName}",
                        badge = profile.style.badge,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Auto-saved status pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SensiSurfaceElevated,
                    border = BorderStroke(1.dp, SensiSuccessGreen.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BookmarkAdded,
                            contentDescription = "Salvo no histórico",
                            tint = SensiSuccessGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Salva automaticamente no Histórico (escala Free Fire 0–200).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SensiWhite
                        )
                    }
                }

                // Sensitivity Cards Grid (2 columns on phones, 3 columns on tablets)
                val columns = if (isWide) 3 else 2
                val rows = metrics.chunked(columns)
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { (label, value) ->
                            SensitivityValueCard(
                                label = label,
                                value = value,
                                neon = preferences.neonEffectsEnabled,
                                compact = preferences.compactModeEnabled,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size < columns) {
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Adjustable DPI Recommendation Card
                SensiGamerCard(
                    highlighted = true,
                    neonGlow = preferences.neonEffectsEnabled,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = "DPI recomendada",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "DPI RECOMENDADA (AJUSTÁVEL)",
                                style = MaterialTheme.typography.titleMedium,
                                color = SensiWhite
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Text(
                                text = "${profile.recommendedDpi} DPI",
                                style = MaterialTheme.typography.headlineMedium,
                                color = SensiWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { onUpdateDpi(profile.recommendedDpi - 10) },
                            modifier = Modifier
                                .size(48.dp)
                                .background(SensiObsidian, RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Remove,
                                contentDescription = "Diminuir DPI sugerida",
                                tint = SensiWhite
                            )
                        }

                        Slider(
                            value = profile.recommendedDpi.toFloat(),
                            onValueChange = { raw ->
                                val snapped = ((raw / 5f).roundToInt() * 5)
                                onUpdateDpi(snapped)
                            },
                            valueRange = profile.minDpiSuggestion.toFloat()..profile.maxDpiSuggestion.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = SensiBorderSubtle
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = { onUpdateDpi(profile.recommendedDpi + 10) },
                            modifier = Modifier
                                .size(48.dp)
                                .background(SensiObsidian, RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Aumentar DPI sugerida",
                                tint = SensiWhite
                            )
                        }
                    }

                    Text(
                        text = "Sugestão de referência para o aparelho. Este aplicativo não altera a DPI do Android automaticamente — ajuste manualmente em Opções do Desenvolvedor se desejar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SensiMutedGray
                    )
                }

                // Action Buttons
                SensiPrimaryButton(
                    text = "COPIAR CONFIGURAÇÃO",
                    icon = Icons.Filled.ContentCopy,
                    onClick = onCopy,
                    neonGlow = preferences.neonEffectsEnabled,
                    hapticEnabled = preferences.hapticFeedbackEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "result_copy_button"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SensiSecondaryButton(
                        text = "GERAR NOVAMENTE",
                        icon = Icons.Filled.Refresh,
                        onClick = onRegenerate,
                        accentRed = true,
                        hapticEnabled = preferences.hapticFeedbackEnabled,
                        modifier = Modifier.weight(1f),
                        testTag = "result_regenerate_button"
                    )
                    SensiSecondaryButton(
                        text = "SALVAR NO HISTÓRICO",
                        icon = Icons.Filled.Save,
                        onClick = onSave,
                        accentRed = false,
                        hapticEnabled = preferences.hapticFeedbackEnabled,
                        modifier = Modifier.weight(1f),
                        testTag = "result_save_button"
                    )
                }

                SensiSecondaryButton(
                    text = "ESCOLHER OUTRO MODELO / ESTILO",
                    onClick = onNewGeneration,
                    accentRed = false,
                    hapticEnabled = preferences.hapticFeedbackEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SensitivityValueCard(
    label: String,
    value: Int,
    neon: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    SensiGamerCard(
        highlighted = false,
        neonGlow = neon,
        contentPadding = PaddingValues(if (compact) 12.dp else 14.dp),
        modifier = modifier
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = SensiMutedGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                color = SensiWhite
            )
            Text(
                text = "/ 200",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        SensiProgressBar(
            progress = value / 200f,
            height = 6.dp
        )
    }
}

@Composable
private fun StepIndicatorRow(
    currentStep: Int,
    totalSteps: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "$currentStep / $totalSteps",
                style = MaterialTheme.typography.labelMedium,
                color = SensiMutedGray
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        SensiProgressBar(
            progress = currentStep.toFloat() / totalSteps.toFloat(),
            height = 5.dp
        )
    }
}
