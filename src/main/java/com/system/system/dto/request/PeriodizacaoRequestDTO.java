
package com.system.system.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record PeriodizacaoRequestDTO(

        @NotBlank(message = "O nome da periodização é obrigatório")
        String nome,

        String descricao,

        @NotNull(message = "A data de início é obrigatória")
        LocalDate dataInicio,

        @NotNull(message = "A data de término é obrigatória")
        LocalDate dataFim,

        @NotNull(message = "O ID do usuário é obrigatório")
        UUID idUsuario

) {}
