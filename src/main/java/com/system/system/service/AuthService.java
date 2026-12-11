package com.system.system.service;

import com.system.system.dto.request.LoginRequestDTO;
import com.system.system.dto.response.LoginResponseDTO;
import com.system.system.entity.Usuario;
import com.system.system.repository.UsuarioRepository;
import com.system.system.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO dto) {

        String email = dto.email().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        dto.senha()
                )
        );

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuário não encontrado!")
                );

        String token = jwtService.gerarToken(usuario);

        return new LoginResponseDTO(token, "Bearer");
    }
}
