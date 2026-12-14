package com.example.controleGastosComAssistente.service;

import com.example.controleGastosComAssistente.ia.FinancasTools;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final FinancasTools financasTools;

    public ChatService(ChatClient.Builder builder, FinancasTools financasTools) {
        this.financasTools = financasTools;
        this.chatClient = builder.defaultSystem("""
            Você é um assistente financeiro pessoal. Responda em português do Brasil, de forma curta.
            Hoje é {hoje}. Para qualquer valor, use SEMPRE as ferramentas; nunca invente números.
            Valores em reais (R$). Previsões são estimativas baseadas no histórico.
            """).build();
    }

    public String conversar(Long usuarioId, String mensagem) {
        return chatClient.prompt()
                .system(s -> s.param("hoje", java.time.LocalDate.now().toString()))
                .user(mensagem)
                .tools(financasTools)
                .toolContext(Map.of("usuarioId", usuarioId))
                .call()
                .content();
    }
}
