package com.system.system.security;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UsuarioAutenticadoService {

    public UUID getIdUsuarioAutenticado() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                !(authentication.getPrincipal() instanceof UsuarioUserDetails usuarioDetails)) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Usuário não autenticado!"
            );
        }

        return usuarioDetails.getIdUsuario();
    }
}
