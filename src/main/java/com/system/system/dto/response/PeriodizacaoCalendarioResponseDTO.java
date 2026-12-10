package com.system.system.dto.response;


import com.system.system.entity.enums.Status;

import java.time.LocalDate;
import java.util.UUID;

public record PeriodizacaoCalendarioResponseDTO(
        LocalDate data,
        UUID idTreino,
        String nomeTreino,
        Status status,
        boolean diaDescanso
) {}

