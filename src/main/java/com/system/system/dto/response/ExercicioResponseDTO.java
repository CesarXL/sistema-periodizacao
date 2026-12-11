package com.system.system.dto.response;

import java.util.UUID;

public record ExercicioResponseDTO(
        UUID idExercicio,
        String nome,
        String descricao,
        UUID idUsuario
) {}
