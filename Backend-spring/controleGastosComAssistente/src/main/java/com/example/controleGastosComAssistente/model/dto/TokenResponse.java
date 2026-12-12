package com.example.controleGastosComAssistente.model.dto;

public record TokenResponse(
        String token,
        String nome,
        String email
) {
}
