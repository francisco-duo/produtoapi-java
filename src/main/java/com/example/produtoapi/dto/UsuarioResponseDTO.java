package com.example.produtoapi.dto;

import com.example.produtoapi.model.Role;

public record UsuarioResponseDTO(
    Long id,
    String nome,
    String email,
    Role role,
    boolean ativo
) {}
