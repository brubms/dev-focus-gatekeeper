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
public class QuizService {

    private final ObjectMapper objectMapper;
    private final GeminiService geminiService; // 🤖 Injetamos o Gemini aqui!
    private List<Pergunta> perguntas = new ArrayList<>();

    @PostConstruct
    public void carregarPerguntas() {
        try {
            InputStream is = getClass().getResourceAsStream("/perguntas.json");
            this.perguntas = objectMapper.readValue(is, new TypeReference<List<Pergunta>>() {});
            System.out.println(perguntas.size() + " perguntas locais carregadas para fallback");
        } catch (Exception e) {
            System.err.println("Erro ao carregar perguntas locais: " + e.getMessage());
        }
    }

    public Pergunta sortearPergunta(String tema) {
        // 1. Tenta gerar uma pergunta inédita com a IA do Google:
        try {
            System.out.println("🤖 Pedindo pergunta inédita ao Gemini sobre: " + tema + "...");
            Pergunta perguntaIa = geminiService.gerarPergunta(tema);
            if (perguntaIa != null && perguntaIa.getOpcoes() != null && perguntaIa.getOpcoes().size() >= 2) {
                System.out.println("✨ Pergunta gerada com sucesso pela IA!");
                return perguntaIa;
            }
        } catch (Exception e) {
            System.err.println("⚠️ Falha ao buscar na IA, usando fallback local: " + e.getMessage());
        }

        // 2. Fallback resiliente: se a internet cair, usa a lista local:
        List<Pergunta> filtradas = perguntas.stream()
                .filter(p -> p.getTema().equalsIgnoreCase(tema))
                .toList();
        List<Pergunta> listaSorteio = filtradas.isEmpty() ? perguntas : filtradas;
        int indice = new Random().nextInt(listaSorteio.size());
        return listaSorteio.get(indice);
    }
}