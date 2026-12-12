package com.example.controleGastosComAssistente.controller;

import com.example.controleGastosComAssistente.model.dto.LoginRequest;
import com.example.controleGastosComAssistente.model.dto.RegistroRequest;
import com.example.controleGastosComAssistente.model.dto.TokenResponse;
import com.example.controleGastosComAssistente.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenResponse registrar(@Valid @RequestBody RegistroRequest req){
        return authService.registrar(req);
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req){
        return authService.login(req);
    }
}
