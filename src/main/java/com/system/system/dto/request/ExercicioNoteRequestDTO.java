
package com.system.system.dto.request;

import com.system.system.entity.enums.Intensidade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ExercicioNoteRequestDTO(

        String anotacao,

        @NotNull(message = "A intensidade é obrigatória")
        Intensidade intensidade,

        @NotNull(message = "O ID da ocorrência do treino é obrigatório")
        UUID idPeriodizacaoTreino,

        @NotNull(message = "O ID do exercício no treino é obrigatório")
        UUID idExercicioTreino

) {}
