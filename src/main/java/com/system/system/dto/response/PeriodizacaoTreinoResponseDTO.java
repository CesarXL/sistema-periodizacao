package com.system.system.dto.response;

import com.system.system.entity.enums.Status;

import java.time.LocalDate;
import java.util.UUID;

public record PeriodizacaoTreinoResponseDTO(
        UUID idPeriodizacaoTreino,
        LocalDate dataTreino,
        Status status,
        UUID idPeriodizacao,
        UUID idTreino
) {}
