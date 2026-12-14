package com.example.controleGastosComAssistente.model.dto;

import com.example.controleGastosComAssistente.model.TipoMovimentacao;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimentacaoRequest(
        @NotNull Long categoriaId,
        TipoMovimentacao tipo,
        @NotBlank @Size(max = 200) String descricao,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal valor,
        @NotNull LocalDate dataMovimentacao
) {
}
