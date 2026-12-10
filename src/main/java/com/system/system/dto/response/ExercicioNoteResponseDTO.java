package com.system.system.dto.response;

import com.system.system.entity.enums.Intensidade;

import java.util.UUID;

public record ExercicioNoteResponseDTO(
        UUID idNote,
        String anotacao,
        Intensidade intensidade,
        UUID idPeriodizacaoTreino,
        UUID idExercicioTreino
) {}
