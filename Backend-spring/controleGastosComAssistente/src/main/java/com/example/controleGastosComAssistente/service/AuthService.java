package com.example.controleGastosComAssistente.service;

import com.example.controleGastosComAssistente.model.Usuario;
import com.example.controleGastosComAssistente.model.dto.LoginRequest;
import com.example.controleGastosComAssistente.model.dto.RegistroRequest;
import com.example.controleGastosComAssistente.model.dto.TokenResponse;
import com.example.controleGastosComAssistente.repository.UsuarioRepository;
import com.example.controleGastosComAssistente.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public TokenResponse registrar(RegistroRequest req) {
        String email = req.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        Usuario u = new Usuario();
        u.setNome(req.nome().trim());
        u.setEmail(email);
        u.setSenhaHash(passwordEncoder.encode(req.senha()));
        usuarioRepository.save(u);
        return new TokenResponse(jwtService.gerar(u), u.getNome(), u.getEmail());
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest req) {
        Usuario u = usuarioRepository.findByEmail(req.email().trim().toLowerCase())
                .filter(x -> passwordEncoder.matches(req.senha(), x.getSenhaHash()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos"));
        return new TokenResponse(jwtService.gerar(u), u.getNome(), u.getEmail());
    }
}