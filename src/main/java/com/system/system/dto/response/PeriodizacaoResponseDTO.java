package com.system.system.dto.response;

import java.time.LocalDate;
import java.util.UUID;

public record PeriodizacaoResponseDTO(
        UUID idPeriodizacao,
        String nome,
        String descricao,
        LocalDate dataInicio,
        LocalDate dataFim,
        UUID idUsuario
) {}
