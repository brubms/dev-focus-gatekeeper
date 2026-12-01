package br.com.bbsm.devfocusgatekeeper.gui;

import br.com.bbsm.devfocusgatekeeper.model.Pergunta;
import br.com.bbsm.devfocusgatekeeper.service.GeminiService;
import br.com.bbsm.devfocusgatekeeper.service.MonitorProcessoService;

import javax.swing.*;
import java.awt.*;

public class JanelaDesafio extends JFrame {

    public JanelaDesafio(Pergunta pergunta, MonitorProcessoService monitorProcessoService, String processoAlvo, GeminiService geminiService, Runnable onSucesso) {

        setTitle("⚔️ DEV FOCUS - DESAFIO DO GUARDIÃO");
        setSize(600, 450);
        setLocationRelativeTo(null);

        setAlwaysOnTop(true);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        JLabel cabecalho = new JLabel("[DESAFIO DO TEMA: " + pergunta.getTema() + "]");
        cabecalho.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel enunciado = new JLabel("<html><body style='width: 450px'>" + pergunta.getEnunciado() + "</body></html>");
        enunciado.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel painelTexto = new JPanel(new BorderLayout(10, 10));
        painelTexto.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        painelTexto.add(cabecalho, BorderLayout.NORTH);
        painelTexto.add(enunciado, BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel(new GridLayout(4, 1, 8, 8));
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        for (int i = 0; i < pergunta.getOpcoes().size(); i++) {
            int indice = i;
            String textoOpcao = pergunta.getOpcoes().get(i);
            JButton botao = new JButton(textoOpcao);

            botao.addActionListener(e -> {
                if (pergunta.isRespostaCorreta(indice)) {
                    JOptionPane.showMessageDialog(this, "🎉 Parabéns! Resposta Correta! Bom jogo!");
                    if (onSucesso != null) {
                        onSucesso.run();
                    }
                    dispose();
                } else {
                    // 🛑 ERROU! Ativa o Modo Aprendizado com a IA em vez de só fechar:
                    ativarModoAprendizado(pergunta, indice, geminiService, onSucesso);
                }
            });
            painelBotoes.add(botao);
        }

        setLayout(new BorderLayout());
        add(painelTexto, BorderLayout.NORTH);
        add(painelBotoes, BorderLayout.CENTER);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                monitorProcessoService.encerrarProcesso(processoAlvo);
                dispose();
            }
        });
    }

    // 🧠 MODO APRENDIZADO: A janela se transforma no Tutor da IA
    private void ativarModoAprendizado(Pergunta pergunta, int indiceEscolhido, GeminiService geminiService, Runnable onSucesso) {
        setTitle("🧠 MODO APRENDIZADO & TUTORIA - DEV FOCUS");
        setSize(700, 600);
        setLocationRelativeTo(null);

        // Limpa o quiz da tela
        getContentPane().removeAll();

        // 1. Painel com Explicação e Mini-Desafio
        JPanel painelDesafio = new JPanel(new BorderLayout(5, 5));
        painelDesafio.setBorder(BorderFactory.createTitledBorder(" 💡 Explicação e Mini-Desafio da IA "));

        JTextArea areaDesafio = new JTextArea("🤖 O Gemini está analisando sua resposta e gerando a explicação com um mini-desafio prático...\nAguarde alguns instantes...");
        areaDesafio.setEditable(false);
        areaDesafio.setLineWrap(true);
        areaDesafio.setWrapStyleWord(true);
        areaDesafio.setFont(new Font("SansSerif", Font.PLAIN, 13));
        areaDesafio.setBackground(new Color(245, 245, 245));
        JScrollPane scrollDesafio = new JScrollPane(areaDesafio);
        scrollDesafio.setPreferredSize(new Dimension(660, 220));
        painelDesafio.add(scrollDesafio, BorderLayout.CENTER);

        // 2. Painel onde o Bruno cola a resolução
        JPanel painelSolucao = new JPanel(new BorderLayout(5, 5));
        painelSolucao.setBorder(BorderFactory.createTitledBorder(" 📝 Cole ou Digite sua Resolução / Código "));

        JTextArea areaCodigo = new JTextArea();
        areaCodigo.setFont(new Font("Consolas", Font.PLAIN, 14));
        areaCodigo.setLineWrap(true);
        areaCodigo.setWrapStyleWord(true);
        JScrollPane scrollCodigo = new JScrollPane(areaCodigo);
        painelSolucao.add(scrollCodigo, BorderLayout.CENTER);

        // 3. Botão de Envio
        JButton botaoEnviar = new JButton("🚀 Enviar Código para Avaliação da IA");
        botaoEnviar.setFont(new Font("SansSerif", Font.BOLD, 14));
        botaoEnviar.setEnabled(false); // Habilita quando a IA carregar o texto

        // Carrega o mini-desafio em segundo plano para não travar a janela
        new Thread(() -> {
            String miniDesafio = geminiService.gerarMiniDesafio(pergunta, indiceEscolhido);
            SwingUtilities.invokeLater(() -> {
                areaDesafio.setText(miniDesafio);
                botaoEnviar.setEnabled(true);
            });
        }).start();

        // Ação ao enviar o código
        botaoEnviar.addActionListener(ev -> {
            String codigo = areaCodigo.getText().trim();
            if (codigo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Digite ou cole o seu código/solução antes de enviar!");
                return;
            }

            botaoEnviar.setEnabled(false);
            botaoEnviar.setText("⏳ IA avaliando seu código...");

            new Thread(() -> {
                var avaliacao = geminiService.avaliarResolucao(areaDesafio.getText(), codigo);

                SwingUtilities.invokeLater(() -> {
                    if (avaliacao.aprovado()) {
                        JOptionPane.showMessageDialog(this,
                                "🎉 PARABÉNS! SEU CÓDIGO FOI APROVADO PELA IA!\n\n" +
                                        "Feedback: " + avaliacao.feedback() + "\n\n" +
                                        "⚔️ Dragonborn autorizado! Iniciando Skyrim...",
                                "Desafio Concluído!", JOptionPane.INFORMATION_MESSAGE);
                        if (onSucesso != null) {
                            onSucesso.run();
                        }
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "❌ A IA AVALIOU QUE AINDA PRECISA DE AJUSTES:\n\n" +
                                        avaliacao.feedback() + "\n\n" +
                                        "Ajuste seu código no campo abaixo e tente enviar novamente!",
                                "Tente Novamente", JOptionPane.WARNING_MESSAGE);
                        botaoEnviar.setEnabled(true);
                        botaoEnviar.setText("🚀 Enviar Código para Avaliação da IA");
                    }
                });
            }).start();
        });

        JPanel painelGeral = new JPanel(new BorderLayout(10, 10));
        painelGeral.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painelGeral.add(painelDesafio, BorderLayout.NORTH);
        painelGeral.add(painelSolucao, BorderLayout.CENTER);
        painelGeral.add(botaoEnviar, BorderLayout.SOUTH);

        setContentPane(painelGeral);
        revalidate();
        repaint();
    }
}