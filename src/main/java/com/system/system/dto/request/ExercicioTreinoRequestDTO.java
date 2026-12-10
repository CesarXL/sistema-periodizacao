
package com.system.system.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record ExercicioTreinoRequestDTO(

        @NotNull(message = "A quantidade de séries é obrigatória")
        @Positive(message = "A quantidade de séries deve ser positiva")
        Integer series,

        @NotNull(message = "A quantidade de repetições é obrigatória")
        @Positive(message = "A quantidade de repetições deve ser positiva")
        Integer repeticoes,

        @NotNull(message = "A carga é obrigatória")
        BigDecimal carga,

        @NotNull(message = "O ID do exercício é obrigatório")
        UUID idExercicio,

        @NotNull(message = "O ID do treino é obrigatório")
        UUID idTreino

) {}
