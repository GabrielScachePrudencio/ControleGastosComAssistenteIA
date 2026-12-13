package com.example.controleGastosComAssistente.model.dto;

import com.example.controleGastosComAssistente.model.TipoMovimentacao;
import jakarta.validation.constraints.NotBlank;

public record MovimentacaoRequestBusca(
        @NotBlank Long usuario_id,
        Long categoria_id,
        TipoMovimentacao tipoMovimentacao
) {
}
