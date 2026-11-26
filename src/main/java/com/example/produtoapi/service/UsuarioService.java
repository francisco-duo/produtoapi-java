package com.example.produtoapi.service;

import com.example.produtoapi.dto.UsuarioRequestDTO;
import com.example.produtoapi.dto.UsuarioResponseDTO;
import com.example.produtoapi.exception.ConflitoException;
import com.example.produtoapi.model.Role;
import com.example.produtoapi.model.Usuario;
import com.example.produtoapi.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {
    
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
        UsuarioRepository usuarioRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new ConflitoException("Email já cadastrado");
        }

        String senhaHash = passwordEncoder.encode(dto.senha());

        Usuario usuario = new Usuario(
            dto.nome(),
            dto.email(),
            senhaHash,
            Role.USER
        );

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        return converterParaDTO(usuarioSalvo);
    }

    private UsuarioResponseDTO converterParaDTO(Usuario usuario) {

        return new UsuarioResponseDTO(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getRole(),
            usuario.isAtivo()
        );
    }

}
