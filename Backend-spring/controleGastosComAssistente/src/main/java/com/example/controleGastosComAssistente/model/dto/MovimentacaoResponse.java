package com.example.controleGastosComAssistente.model.dto;

import com.example.controleGastosComAssistente.model.Movimentacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public record MovimentacaoResponse(
        Long movimentaca_id,
        String categoria_nome,
        String tipoMovimentacao,
        String descricao,
        BigDecimal valor,
        LocalDate dataMovimentacao
) {

}
