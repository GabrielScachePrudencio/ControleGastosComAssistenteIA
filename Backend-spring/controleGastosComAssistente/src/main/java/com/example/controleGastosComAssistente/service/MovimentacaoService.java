package com.example.controleGastosComAssistente.service;

import com.example.controleGastosComAssistente.model.Categoria;
import com.example.controleGastosComAssistente.model.Movimentacao;
import com.example.controleGastosComAssistente.model.TipoMovimentacao;
import com.example.controleGastosComAssistente.model.Usuario;
import com.example.controleGastosComAssistente.model.dto.MovimentacaoRequest;
import com.example.controleGastosComAssistente.model.dto.MovimentacaoResponse;
import com.example.controleGastosComAssistente.model.mapper.MovimentacaoMapper;
import com.example.controleGastosComAssistente.repository.CategoriaRepository;
import com.example.controleGastosComAssistente.repository.MovimentacaoRepository;
import com.example.controleGastosComAssistente.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MovimentacaoService {
    private final MovimentacaoRepository movimentacaoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovimentacaoMapper movimentacaoMapper;

    @Transactional(readOnly = true)
    public List<MovimentacaoResponse> listar(Long usuarioId, Long categoriaId, TipoMovimentacao tipo) {
        List<Movimentacao> lista = movimentacaoRepository.filtrar(usuarioId, categoriaId, tipo);
        return movimentacaoMapper.toResponse(lista);
    }

    @Transactional
    public MovimentacaoResponse adicionar(Long usuarioId, MovimentacaoRequest request) {
        // a categoria precisa existir E pertencer ao usuário logado
        Categoria categoria = categoriaRepository.findByIdAndUsuarioId(request.categoriaId(), usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada"));

        // referência pelo id, sem SELECT: só precisamos da FK
        Usuario usuario = usuarioRepository.getReferenceById(usuarioId);

        Movimentacao salva = movimentacaoRepository.save(
                movimentacaoMapper.toEntity(request, categoria, usuario));

        return movimentacaoMapper.toResponse(salva);
    }
}
