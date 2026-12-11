package com.system.system.service;

import com.system.system.dto.request.PeriodizacaoTreinoRequestDTO;
import com.system.system.dto.request.PeriodizacaoTreinoStatusRequestDTO;
import com.system.system.dto.response.PeriodizacaoCalendarioResponseDTO;
import com.system.system.dto.response.PeriodizacaoTreinoResponseDTO;

import java.util.List;
import java.util.UUID;

public interface PeriodizacaoTreinoService {

    List<PeriodizacaoTreinoResponseDTO> listarTreinosPorPeriodizacao(
            UUID idPeriodizacao
    );

    List<PeriodizacaoTreinoResponseDTO> listarOcorrenciasPorTreino(
            UUID idTreino
    );

    PeriodizacaoTreinoResponseDTO adicionarTreinoNaPeriodizacao(
            PeriodizacaoTreinoRequestDTO dto
    );

    PeriodizacaoTreinoResponseDTO atualizarStatus(
            UUID idPeriodizacaoTreino,
            PeriodizacaoTreinoStatusRequestDTO dto
    );

    List<PeriodizacaoCalendarioResponseDTO> gerarCalendario(
            UUID idPeriodizacao
    );
}
