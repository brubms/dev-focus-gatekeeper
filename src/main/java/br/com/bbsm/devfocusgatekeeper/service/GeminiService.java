package br.com.bbsm.devfocusgatekeeper.service;

import br.com.bbsm.devfocusgatekeeper.model.AvaliacaoResposta;
import br.com.bbsm.devfocusgatekeeper.model.Pergunta;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GeminiService {

    private final ObjectMapper objectMapper;

    @Value("${gemini.api-key}")
    private String apiKey;

    private final String MODELO = "gemini-3.5-flash-lite";
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    // 1. Gera pergunta inédita em formato JSON
    public Pergunta gerarPergunta(String tema) {
        String prompt = """
            Você é um tutor sênior de Java e Spring Boot.
            Gere uma pergunta de múltipla escolha desafiadora e realista sobre o tema: %s.
            A pergunta deve ter exatamente 4 opções de resposta.
            Retorne OBRIGATORIAMENTE um JSON puro com esta estrutura:
            {
              "tema": "%s",
              "enunciado": "Texto da pergunta aqui...",
              "opcoes": ["Opção A", "Opção B", "Opção C", "Opção D"],
              "indiceRespostaCorreta": 0,
              "explicacao": "Explicação detalhada do porquê a correta está certa e as outras erradas."
            }
            """.formatted(tema, tema);

        try {
            String respostaJson = chamarGemini(prompt, true);
            return objectMapper.readValue(respostaJson, Pergunta.class);
        } catch (Exception e) {
            System.err.println("Erro ao gerar pergunta com Gemini: " + e.getMessage());
            return null;
        }
    }

    // 2. Explica o erro e cria um mini-desafio prático de código
    public String gerarMiniDesafio(Pergunta pergunta, int indiceEscolhido) {
        String opcaoEscolhida = pergunta.getOpcoes().get(indiceEscolhido);
        String opcaoCorreta = pergunta.getOpcoes().get(pergunta.getIndiceRespostaCorreta());

        String prompt = """
            Você é um tutor sênior e didático de Java e Spring Boot.
            O aluno errou a seguinte questão técnica:
            - Tema: %s
            - Enunciado: %s
            - Opção que o aluno escolheu (INCORRETA): %s
            - Opção CORRETA: %s
            - Explicação técnica: %s

            Escreva uma resposta didática em texto simples formatado contendo:
            1. [💡 ONDE VOCÊ ERROU]: Explicação cirúrgica e amigável do erro dele.
            2. [🛠️ SEU MINI-DESAFIO]: Um pequeno desafio prático de código (um método, anotação ou classe curta) para o aluno implementar e fixar.
            Diga o que ele precisa escrever e colar na janela para você avaliar.
            """.formatted(pergunta.getTema(), pergunta.getEnunciado(), opcaoEscolhida, opcaoCorreta, pergunta.getExplicacao());

        try {
            return chamarGemini(prompt, false);
        } catch (Exception e) {
            System.err.println("Erro ao gerar mini desafio: " + e.getMessage());
            return "Explicação: " + pergunta.getExplicacao() + "\n\nMini-Desafio: Escreva um código demonstrando o uso correto desse conceito e cole abaixo.";
        }
    }

    // 3. Avalia o código submetido pelo aluno
    public AvaliacaoResposta avaliarResolucao(String miniDesafio, String codigoDoAluno) {
        String prompt = """
            Você é um avaliador técnico de código Java e Spring Boot.
            O desafio proposto foi:
            %s

            O aluno submeteu a seguinte resolução:
            %s

            Avalie se o código do aluno resolve o desafio ou demonstra o entendimento correto do conceito.
            Retorne OBRIGATORIAMENTE um JSON puro no formato:
            {
              "aprovado": true,
              "feedback": "Feedback encorajador e técnico explicando o resultado."
            }
            """.formatted(miniDesafio, codigoDoAluno);

        try {
            String json = chamarGemini(prompt, true);
            return objectMapper.readValue(json, AvaliacaoResposta.class);
        } catch (Exception e) {
            System.err.println("Erro ao avaliar código com Gemini: " + e.getMessage());
            return new AvaliacaoResposta(false, "Erro ao conectar com a IA: " + e.getMessage());
        }
    }

    // Comunicação HTTP nativa com a API do Google Gemini
    private String chamarGemini(String prompt, boolean jsonMode) throws Exception {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/" + MODELO + ":generateContent?key=" + apiKey;

        Map<String, Object> payload;
        if (jsonMode) {
            payload = Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                    "generationConfig", Map.of("responseMimeType", "application/json")
            );
        } else {
            payload = Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
            );
        }

        String requestBody = objectMapper.writeValueAsString(payload);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(15))
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Gemini API status " + response.statusCode() + ": " + response.body());
        }

        JsonNode root = objectMapper.readTree(response.body());
        return root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
    }
}