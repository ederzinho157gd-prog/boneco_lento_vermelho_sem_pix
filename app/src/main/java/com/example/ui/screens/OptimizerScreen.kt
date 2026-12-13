package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.DeviceInfo
import com.example.data.model.InterfacePreferences
import com.example.data.model.OptimizationReport
import com.example.data.model.RamStatusLevel
import com.example.data.repository.DeviceTelemetryProvider
import com.example.ui.components.FuturisticRadarPulse
import com.example.ui.components.SensiGamerCard
import com.example.ui.components.SensiPrimaryButton
import com.example.ui.components.SensiProgressBar
import com.example.ui.components.SensiSecondaryButton
import com.example.ui.components.SensiSectionHeader
import com.example.ui.theme.SensiAmberWarning
import com.example.ui.theme.SensiBorderSubtle
import com.example.ui.theme.SensiMutedGray
import com.example.ui.theme.SensiObsidian
import com.example.ui.theme.SensiSuccessGreen
import com.example.ui.theme.SensiWhite
import com.example.ui.viewmodel.OptimizerStep
import com.example.ui.viewmodel.OptimizerUiState
import kotlin.math.roundToInt

@Composable
fun OptimizerScreen(
    state: OptimizerUiState,
    deviceInfo: DeviceInfo?,
    preferences: InterfacePreferences,
    onStartAnalysis: () -> Unit,
    onResetToReady: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = state.step != OptimizerStep.READY) {
        onResetToReady()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SensiObsidian)
    ) {
        when (state.step) {
            OptimizerStep.READY -> OptimizerReadyView(
                deviceInfo = deviceInfo,
                preferences = preferences,
                onStartAnalysis = onStartAnalysis
            )
            OptimizerStep.ANALYZING -> OptimizerAnalyzingView(
                progress = state.progress,
                statusText = state.statusText,
                neon = preferences.neonEffectsEnabled
            )
            OptimizerStep.COMPLETED -> {
                val report = state.report
                if (report != null) {
                    OptimizerCompletedView(
                        report = report,
                        preferences = preferences,
                        onReanalyze = onStartAnalysis
                    )
                }
            }
        }
    }
}

