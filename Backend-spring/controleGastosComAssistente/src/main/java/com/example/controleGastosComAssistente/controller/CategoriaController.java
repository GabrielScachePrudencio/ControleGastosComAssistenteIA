package com.example.controleGastosComAssistente.controller;


import com.example.controleGastosComAssistente.model.dto.CategoriaRequest;
import com.example.controleGastosComAssistente.model.dto.CategoriaResponse;
import com.example.controleGastosComAssistente.service.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categoria")
@RequiredArgsConstructor
public class CategoriaController {
    private final CategoriaService categoriaService;

    @GetMapping
    public List<CategoriaResponse> listarPorUsuario(
            @AuthenticationPrincipal Long usuarioId
    ){
        return categoriaService.listar(usuarioId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse adicionar(
            @AuthenticationPrincipal Long usuarioId,
            @RequestBody @Valid CategoriaRequest request
            ){
        return categoriaService.adicionar(usuarioId, request);
    }

}
