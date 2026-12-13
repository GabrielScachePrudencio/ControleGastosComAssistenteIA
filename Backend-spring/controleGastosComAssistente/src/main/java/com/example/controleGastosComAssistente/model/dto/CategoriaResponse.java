package com.example.controleGastosComAssistente.model.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record CategoriaResponse (
        Long id,
        @NotBlank String nome
){
}
