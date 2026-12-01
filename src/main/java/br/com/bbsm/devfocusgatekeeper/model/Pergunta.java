package br.com.bbsm.devfocusgatekeeper.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Pergunta {

    private String tema;
    private String enunciado;
    private List<String> opcoes;
    private int indiceRespostaCorreta;
    private String explicacao;

    public boolean isRespostaCorreta(int indiceEscolhido){
        return this.indiceRespostaCorreta == indiceEscolhido;
    }

}
