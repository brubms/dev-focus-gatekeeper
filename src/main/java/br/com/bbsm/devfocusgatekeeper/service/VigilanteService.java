package br.com.bbsm.devfocusgatekeeper.service;

import br.com.bbsm.devfocusgatekeeper.gui.JanelaDesafio;
import br.com.bbsm.devfocusgatekeeper.model.Pergunta;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class VigilanteService {

    private final MonitorProcessoService monitorService;
    private final QuizService quizService;
    private final GeminiService geminiService; // 🤖 Injetado aqui!

    private String processoAlvo = "SkyrimSE.exe";
    private String tema = "Spring Boot";

    private LocalDateTime liberadoAte = null;
    private boolean janelaAberta = false;

    @Scheduled(fixedRate = 3000)
    public void vigiar() {
        if (liberadoAte != null && LocalDateTime.now().isBefore(liberadoAte)) {
            return;
        }

        if (monitorService.isProcessoEmExecucao(processoAlvo) && !janelaAberta) {
            monitorService.encerrarProcesso(processoAlvo);
            janelaAberta = true;
            System.out.println("🚨 Vigilante brecou o " + processoAlvo + "! Abrindo desafio...");

            Pergunta pergunta = quizService.sortearPergunta(tema);

            SwingUtilities.invokeLater(() -> {
                // Passamos o geminiService para a JanelaDesafio:
                JanelaDesafio janela = new JanelaDesafio(pergunta, monitorService, processoAlvo, geminiService, () -> {
                    liberadoAte = LocalDateTime.now().plusHours(2);
                    System.out.println("🎉 ACESSO LIBERADO até: " + liberadoAte);
                    iniciarSkyrim();
                });

                janela.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        janelaAberta = false;
                    }
                });

                janela.setVisible(true);
            });
        }
    }

    public void iniciarSkyrim() {
        try {
            new ProcessBuilder("C:\\Games\\Skyrim Anniversary Edition\\skse64_loader.exe")
                    .directory(new java.io.File("C:\\Games\\Skyrim Anniversary Edition"))
                    .start();
            System.out.println("⚔️ Dragonborn autorizado! Skyrim iniciado com sucesso!");
        } catch (Exception e) {
            System.err.println("Erro ao iniciar o Skyrim: " + e.getMessage());
        }
    }
}