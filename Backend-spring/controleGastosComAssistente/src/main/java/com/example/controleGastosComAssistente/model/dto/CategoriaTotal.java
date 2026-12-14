package com.example.controleGastosComAssistente.model.dto;

import java.math.BigDecimal;

public record CategoriaTotal(
        String categoria, BigDecimal total
) {
}
