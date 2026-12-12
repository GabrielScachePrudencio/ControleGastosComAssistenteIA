package com.example.controleGastosComAssistente.model.mapper;

import com.example.controleGastosComAssistente.model.Movimentacao;
import com.example.controleGastosComAssistente.model.dto.MovimentacaoResponse;

import java.util.ArrayList;
import java.util.List;

public class MovimentacaoMapper {
    public MovimentacaoResponse toResponse(Movimentacao movimentacao){
        return new MovimentacaoResponse(
                movimentacao.getId(),
                movimentacao.getCategoria().getNome(),
                movimentacao.getTipo().name(),
                movimentacao.getDescricao(),
                movimentacao.getValor(),
                movimentacao.getDataMovimentacao()
        );
    }

    public List<MovimentacaoResponse> toResponse(List<Movimentacao> movimentacaoL){
        List<MovimentacaoResponse> lista = new ArrayList<>();

        for(Movimentacao movimentacao : movimentacaoL){
            lista.add(
                    new MovimentacaoResponse(
                            movimentacao.getId(),
                            movimentacao.getCategoria().getNome(),
                            movimentacao.getTipo().name(),
                            movimentacao.getDescricao(),
                            movimentacao.getValor(),
                            movimentacao.getDataMovimentacao())
            );
        }

        return lista;
    }
}
