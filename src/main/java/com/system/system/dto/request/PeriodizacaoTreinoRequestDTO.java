
package com.system.system.dto.request;

import com.system.system.entity.enums.Status;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record PeriodizacaoTreinoRequestDTO(

        @NotNull(message = "A data do treino é obrigatória")
        LocalDate dataTreino,

        @NotNull(message = "O ID da periodização é obrigatório")
        UUID idPeriodizacao,

        @NotNull(message = "O ID do treino é obrigatório")
        UUID idTreino

) {}
