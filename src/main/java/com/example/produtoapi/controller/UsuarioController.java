package com.example.produtoapi.controller;

import com.example.produtoapi.dto.UsuarioRequestDTO;
import com.example.produtoapi.dto.UsuarioResponseDTO;
import com.example.produtoapi.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController 
@RequestMapping ("/api/auth")
public class UsuarioController {
    
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<UsuarioResponseDTO> cadastrar(@Valid @RequestBody UsuarioRequestDTO dto) {
        
        UsuarioResponseDTO usuario = usuarioService.cadastrar(dto);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(usuario);
    }
}
