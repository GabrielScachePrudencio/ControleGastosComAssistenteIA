package com.example.controleGastosComAssistente.controller;

import com.example.controleGastosComAssistente.model.dto.ChatRequest;
import com.example.controleGastosComAssistente.model.dto.ChatResponse;
import com.example.controleGastosComAssistente.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ChatResponse conversar(@AuthenticationPrincipal Long usuarioId, @RequestBody ChatRequest request) {
        return new ChatResponse(chatService.conversar(usuarioId, request.mensagem()));
    }
}