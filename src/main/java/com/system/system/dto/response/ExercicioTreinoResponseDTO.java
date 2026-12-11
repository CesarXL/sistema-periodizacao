package com.system.system.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record ExercicioTreinoResponseDTO(
        UUID idExercicioTreino,
        Integer series,
        Integer repeticoes,
        BigDecimal carga,
        UUID idExercicio,
        UUID idTreino
) {}
