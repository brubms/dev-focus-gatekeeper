package br.com.bbsm.devfocusgatekeeper;

import br.com.bbsm.devfocusgatekeeper.service.MonitorProcessoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DevFocusGatekeeperApplication {

    public static void main(String[] args) {

        SpringApplication.run(DevFocusGatekeeperApplication.class, args);


    }

    @Bean
    public CommandLineRunner runner (MonitorProcessoService monitorService){
        return  args -> {
            System.out.println("\n--- Bloqueio ativado ");
            String  alvo = "notepad.exe";
            if(monitorService.isProcessoEmExecucao(alvo)){
                System.out.println("Processo " + alvo + " em execucao");
                monitorService.encerrarProcesso(alvo);
            }else{
                System.out.println("Proceso " + alvo + " nao em execucao");
            }
        };
    }

}
