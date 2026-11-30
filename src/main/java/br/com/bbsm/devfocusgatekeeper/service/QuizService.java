package br.com.bbsm.devfocusgatekeeper.service;

import br.com.bbsm.devfocusgatekeeper.model.Pergunta;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@RequiredArgsConstructor
@Service
public class QuizService{
    private final ObjectMapper objectMapper;
    private List<Pergunta> perguntas = new ArrayList<>();


    @PostConstruct
    public void carregarPerguntas(){
        try{
            InputStream is = getClass().getResourceAsStream("/perguntas.json");
            this.perguntas = objectMapper.readValue(is, new TypeReference<List<Pergunta>>() {});
            System.out.println(perguntas.size() + " perguntas carregadas com sucesso");
        }catch (Exception e){
            System.err.println("Erro ao carregar perguntas: " + e.getMessage());
        }
    }


    public Pergunta sortearPergunta(String tema){
        List<Pergunta> filtradas = perguntas.stream()
                .filter(p -> p.getTema().equalsIgnoreCase(tema))
                .toList();
        List<Pergunta> listaSorteio = filtradas.isEmpty() ? perguntas : filtradas;

        int indice = new Random().nextInt(listaSorteio.size());

        return  listaSorteio.get(indice);
    }
}
