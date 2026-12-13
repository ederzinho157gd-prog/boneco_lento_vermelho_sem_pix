package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.model.AppThemePalette
import com.example.data.model.DeviceInfo
import com.example.data.model.FreeFireVersion
import com.example.data.model.InstalledFreeFireStatus
import com.example.data.model.InterfacePreferences
import com.example.data.repository.DeviceTelemetryProvider
import com.example.ui.components.SensiGamerCard
import com.example.ui.components.SensiSecondaryButton
import com.example.ui.components.SensiSectionHeader
import com.example.ui.theme.SensiBorderSubtle
import com.example.ui.theme.SensiMutedGray
import com.example.ui.theme.SensiObsidian
import com.example.ui.theme.SensiSuccessGreen
import com.example.ui.theme.SensiSurfaceCard
import com.example.ui.theme.SensiSurfaceElevated
import com.example.ui.theme.SensiWhite

@Composable
fun SettingsScreen(
    deviceInfo: DeviceInfo?,
    activeVersion: FreeFireVersion,
    installedStatus: InstalledFreeFireStatus,
    activePalette: AppThemePalette,
    preferences: InterfacePreferences,
    historyCount: Int,
    onChangeVersion: (FreeFireVersion) -> Unit,
    onAutoDetectVersion: () -> Unit,
    onChangePalette: (AppThemePalette) -> Unit,
    onToggleNeon: (Boolean) -> Unit,
    onToggleCompact: (Boolean) -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SensiObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SensiSectionHeader(
                title = "CONFIGURAÇÕES",
                subtitle = "Paleta de cores do tema, versão do jogo e informações"
            )

            // Color Palette Theme Selector
            SensiGamerCard(
                highlighted = true,
                neonGlow = preferences.neonEffectsEnabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Palette,
                        contentDescription = "Paleta de cores do tema",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "PALETA DE CORES DO TEMA",
                        style = MaterialTheme.typography.titleMedium,
                        color = SensiWhite
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Escolha a cor principal do aplicativo. Tema ativo: ${activePalette.displayName}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SensiMutedGray
                )
                Spacer(modifier = Modifier.height(12.dp))

                val rows = AppThemePalette.entries.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { rowPalettes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowPalettes.forEach { palette ->
                                ThemePaletteSwatchCard(
                                    palette = palette,
                                    selected = palette == activePalette,
                                    onClick = { onChangePalette(palette) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowPalettes.size < 3) {
                                repeat(3 - rowPalettes.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Free Fire Version Switcher
            SensiGamerCard(highlighted = false, modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = "Versão do Free Fire",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "ALTERAR VERSÃO DO FREE FIRE",
                        style = MaterialTheme.typography.titleMedium,
                        color = SensiWhite
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FreeFireVersion.entries.forEach { version ->
                    val isSelected = activeVersion == version
                    val isInstalled = when (version) {
                        FreeFireVersion.ORIGINAL -> installedStatus.originalInstalled
                        FreeFireVersion.MAX -> installedStatus.maxInstalled
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) SensiSurfaceElevated else SensiObsidian,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else SensiBorderSubtle
                        ),
                        onClick = { onChangeVersion(version) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("settings_ff_${version.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = version.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SensiWhite
                                    )
                                    if (isInstalled) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = SensiSuccessGreen.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, SensiSuccessGreen)
                                        ) {
                                            Text(
                                                text = "INSTALADO",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SensiSuccessGreen,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = version.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SensiMutedGray
                                )
                            }
                            Icon(
                                imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = if (isSelected) "Ativo" else "Inativo",
                                tint = if (isSelected) MaterialTheme.colorScheme.secondary else SensiBorderSubtle
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                SensiSecondaryButton(
                    text = "DETECTAR VERSÃO INSTALADA",
                    icon = Icons.Filled.Radar,
                    onClick = onAutoDetectVersion,
                    accentRed = true,
                    hapticEnabled = preferences.hapticFeedbackEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "settings_autodetect_ff_button"
                )
            }

            // Interface Preferences
            SensiGamerCard(highlighted = false, modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "Preferências de interface",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "PREFERÊNCIAS DE INTERFACE",
                        style = MaterialTheme.typography.titleMedium,
                        color = SensiWhite
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                PreferenceToggleRow(
                    title = "Efeitos de brilho (Neon)",
                    description = "Ativa brilhos sutis nos cartões e botões com a cor do tema.",
                    checked = preferences.neonEffectsEnabled,
                    onCheckedChange = onToggleNeon
                )
                Spacer(modifier = Modifier.height(8.dp))
                PreferenceToggleRow(
                    title = "Modo compacto",
                    description = "Reduz o espaçamento interno dos cartões para visualizar mais dados na tela.",
                    checked = preferences.compactModeEnabled,
                    onCheckedChange = onToggleCompact
                )
                Spacer(modifier = Modifier.height(8.dp))
                PreferenceToggleRow(
                    title = "Feedback tátil (Vibração leve)",
                    description = "Retorno tátil suave ao pressionar os botões principais.",
                    checked = preferences.hapticFeedbackEnabled,
                    onCheckedChange = onToggleHaptic
                )
            }

            // Clear History
            SensiGamerCard(highlighted = false, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LIMPAR HISTÓRICO",
                            style = MaterialTheme.typography.titleMedium,
                            color = SensiWhite
                        )
                        Text(
                            text = "$historyCount registro(s) salvo(s) atualmente.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SensiMutedGray
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                SensiSecondaryButton(
                    text = "APAGAR TODOS OS REGISTROS",
                    icon = Icons.Filled.DeleteSweep,
                    onClick = { showClearConfirm = true },
                    accentRed = true,
                    hapticEnabled = preferences.hapticFeedbackEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "settings_clear_history_button"
                )
            }

            // Device Model & Hardware Summary
            SensiGamerCard(highlighted = false, modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhoneAndroid,
                        contentDescription = "Modelo do dispositivo",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "MODELO DO DISPOSITIVO",
                        style = MaterialTheme.typography.titleMedium,
                        color = SensiWhite
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (deviceInfo != null) {
                    SettingsInfoLine("Modelo", deviceInfo.fullModelName)
                    SettingsInfoLine("Sistema", deviceInfo.androidVersion)
                    SettingsInfoLine("Processador", deviceInfo.processorInfo)
                    SettingsInfoLine("Núcleos", "${deviceInfo.cpuCores}")
                    SettingsInfoLine("Memória RAM", DeviceTelemetryProvider.formatBytes(deviceInfo.totalRamBytes))
                    SettingsInfoLine("Tela", "${deviceInfo.screenWidthPx}x${deviceInfo.screenHeightPx} (${deviceInfo.densityDpi} DPI)")
                }
            }

            // About Application + Developer Credit (@shinoffx)
            SensiGamerCard(highlighted = false, modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "Informações sobre o aplicativo",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "SOBRE O APLICATIVO",
                        style = MaterialTheme.typography.titleMedium,
                        color = SensiWhite
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                SettingsInfoLine("Nome", "SENSI GENERATOR")
                SettingsInfoLine("Versão do aplicativo", BuildConfig.VERSION_NAME)
                SettingsInfoLine("Desenvolvido por", "@shinoffx", highlightValue = true)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Aplicativo desenvolvido por @shinoffx. O SENSI GENERATOR gera recomendações personalizadas de sensibilidade e analisa métricas reais do dispositivo para orientar melhorias de fluidez no Free Fire, sem alterar arquivos internos do jogo ou configurações do sistema automaticamente.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SensiMutedGray
                )
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = SensiSurfaceCard,
            titleContentColor = SensiWhite,
            textContentColor = SensiMutedGray,
            title = { Text("LIMPAR HISTÓRICO?", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Essa ação removerá permanentemente todas as sensibilidades salvas no histórico.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("APAGAR TUDO", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearConfirm = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = SensiWhite)
                ) {
                    Text("CANCELAR")
                }
            }
        )
    }
}

@Composable
private fun ThemePaletteSwatchCard(
    palette: AppThemePalette,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = Color(palette.primaryHex)
    val glowColor = Color(palette.glowHex)
    val checkColor = if (palette.useDarkOnPrimary) SensiObsidian else SensiWhite
    val shape = RoundedCornerShape(14.dp)

    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag("settings_palette_${palette.name.lowercase()}"),
        shape = shape,
        color = if (selected) SensiSurfaceElevated else SensiObsidian,
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) primaryColor else SensiBorderSubtle
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(primaryColor, glowColor)
                        )
                    )
                    .border(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) SensiWhite else SensiBorderSubtle,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Tema ${palette.displayName} selecionado",
                        tint = checkColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = palette.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) SensiWhite else SensiMutedGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SensiObsidian,
        border = BorderStroke(1.dp, SensiBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = SensiWhite
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SensiMutedGray
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = SensiMutedGray,
                    uncheckedTrackColor = SensiSurfaceCard,
                    uncheckedBorderColor = SensiBorderSubtle
                )
            )
        }
    }
}

@Composable
private fun SettingsInfoLine(
    label: String,
    value: String,
    highlightValue: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = SensiMutedGray)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = if (highlightValue) MaterialTheme.colorScheme.secondary else SensiWhite
        )
    }
}
