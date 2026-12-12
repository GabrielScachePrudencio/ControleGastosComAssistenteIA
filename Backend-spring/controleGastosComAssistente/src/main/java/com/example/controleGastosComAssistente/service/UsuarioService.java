package com.example.controleGastosComAssistente.service;

import com.example.controleGastosComAssistente.model.Usuario;
import com.example.controleGastosComAssistente.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;


}
