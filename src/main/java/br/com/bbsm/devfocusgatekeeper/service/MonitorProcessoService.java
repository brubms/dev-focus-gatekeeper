package br.com.bbsm.devfocusgatekeeper.service;

import org.springframework.stereotype.Service;

@Service
public class MonitorProcessoService {

    public boolean isProcessoEmExecucao(String nomeExecutavel){
        return ProcessHandle.allProcesses()
                .anyMatch(processo -> processo.info().command()
                        .orElse("")
                        .toLowerCase()
                        .endsWith(nomeExecutavel.toLowerCase()));
    }
    public void encerrarProcesso(String nomeExecutavel){
        try {
            new ProcessBuilder("taskkill","/F","/IM",nomeExecutavel).start();
            System.out.println("Processo " + nomeExecutavel + " encerrado.");
        }catch (Exception e){
            System.err.println("Erro ao tetnar encerrar o proceso " + e.getMessage());
        }

    }
}
