package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.InterfacePreferences
import com.example.data.model.SensitivityProfile
import com.example.ui.components.SensiGamerCard
import com.example.ui.components.SensiPrimaryButton
import com.example.ui.components.SensiSecondaryButton
import com.example.ui.components.SensiSectionHeader
import com.example.ui.theme.SensiBorderSubtle
import com.example.ui.theme.SensiMutedGray
import com.example.ui.theme.SensiObsidian
import com.example.ui.theme.SensiSurfaceCard
import com.example.ui.theme.SensiWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    history: List<SensitivityProfile>,
    preferences: InterfacePreferences,
    onOpenProfile: (SensitivityProfile) -> Unit,
    onCopyProfile: (SensitivityProfile) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onGoToGenerator: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDetailProfile by remember { mutableStateOf<SensitivityProfile?>(null) }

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
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            SensiSectionHeader(
                title = "HISTÓRICO DE SENSIBILIDADES",
                subtitle = "Todas as configurações geradas ficam salvas no dispositivo",
                badge = "${history.size}"
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (history.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SensiGamerCard(
                        highlighted = false,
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
                                    imageVector = Icons.Filled.History,
                                    contentDescription = "Histórico vazio",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "NENHUMA SENSIBILIDADE SALVA",
                                style = MaterialTheme.typography.titleLarge,
                                color = SensiWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Gere sua primeira sensibilidade personalizada para salvar automaticamente aqui.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SensiMutedGray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            SensiPrimaryButton(
                                text = "GERAR PRIMEIRA SENSI",
                                icon = Icons.Filled.LocalFireDepartment,
                                onClick = onGoToGenerator,
                                neonGlow = preferences.neonEffectsEnabled,
                                hapticEnabled = preferences.hapticFeedbackEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "history_empty_generate_button"
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(items = history, key = { it.id }) { item ->
                        HistoryProfileCard(
                            profile = item,
                            compact = preferences.compactModeEnabled,
                            onOpenDetail = { selectedDetailProfile = item },
                            onCopy = { onCopyProfile(item) },
                            onDelete = { onDeleteProfile(item.id) }
                        )
                    }
                }
            }
        }
    }

    selectedDetailProfile?.let { profile ->
        HistoryDetailDialog(
            profile = profile,
            onDismiss = { selectedDetailProfile = null },
            onCopy = {
                onCopyProfile(profile)
                selectedDetailProfile = null
            },
            onOpenInEditor = {
                selectedDetailProfile = null
                onOpenProfile(profile)
            }
        )
    }
}

@Composable
private fun HistoryProfileCard(
    profile: SensitivityProfile,
    compact: Boolean,
    onOpenDetail: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormatted = remember(profile.createdAt) {
        SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale("pt", "BR"))
            .format(Date(profile.createdAt))
    }

    SensiGamerCard(
        highlighted = false,
        onClick = onOpenDetail,
        contentPadding = PaddingValues(if (compact) 12.dp else 16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_item_${profile.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.deviceModel,
                    style = MaterialTheme.typography.titleLarge,
                    color = SensiWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${profile.style.title} • ${profile.freeFireVersion.shortLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "DPI recomendada: ${profile.recommendedDpi}  |  $dateFormatted",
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
                    text = "GERAL ${profile.geral}",
                    style = MaterialTheme.typography.labelLarge,
                    color = SensiWhite,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SensiSecondaryButton(
                text = "ABRIR",
                icon = Icons.Filled.OpenInNew,
                onClick = onOpenDetail,
                accentRed = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onCopy,
                modifier = Modifier
                    .size(48.dp)
                    .background(SensiObsidian, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copiar configuração",
                    tint = SensiWhite
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .background(SensiObsidian, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Excluir registro",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun HistoryDetailDialog(
    profile: SensitivityProfile,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onOpenInEditor: () -> Unit
) {
    val dateFormatted = remember(profile.createdAt) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
            .format(Date(profile.createdAt))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SensiSurfaceCard,
        titleContentColor = SensiWhite,
        textContentColor = SensiWhite,
        title = {
            Column {
                Text(
                    text = profile.deviceModel,
                    style = MaterialTheme.typography.titleLarge,
                    color = SensiWhite
                )
                Text(
                    text = "${profile.style.title} • ${profile.freeFireVersion.displayName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailRow("Geral", "${profile.geral} / 200")
                DetailRow("Ponto Vermelho", "${profile.pontoVermelho} / 200")
                DetailRow("Mira 2x", "${profile.mira2x} / 200")
                DetailRow("Mira 4x", "${profile.mira4x} / 200")
                DetailRow("Mira AWM", "${profile.miraAwm} / 200")
                DetailRow("Olhadinha", "${profile.olhadinha} / 200")
                DetailRow("DPI recomendada", "${profile.recommendedDpi}")
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Salvo em: $dateFormatted",
                    style = MaterialTheme.typography.labelSmall,
                    color = SensiMutedGray
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onCopy,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("COPIAR", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = onOpenInEditor,
                    colors = ButtonDefaults.textButtonColors(contentColor = SensiWhite)
                ) {
                    Text("AJUSTAR DPI")
                }
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = SensiMutedGray)
                ) {
                    Text("FECHAR")
                }
            }
        }
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SensiObsidian,
        border = BorderStroke(1.dp, SensiBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = SensiMutedGray)
            Text(text = value, style = MaterialTheme.typography.labelLarge, color = SensiWhite)
        }
    }
}
