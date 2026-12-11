package com.system.system.dto;

import com.system.system.entity.enums.Intensidade;
import jakarta.validation.constraints.NotNull;

public record ExercicioNoteUpdateDTO(
        String anotacao,

        @NotNull(message = "A intensidade é obrigatória")
        Intensidade intensidade

) {
}
