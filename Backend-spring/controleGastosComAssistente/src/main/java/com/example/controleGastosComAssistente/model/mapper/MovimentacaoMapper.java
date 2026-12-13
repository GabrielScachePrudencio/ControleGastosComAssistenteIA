package com.example.controleGastosComAssistente.model.mapper;

import com.example.controleGastosComAssistente.model.Categoria;
import com.example.controleGastosComAssistente.model.Movimentacao;
import com.example.controleGastosComAssistente.model.Usuario;
import com.example.controleGastosComAssistente.model.dto.MovimentacaoRequest;
import com.example.controleGastosComAssistente.model.dto.MovimentacaoResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MovimentacaoMapper {

    public MovimentacaoResponse toResponse(Movimentacao movimentacao) {
        return new MovimentacaoResponse(
                movimentacao.getId(),
                movimentacao.getCategoria().getNome(),
                movimentacao.getTipo().name(),
                movimentacao.getDescricao(),
                movimentacao.getValor(),
                movimentacao.getDataMovimentacao()
        );
    }

    public List<MovimentacaoResponse> toResponse(List<Movimentacao> movimentacoes) {
        return movimentacoes.stream().map(this::toResponse).toList();
    }

    public Movimentacao toEntity(MovimentacaoRequest request, Categoria categoria, Usuario usuario) {
        Movimentacao movimentacao = new Movimentacao();
        movimentacao.setUsuario(usuario);
        movimentacao.setCategoria(categoria);
        if (request.tipo() != null) {
            movimentacao.setTipo(request.tipo()); // se não vier, mantém o padrão DESPESA
        }
        movimentacao.setDescricao(request.descricao());
        movimentacao.setValor(request.valor());
        movimentacao.setDataMovimentacao(request.dataMovimentacao());
        return movimentacao;
    }
}
