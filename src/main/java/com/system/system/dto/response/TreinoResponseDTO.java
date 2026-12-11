
package com.system.system.dto.response;

import com.system.system.entity.enums.Categoria;

import java.util.UUID;

public record TreinoResponseDTO(
        UUID idTreino,
        String nome,
        Categoria categoria,
        String cor,
        UUID idUsuario
) {}
