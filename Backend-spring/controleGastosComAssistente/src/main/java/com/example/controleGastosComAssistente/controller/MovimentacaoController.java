package com.example.controleGastosComAssistente.controller;


import com.example.controleGastosComAssistente.model.TipoMovimentacao;
import com.example.controleGastosComAssistente.model.dto.MovimentacaoResponse;
import com.example.controleGastosComAssistente.service.MovimentacaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/movitacoes")
@RequiredArgsConstructor
public class MovimentacaoController {
    private final MovimentacaoService movimentacaoService;

    @GetMapping
    public List<MovimentacaoResponse> listar(
            @AuthenticationPrincipal Long usuarioId,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) TipoMovimentacao tipo) {
            return movimentacaoService.listar(usuarioId, categoriaId, tipo);
    }

}
