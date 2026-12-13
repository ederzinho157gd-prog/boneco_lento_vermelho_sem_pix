package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FreeFireVersion
import com.example.data.model.InstalledFreeFireStatus
import com.example.ui.components.SensiGamerCard
import com.example.ui.components.SensiPrimaryButton
import com.example.ui.components.SensiProgressBar
import com.example.ui.theme.SensiBorderSubtle
import com.example.ui.theme.SensiMutedGray
import com.example.ui.theme.SensiObsidian
import com.example.ui.theme.SensiSuccessGreen
import com.example.ui.theme.SensiWhite
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(
    installedStatus: InstalledFreeFireStatus,
    onVersionConfirmed: (FreeFireVersion) -> Unit,
    modifier: Modifier = Modifier
) {
    val singleDetected = installedStatus.singleInstalledVersion
    var selectedVersion by rememberSaveable(singleDetected) {
        mutableStateOf(singleDetected ?: FreeFireVersion.ORIGINAL)
    }
    var autoProgress by remember { mutableFloatStateOf(0f) }

    // If exactly 1 Free Fire version is installed, auto-select and advance cleanly
    LaunchedEffect(singleDetected) {
        if (singleDetected != null) {
            selectedVersion = singleDetected
            val steps = 15
            for (i in 1..steps) {
                autoProgress = i.toFloat() / steps.toFloat()
                delay(90L)
            }
            onVersionConfirmed(singleDetected)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SensiObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Banner with custom gamer artwork
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                    color = SensiObsidian
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_gamer_hero_bg),
                            contentDescription = "Banner futurista do Sensi Generator",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.45f),
                                            SensiObsidian.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_sensi_launcher),
                                contentDescription = "Ícone do Sensi Generator",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.brand_title_upper),
                                style = MaterialTheme.typography.headlineLarge,
                                color = SensiWhite,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = stringResource(R.string.brand_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = stringResource(R.string.welcome_headline),
                    style = MaterialTheme.typography.headlineMedium,
                    color = SensiWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.welcome_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SensiMutedGray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                if (singleDetected != null) {
                    // Single version detected -> auto-selected card + smooth progress
                    SensiGamerCard(
                        highlighted = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SensiSuccessGreen.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, SensiSuccessGreen)
                            ) {
                                Text(
                                    text = "VERSÃO DETECTADA AUTOMATICAMENTE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SensiSuccessGreen,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = singleDetected.displayName,
                                style = MaterialTheme.typography.headlineLarge,
                                color = SensiWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Encontramos apenas esta versão instalada no seu celular e já selecionamos automaticamente para você.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SensiMutedGray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            SensiProgressBar(
                                progress = autoProgress,
                                height = 8.dp,
                                barColor = SensiSuccessGreen
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            SensiPrimaryButton(
                                text = "ENTRAR AGORA",
                                icon = Icons.AutoMirrored.Filled.ArrowForward,
                                onClick = { onVersionConfirmed(singleDetected) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "welcome_continue_button"
                            )
                        }
                    }
                } else {
                    val promptLabel = if (installedStatus.bothInstalled) {
                        "2 VERSÕES INSTALADAS • ESCOLHA QUAL USAR"
                    } else {
                        stringResource(R.string.select_version_prompt)
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            text = promptLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = SensiWhite,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    if (installedStatus.bothInstalled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Detectamos o Free Fire (Original) e o Free Fire MAX instalados neste aparelho. Selecione qual deseja calibrar:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SensiMutedGray,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    FreeFireVersionOptionCard(
                        version = FreeFireVersion.ORIGINAL,
                        selected = selectedVersion == FreeFireVersion.ORIGINAL,
                        isInstalled = installedStatus.originalInstalled,
                        icon = Icons.Filled.LocalFireDepartment,
                        onClick = { selectedVersion = FreeFireVersion.ORIGINAL },
                        testTag = "welcome_ff_original_card"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FreeFireVersionOptionCard(
                        version = FreeFireVersion.MAX,
                        selected = selectedVersion == FreeFireVersion.MAX,
                        isInstalled = installedStatus.maxInstalled,
                        icon = Icons.Filled.SportsEsports,
                        onClick = { selectedVersion = FreeFireVersion.MAX },
                        testTag = "welcome_ff_max_card"
                    )

                    Spacer(modifier = Modifier.height(26.dp))

                    SensiPrimaryButton(
                        text = stringResource(R.string.continue_to_panel),
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        onClick = { onVersionConfirmed(selectedVersion) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "welcome_continue_button"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Sua escolha ficará salva automaticamente e pode ser alterada depois em Configurações.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SensiMutedGray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FreeFireVersionOptionCard(
    version: FreeFireVersion,
    selected: Boolean,
    isInstalled: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    SensiGamerCard(
        highlighted = selected,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary else SensiObsidian,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = version.displayName,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else SensiWhite,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = version.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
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
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = version.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SensiMutedGray
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Icon(
                imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (selected) "Selecionado" else "Não selecionado",
                tint = if (selected) MaterialTheme.colorScheme.secondary else SensiBorderSubtle,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}
