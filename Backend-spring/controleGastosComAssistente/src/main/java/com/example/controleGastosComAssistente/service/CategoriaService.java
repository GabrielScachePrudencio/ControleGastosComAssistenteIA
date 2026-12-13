package com.example.controleGastosComAssistente.service;

import com.example.controleGastosComAssistente.model.Categoria;
import com.example.controleGastosComAssistente.model.Usuario;
import com.example.controleGastosComAssistente.model.dto.CategoriaRequest;
import com.example.controleGastosComAssistente.model.dto.CategoriaResponse;
import com.example.controleGastosComAssistente.model.mapper.CategoriaMapper;
import com.example.controleGastosComAssistente.repository.CategoriaRepository;
import com.example.controleGastosComAssistente.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RequiredArgsConstructor
@Service
public class CategoriaService {
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaMapper categoriaMapper;

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar(Long usuarioId){
        List<Categoria> listaCategoria = categoriaRepository.findByUsuarioId(usuarioId);
        return categoriaMapper.toResponse(listaCategoria);
    }


    @Transactional
    public CategoriaResponse adicionar(Long usuario_id, CategoriaRequest categoriaRequest){
        Usuario u = usuarioRepository.getReferenceById(usuario_id);
        Categoria categoria = categoriaRepository.save(categoriaMapper.toEntity(categoriaRequest, u));
        return categoriaMapper.toResponse(categoria);
    }


}
