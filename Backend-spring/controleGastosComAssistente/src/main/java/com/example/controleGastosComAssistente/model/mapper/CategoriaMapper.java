package com.example.controleGastosComAssistente.model.mapper;

import com.example.controleGastosComAssistente.model.Categoria;
import com.example.controleGastosComAssistente.model.Movimentacao;
import com.example.controleGastosComAssistente.model.Usuario;
import com.example.controleGastosComAssistente.model.dto.CategoriaRequest;
import com.example.controleGastosComAssistente.model.dto.CategoriaResponse;
import com.example.controleGastosComAssistente.model.dto.MovimentacaoRequest;
import com.example.controleGastosComAssistente.model.dto.MovimentacaoResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CategoriaMapper {

    public Categoria toEntity(CategoriaRequest categoriaRequest, Usuario u){
        Categoria categoria = new Categoria();
        categoria.setUsuario(u);
        categoria.setNome(categoriaRequest.nome());
        return categoria;
    }

    // a resposta sai sempre da entidade (já salva), porque só ela tem o id
    public CategoriaResponse toResponse(Categoria categoria){
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNome()
        );
    }

    public List<CategoriaResponse> toResponse(List<Categoria> categorias) {
        return categorias.stream().map(this::toResponse).toList();
    }

}
