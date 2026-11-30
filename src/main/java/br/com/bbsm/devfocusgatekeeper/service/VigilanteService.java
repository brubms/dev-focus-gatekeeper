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
    // Alvo que estamos vigiando (depois trocaremos para "SkyrimSE.exe"):
    private String processoAlvo = "notepad.exe";
    private String tema = "Spring Boot";
    // Controle de estado:
    private LocalDateTime liberadoAte = null;
    private boolean janelaAberta = false;
    // Roda sozinho a cada 3 segundos (3000 milissegundos):
    @Scheduled(fixedRate = 3000)
    public void vigiar() {
        // 1. Se você já acertou o quiz e ainda está dentro do horário livre, não faz nada!
        if (liberadoAte != null && LocalDateTime.now().isBefore(liberadoAte)) {
            return;
        }
        // 2. Se o jogo abriu e a janela AINDA NÃO está na tela:
        if (monitorService.isProcessoEmExecucao(processoAlvo) && !janelaAberta) {
            janelaAberta = true;
            System.out.println("🚨 Vigilante detectou " + processoAlvo + "! Abrindo desafio...");
            Pergunta pergunta = quizService.sortearPergunta(tema);
            SwingUtilities.invokeLater(() -> {
                JanelaDesafio janela = new JanelaDesafio(pergunta, monitorService, processoAlvo, () -> {
                    // Isso aqui é o onSucesso! SÓ RODA SE VOCÊ ACERTOU:
                    liberadoAte = LocalDateTime.now().plusHours(2);
                    System.out.println("🎉 ACESSO LIBERADO até: " + liberadoAte);
                });
// Quando a janela fechar (seja acertando ou errando), apenas destrava a flag:
                janela.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        janelaAberta = false;
                    }
                });
                janela.setVisible(true);
                janela.setVisible(true);
            });
        }
    }
}