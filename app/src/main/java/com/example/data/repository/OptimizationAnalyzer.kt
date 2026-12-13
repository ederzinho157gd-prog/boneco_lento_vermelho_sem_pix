package com.example.data.repository

import com.example.data.model.DeviceInfo
import com.example.data.model.FreeFireVersion
import com.example.data.model.OptimizationReport
import com.example.data.model.RamStatusLevel

object OptimizationAnalyzer {

    fun analyze(deviceInfo: DeviceInfo, freeFireVersion: FreeFireVersion): OptimizationReport {
        val totalRam = deviceInfo.totalRamBytes ?: 0L
        val availRam = deviceInfo.availableRamBytes ?: 0L

        val usagePercent = if (totalRam > 0L) {
            val used = (totalRam - availRam).coerceAtLeast(0L)
            ((used.toDouble() / totalRam.toDouble()) * 100.0).toInt().coerceIn(5, 98)
        } else {
            0
        }

        val totalRamGb = totalRam / (1024.0 * 1024.0 * 1024.0)
        val availRamMb = availRam / (1024.0 * 1024.0)

        val ramStatus = when {
            deviceInfo.isLowMemory || usagePercent >= 82 -> RamStatusLevel.ALTA
            usagePercent >= 62 -> RamStatusLevel.MODERADA
            else -> RamStatusLevel.SAUDAVEL
        }

        val ramSummary = when {
            totalRam <= 0L ->
                "O sistema não informou os detalhes de memória RAM neste aparelho. Ainda assim, preparamos um checklist prático de fluidez."
            ramStatus == RamStatusLevel.ALTA ->
                "Memória RAM com ocupação elevada ($usagePercent% em uso, ${DeviceTelemetryProvider.formatBytes(availRam)} livre). Fechar apps em segundo plano antes de abrir o ${freeFireVersion.shortLabel} ajuda a evitar fechamentos e engasgos."
            ramStatus == RamStatusLevel.MODERADA ->
                "Memória RAM com uso moderado ($usagePercent% em uso, ${DeviceTelemetryProvider.formatBytes(availRam)} livre). Liberar aplicativos pesados pode deixar a partida mais estável."
            else ->
                "Memória RAM com boa folga no momento ($usagePercent% em uso, ${DeviceTelemetryProvider.formatBytes(availRam)} livre). Mantenha apenas o jogo em primeiro plano para preservar a fluidez."
        }

        val manualApps = listOf(
            "Navegadores com múltiplas abas (Chrome, Opera, Samsung Internet) — consomem RAM continuamente.",
            "Redes sociais com reprodução automática de vídeo (TikTok, Instagram, Reels, Kwai).",
            "Aplicativos de streaming de vídeo ou música em segundo plano durante a partida.",
            "Gravadores de tela, editores de vídeo ou downloads ativos na barra de notificações.",
            "Dica: abra a tela de aplicativos recentes do Android e deslize os apps abertos antes de iniciar o jogo."
        )

        val perfTips = buildList {
            if (totalRamGb in 0.1..3.5 || availRamMb in 1.0..1200.0) {
                add("No ${freeFireVersion.shortLabel}, prefira o gráfico no modo 'Suave' com sombras desativadas para aliviar o uso de RAM (${DeviceTelemetryProvider.formatBytes(totalRam)} totais).")
            } else if (totalRamGb <= 5.5) {
                add("Para ${DeviceTelemetryProvider.formatBytes(totalRam)} de RAM, o ajuste gráfico 'Padrão' com 'Alto FPS' costuma entregar melhor equilíbrio entre visual e resposta.")
            } else {
                add("Seu aparelho possui ${DeviceTelemetryProvider.formatBytes(totalRam)} de RAM. Mesmo em aparelhos avançados, desativar sombras pesadas em salas lotadas melhora a consistência do toque.")
            }

            if (freeFireVersion == FreeFireVersion.MAX) {
                add("No Free Fire MAX, você pode desativar texturas HD extras ou efeitos de lobby nas configurações internas do jogo caso perceba aquecimento.")
            }
            add("Verifique nas configurações do jogo se a opção 'Alto FPS' está ativada caso o seu aparelho suporte boa dissipação térmica.")
            add("Com ${deviceInfo.cpuCores} núcleos detectados (${deviceInfo.processorInfo}), evite alternar para outros apps no meio da partida para não forçar recarregamento de memória.")
        }

        val stutterTips = buildList {
            val availStorageGb = (deviceInfo.availableStorageBytes ?: 0L) / (1024.0 * 1024.0 * 1024.0)
            if (availStorageGb in 0.1..5.0) {
                add("Armazenamento disponível baixo (${DeviceTelemetryProvider.formatBytes(deviceInfo.availableStorageBytes)}). Libere pelo menos 5 GB de espaço para o sistema operar sem lentidão.")
            } else {
                add("Mantenha espaço interno livre (atual: ${DeviceTelemetryProvider.formatBytes(deviceInfo.availableStorageBytes)}) removendo caches e arquivos temporários antigos.")
            }
            add("Evite jogar com o celular conectado ao carregador: o aquecimento reduz o clock do processador e causa quedas de fluidez.")
            add("Desative o modo 'Economia de Bateria' enquanto joga, pois ele limita o desempenho dos núcleos da CPU.")
            add("Ative o modo 'Não Perturbe' para impedir que notificações flutuantes atrapalhem a resposta do toque.")
        }

        val stabilityTips = listOf(
            "Dê preferência a conexões Wi-Fi 5 GHz próximas ao roteador ou sinal 4G/5G estável com outros downloads pausados.",
            "Reinicie o celular ao menos uma vez antes de sessões longas de ranqueada para limpar processos acumulados do sistema.",
            "Se o aparelho esquentar após várias partidas seguidas, remova a capa protetora temporariamente para ajudar na ventilação.",
            "Este aplicativo não altera arquivos do Free Fire nem modifica configurações do sistema automaticamente: todas as melhorias são aplicadas de forma segura por você."
        )

        val animationSteps = listOf(
            "1. Entrar nas configurações do celular.",
            "2. Abrir as opções do desenvolvedor.",
            "3. Localizar escala de animação da janela.",
            "4. Alterar para 0,5x.",
            "5. Repetir nas outras duas escalas de animação (escala de animação de transição e escala de duração do animator)."
        )

        val devActivationSteps = listOf(
            "1. Abra as Configurações do seu Android e toque em 'Sobre o telefone' (ou 'Sobre o dispositivo').",
            "2. Em aparelhos Samsung, toque em 'Informações do software'. Em Xiaomi/Redmi/POCO, procure por 'Versão do HyperOS / MIUI'.",
            "3. Toque 7 vezes seguidas em 'Número da compilação' (ou na versão do sistema) até surgir a mensagem 'Você agora é um desenvolvedor!'.",
            "4. Volte ao menu principal de Configurações ou em 'Sistema' e entre em 'Opções do desenvolvedor'."
        )

        return OptimizationReport(
            ramUsagePercent = usagePercent,
            availableRamFormatted = DeviceTelemetryProvider.formatBytes(deviceInfo.availableRamBytes),
            totalRamFormatted = DeviceTelemetryProvider.formatBytes(deviceInfo.totalRamBytes),
            availableStorageFormatted = DeviceTelemetryProvider.formatBytes(deviceInfo.availableStorageBytes),
            ramStatus = ramStatus,
            ramSummary = ramSummary,
            manualAppsToClose = manualApps,
            performanceRecommendations = perfTips,
            stutterReductionTips = stutterTips,
            stabilityRecommendations = stabilityTips,
            animationScaleSteps = animationSteps,
            developerActivationSteps = devActivationSteps
        )
    }
}