@Composable
private fun OptimizerReadyView(
    deviceInfo: DeviceInfo?,
    preferences: InterfacePreferences,
    onStartAnalysis: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SensiSectionHeader(
                title = "OTIMIZAR CELULAR",
                subtitle = "Diagnóstico real de memória RAM, armazenamento e recomendações de fluidez"
            )

            SensiGamerCard(
                highlighted = true,
                neonGlow = preferences.neonEffectsEnabled,
                contentPadding = PaddingValues(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "Otimizar celular",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "ANÁLISE DE DESEMPENHO DO APARELHO",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SensiWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "O aplicativo analisa as informações reais disponíveis no Android para recomendar ajustes seguros de fluidez e redução de travamentos, sem modificar arquivos do sistema ou prometer ganhos irreais de FPS.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SensiMutedGray,
                        textAlign = TextAlign.Center
                    )

                    if (deviceInfo != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SensiObsidian,
                            border = BorderStroke(1.dp, SensiBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "RAM Livre Atual",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SensiMutedGray
                                )
                                Text(
                                    text = "${DeviceTelemetryProvider.formatBytes(deviceInfo.availableRamBytes)} / ${DeviceTelemetryProvider.formatBytes(deviceInfo.totalRamBytes)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SensiWhite
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    SensiPrimaryButton(
                        text = "ANALISAR E OTIMIZAR AGORA",
                        icon = Icons.Filled.Bolt,
                        onClick = onStartAnalysis,
                        neonGlow = preferences.neonEffectsEnabled,
                        hapticEnabled = preferences.hapticFeedbackEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "optimizer_start_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun OptimizerAnalyzingView(
    progress: Float,
    statusText: String,
    neon: Boolean
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 320),
        label = "opt_progress"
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
                FuturisticRadarPulse(isDone = false, neonEnabled = neon)
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "ANALISANDO DISPOSITIVO...",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SensiWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                SensiProgressBar(progress = animatedProgress, height = 10.dp)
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
private fun OptimizerCompletedView(
    report: OptimizationReport,
    preferences: InterfacePreferences,
    onReanalyze: () -> Unit
) {
    val context = LocalContext.current
    var showDevActivationGuide by rememberSaveable { mutableStateOf(false) }

    val ramStatusColor = when (report.ramStatus) {
        RamStatusLevel.SAUDAVEL -> SensiSuccessGreen
        RamStatusLevel.MODERADA -> SensiAmberWarning
        RamStatusLevel.ALTA -> MaterialTheme.colorScheme.secondary
    }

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
            // Special Celebration Banner: OTIMIZAÇÃO CONCLUÍDA!
            SensiGamerCard(
                highlighted = true,
                neonGlow = preferences.neonEffectsEnabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(SensiSuccessGreen.copy(alpha = 0.16f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Otimização concluída",
                            tint = SensiSuccessGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "OTIMIZAÇÃO CONCLUÍDA!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SensiSuccessGreen
                        )
                        Text(
                            text = "Análise concluída com recomendações personalizadas para o seu aparelho.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SensiWhite
                        )
                    }
                }
            }

            // Special Android 0.5x Animation Recommendation Card (Mandatory!)
            SensiGamerCard(
                highlighted = true,
                neonGlow = preferences.neonEffectsEnabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "Escala de animação",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "RECOMENDAÇÃO DE FLUIDEZ NO ANDROID",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "PARA DEIXAR SEU CELULAR MAIS FLUIDO, RECOMENDAMOS DIMINUIR AS ANIMAÇÕES DO ANDROID PARA 0,5x.",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SensiWhite
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    report.animationScaleSteps.forEach { step ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SensiObsidian,
                            border = BorderStroke(1.dp, SensiBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SensiWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SensiObsidian,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    onClick = { showDevActivationGuide = !showDevActivationGuide },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "As Opções do Desenvolvedor não aparecem? Aprenda a ativar",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (showDevActivationGuide) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = "Expandir instruções",
                                tint = SensiWhite
                            )
                        }
                        AnimatedVisibility(visible = showDevActivationGuide) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                report.developerActivationSteps.forEach { devStep ->
                                    Text(
                                        text = devStep,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SensiMutedGray
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                SensiSecondaryButton(
                    text = "ABRIR CONFIGURAÇÕES DO CELULAR",
                    icon = Icons.Filled.Settings,
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_SETTINGS))
                        }
                    },
                    accentRed = true,
                    hapticEnabled = preferences.hapticFeedbackEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Real RAM Status Card
            SensiGamerCard(highlighted = false, modifier = Modifier.fillMaxWidth()) {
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
                            imageVector = Icons.Filled.Memory,
                            contentDescription = "Memória RAM",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "SITUAÇÃO DA MEMÓRIA RAM",
                            style = MaterialTheme.typography.titleMedium,
                            color = SensiWhite
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ramStatusColor.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, ramStatusColor)
                    ) {
                        Text(
                            text = report.ramStatus.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = ramStatusColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (report.ramUsagePercent > 0) {
                    SensiProgressBar(
                        progress = report.ramUsagePercent / 100f,
                        height = 9.dp,
                        barColor = ramStatusColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Em uso: ${report.ramUsagePercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = SensiWhite
                        )
                        Text(
                            text = "Livre: ${report.availableRamFormatted} / ${report.totalRamFormatted}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SensiMutedGray
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = report.ramSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SensiMutedGray
                )
            }

            // Manual Background Apps Card
            RecommendationListCard(
                title = "APLICATIVOS PARA FECHAR MANUALMENTE",
                icon = Icons.Filled.Apps,
                items = report.manualAppsToClose,
                accentColor = MaterialTheme.colorScheme.secondary
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                SensiSecondaryButton(
                    text = "GERENCIAR APPS NAS CONFIGURAÇÕES",
                    icon = Icons.Filled.Apps,
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_APPLICATION_SETTINGS))
                        }.onFailure {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_SETTINGS))
                            }
                        }
                    },
                    accentRed = false,
                    hapticEnabled = preferences.hapticFeedbackEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            RecommendationListCard(
                title = "RECOMENDAÇÕES DE DESEMPENHO",
                icon = Icons.Filled.Speed,
                items = report.performanceRecommendations,
                accentColor = MaterialTheme.colorScheme.secondary
            )

            RecommendationListCard(
                title = "DICAS PARA REDUZIR TRAVAMENTOS",
                icon = Icons.Filled.TipsAndUpdates,
                items = report.stutterReductionTips,
                accentColor = SensiAmberWarning
            )

            RecommendationListCard(
                title = "ESTABILIDADE E TRANSPARÊNCIA",
                icon = Icons.Filled.Shield,
                items = report.stabilityRecommendations,
                accentColor = SensiSuccessGreen
            )

            SensiPrimaryButton(
                text = "REANALISAR DISPOSITIVO",
                icon = Icons.Filled.Refresh,
                onClick = onReanalyze,
                neonGlow = preferences.neonEffectsEnabled,
                hapticEnabled = preferences.hapticFeedbackEnabled,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RecommendationListCard(
    title: String,
    icon: ImageVector,
    items: List<String>,
    accentColor: Color,
    footer: (@Composable () -> Unit)? = null
) {
    SensiGamerCard(highlighted = false, modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = SensiWhite
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { tip ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .size(6.dp)
                            .background(accentColor, CircleShape)
                    )
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SensiMutedGray,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        footer?.invoke()
    }
}
