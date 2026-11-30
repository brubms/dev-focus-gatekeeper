package br.com.bbsm.devfocusgatekeeper.gui;

import br.com.bbsm.devfocusgatekeeper.model.Pergunta;
import br.com.bbsm.devfocusgatekeeper.service.MonitorProcessoService;

import javax.swing.*;
import java.awt.*;

public class JanelaDesafio extends JFrame {

    public JanelaDesafio(Pergunta pergunta, MonitorProcessoService monitorProcessoService, String processoAlvo, Runnable onSucesso) {

        setTitle(" F O C O");
        setSize(600, 450);
        setLocationRelativeTo(null);

        setAlwaysOnTop(true);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout());
        JLabel cabecalho = new JLabel("[DESAFIO DO TEMA: " + pergunta.getTema() + "]");
        JLabel enunciado = new JLabel("<html><body style='width: 450px'>" + pergunta.getEnunciado() + "</body></html>");

        JPanel painelTexto = new JPanel(new BorderLayout(10, 10));
        painelTexto.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        painelTexto.add(cabecalho, BorderLayout.NORTH);
        painelTexto.add(enunciado, BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel(new GridLayout(4,1,8,8));
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(10,15,15,15));

        for(int i = 0; i< pergunta.getOpcoes().size(); i++){
            int indice = i;
            String textoOpcao = pergunta.getOpcoes().get(i);
            JButton botao = new JButton(textoOpcao);

            botao.addActionListener(e -> {
                if(pergunta.isRespostaCorreta(indice)){
                    JOptionPane.showMessageDialog(this, "Parabéns! Resposta Correta! Bom jogo");
                    if(onSucesso != null){
                        onSucesso.run();
                    }
                    dispose();
                }else{
                    JOptionPane.showMessageDialog(this, "Resposta incorreta!");
                    monitorProcessoService.encerrarProcesso(processoAlvo);
                    dispose();
                }
            });
            painelBotoes.add(botao);
        }

        setLayout( new BorderLayout());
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
}
