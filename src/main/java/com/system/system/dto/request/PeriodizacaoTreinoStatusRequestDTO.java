package com.system.system.dto.request;

import com.system.system.entity.enums.Status;
import jakarta.validation.constraints.NotNull;

public record PeriodizacaoTreinoStatusRequestDTO(

        @NotNull(message = "O status é obrigatório")
        Status status
) {
}
