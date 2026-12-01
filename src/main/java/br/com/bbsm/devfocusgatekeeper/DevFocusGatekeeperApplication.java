package br.com.bbsm.devfocusgatekeeper;

import br.com.bbsm.devfocusgatekeeper.gui.JanelaDesafio;
import br.com.bbsm.devfocusgatekeeper.model.Pergunta;
import br.com.bbsm.devfocusgatekeeper.service.MonitorProcessoService;
import br.com.bbsm.devfocusgatekeeper.service.QuizService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class DevFocusGatekeeperApplication {

    public static void main(String[] args) {

        new org.springframework.boot.builder.SpringApplicationBuilder(DevFocusGatekeeperApplication.class)
                .headless(false) // <--- DESTRAVA A TELA DO JAVA SWING!
                .run(args);


    }



}
