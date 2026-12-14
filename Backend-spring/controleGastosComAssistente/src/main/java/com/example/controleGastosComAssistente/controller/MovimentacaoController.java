package com.example.controleGastosComAssistente.controller;


import com.example.controleGastosComAssistente.model.TipoMovimentacao;
import com.example.controleGastosComAssistente.model.dto.MovimentacaoRequest;
import com.example.controleGastosComAssistente.model.dto.MovimentacaoResponse;
import com.example.controleGastosComAssistente.service.MovimentacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movimentacoes")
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovimentacaoResponse adicionar(
            @AuthenticationPrincipal Long usuarioId,
            @RequestBody @Valid MovimentacaoRequest request) {
        return movimentacaoService.adicionar(usuarioId, request);
    }

}
