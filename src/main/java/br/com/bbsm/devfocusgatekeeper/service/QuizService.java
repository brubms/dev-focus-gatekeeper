package br.com.bbsm.devfocusgatekeeper.service;

import br.com.bbsm.devfocusgatekeeper.model.Pergunta;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class QuizService{

    private List<Pergunta> perguntas = new ArrayList<>();


    public QuizService(){

    }

    public Pergunta sortearPergunta(){
        new Random().nextInt(perguntas.size());
    }
}
