package com.system.system.dto.response;

import java.util.UUID;

public record UsuarioResponseDTO(
        UUID idUsuario,
        String nome,
        String email
) {}
