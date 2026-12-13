package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DeviceInfo
import com.example.data.model.FreeFireVersion
import com.example.data.model.InterfacePreferences
import com.example.data.model.SensitivityProfile
import com.example.data.repository.DeviceTelemetryProvider
import com.example.ui.components.SensiGamerCard
import com.example.ui.components.SensiPrimaryButton
import com.example.ui.components.SensiSecondaryButton
import com.example.ui.components.SensiSectionHeader
import com.example.ui.components.TelemetryChipCard
import com.example.ui.theme.SensiMutedGray
import com.example.ui.theme.SensiObsidian
import com.example.ui.theme.SensiWhite

@Composable
fun HomeScreen(
    deviceInfo: DeviceInfo?,
    activeVersion: FreeFireVersion,
    latestProfile: SensitivityProfile?,
    preferences: InterfacePreferences,
    onRefreshTelemetry: () -> Unit,
    onGenerateClick: () -> Unit,
    onOptimizeClick: () -> Unit,
    onOpenLatestProfile: (SensitivityProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val compact = preferences.compactModeEnabled
    val neon = preferences.neonEffectsEnabled
    val haptic = preferences.hapticFeedbackEnabled

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(SensiObsidian)
    ) {
        val isWide = maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top HUD: Brand identity on left + Real Device Monitoring Panel on upper-right (stacks cleanly on narrow phones)
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        BrandHeroHudCard(
                            activeVersion = activeVersion,
                            deviceInfo = deviceInfo,
                            neon = neon,
                            modifier = Modifier.weight(0.95f)
                        )
                        if (deviceInfo != null) {
                            DeviceMonitoringPanel(
                                deviceInfo = deviceInfo,
                                compact = compact,
                                onRefresh = onRefreshTelemetry,
                                modifier = Modifier.weight(1.25f)
                            )
                        }
                    }
                } else {
                    // On mobile portrait, place brand header + upper-right aligned telemetry badge & compact cards
                    BrandCompactHeader(
                        activeVersion = activeVersion,
                        onRefresh = onRefreshTelemetry,
                        neon = neon
                    )
                    if (deviceInfo != null) {
                        DeviceMonitoringPanel(
                            deviceInfo = deviceInfo,
                            compact = compact,
                            onRefresh = onRefreshTelemetry,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Central Hero Action Card with GERAR SENSIBILIDADE + OTIMIZAR CELULAR
                SensiGamerCard(
                    highlighted = true,
                    neonGlow = neon,
                    contentPadding = PaddingValues(if (compact) 16.dp else 20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_gamer_hero_bg),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            SensiObsidian.copy(alpha = 0.94f),
                                            SensiObsidian.copy(alpha = 0.72f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(if (compact) 14.dp else 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "CALIBRAÇÃO TÁTICA FREE FIRE",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "PRONTO PARA SUBIR CAPA?",
                                style = MaterialTheme.typography.headlineLarge,
                                color = SensiWhite
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Gere sensibilidade personalizada para ${deviceInfo?.fullModelName ?: "seu celular"} no ${activeVersion.displayName}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SensiMutedGray
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            SensiPrimaryButton(
                                text = "GERAR SENSIBILIDADE",
                                icon = Icons.Filled.LocalFireDepartment,
                                onClick = onGenerateClick,
                                neonGlow = neon,
                                hapticEnabled = haptic,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "home_generate_sensi_button"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            SensiSecondaryButton(
                                text = "OTIMIZAR CELULAR",
                                icon = Icons.Filled.Bolt,
                                onClick = onOptimizeClick,
                                accentRed = true,
                                hapticEnabled = haptic,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "home_optimize_phone_button"
                            )
                        }
                    }
                }

                // Latest Generated Profile Quick Card (if user has history)
                if (latestProfile != null) {
                    SensiSectionHeader(
                        title = "ÚLTIMA SENSIBILIDADE GERADA",
                        badge = latestProfile.style.badge
                    )
                    SensiGamerCard(
                        highlighted = false,
                        onClick = { onOpenLatestProfile(latestProfile) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_latest_profile_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = latestProfile.deviceModel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SensiWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${latestProfile.freeFireVersion.shortLabel} • DPI sugerida: ${latestProfile.recommendedDpi}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SensiMutedGray
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                            ) {
                                Text(
                                    text = "GERAL ${latestProfile.geral}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SensiWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun BrandCompactHeader(
    activeVersion: FreeFireVersion,
    onRefresh: () -> Unit,
    neon: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_sensi_launcher),
                contentDescription = "Logo Sensi Generator",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Column {
                Text(
                    text = "SENSI GENERATOR",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SensiWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "ATIVO: ${activeVersion.displayName.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (neon) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                )
            }
        }

        IconButton(
            onClick = onRefresh,
            modifier = Modifier.testTag("home_refresh_telemetry_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = "Atualizar leitura do dispositivo",
                tint = SensiWhite
            )
        }
    }
}

@Composable
private fun BrandHeroHudCard(
    activeVersion: FreeFireVersion,
    deviceInfo: DeviceInfo?,
    neon: Boolean,
    modifier: Modifier = Modifier
) {
    SensiGamerCard(
        highlighted = false,
        neonGlow = neon,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_sensi_launcher),
                contentDescription = "Logo Sensi Generator",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column {
                Text(
                    text = "SENSI GENERATOR",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SensiWhite
                )
                Text(
                    text = activeVersion.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Painel de telemetria em tempo real para calibração personalizada de mira e fluidez.",
            style = MaterialTheme.typography.bodyMedium,
            color = SensiMutedGray
        )
        if (deviceInfo != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Tela: ${deviceInfo.screenWidthPx}x${deviceInfo.screenHeightPx} • ${deviceInfo.densityDpi} DPI" +
                    (deviceInfo.refreshRateHz?.let { " • ${it}Hz" } ?: ""),
                style = MaterialTheme.typography.labelSmall,
                color = SensiWhite
            )
        }
    }
}

@Composable
private fun DeviceMonitoringPanel(
    deviceInfo: DeviceInfo,
    compact: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalRam = DeviceTelemetryProvider.formatBytes(deviceInfo.totalRamBytes)
    val availRam = DeviceTelemetryProvider.formatBytes(deviceInfo.availableRamBytes)
    val availStorage = DeviceTelemetryProvider.formatBytes(deviceInfo.availableStorageBytes)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SensiSectionHeader(
                title = "MONITORAMENTO DO DISPOSITIVO",
                badge = "REAL",
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Atualizar dados reais do aparelho",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Responsive 2-column grid of real hardware telemetry cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TelemetryChipCard(
                icon = Icons.Filled.Memory,
                label = "Memória RAM",
                value = totalRam,
                compact = compact,
                modifier = Modifier.weight(1f)
            )
            TelemetryChipCard(
                icon = Icons.Filled.SdStorage,
                label = "Memória disponível",
                value = "$availRam RAM\n$availStorage Armaz.",
                compact = compact,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TelemetryChipCard(
                icon = Icons.Filled.DeveloperBoard,
                label = "Processador",
                value = deviceInfo.processorInfo,
                compact = compact,
                modifier = Modifier.weight(1f)
            )
            TelemetryChipCard(
                icon = Icons.Filled.Speed,
                label = "Núcleos CPU",
                value = "${deviceInfo.cpuCores} núcleos",
                compact = compact,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TelemetryChipCard(
                icon = Icons.Filled.PhoneAndroid,
                label = "Modelo do celular",
                value = deviceInfo.fullModelName,
                compact = compact,
                modifier = Modifier.weight(1f)
            )
            TelemetryChipCard(
                icon = Icons.Filled.Android,
                label = "Versão do Android",
                value = deviceInfo.androidVersion,
                compact = compact,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
