package com.example.controleGastosComAssistente.service;

import com.example.controleGastosComAssistente.model.Movimentacao;
import com.example.controleGastosComAssistente.model.TipoMovimentacao;
import com.example.controleGastosComAssistente.model.dto.MovimentacaoRequest;
import com.example.controleGastosComAssistente.model.dto.MovimentacaoResponse;
import com.example.controleGastosComAssistente.model.mapper.MovimentacaoMapper;
import com.example.controleGastosComAssistente.repository.MovimentacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovimentacaoService {
    private final MovimentacaoRepository movimentacaoRepository;
    private final MovimentacaoMapper movimentacaoMapper;

    @Transactional(readOnly = true)
    public List<MovimentacaoResponse> listar(Long usuarioId, Long categoriaId, TipoMovimentacao tipo) {
        List<Movimentacao> lista = movimentacaoRepository.filtrar(usuarioId, categoriaId, tipo);
        return movimentacaoMapper.toResponse(lista);
    }
}
