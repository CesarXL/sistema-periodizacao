package com.system.system.service;

import com.system.system.dto.request.PeriodizacaoRequestDTO;
import com.system.system.dto.response.PeriodizacaoResponseDTO;
import com.system.system.dto.response.PeriodizacaoTreinoResponseDTO;
import com.system.system.entity.Periodizacao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PeriodizacaoService {
    Optional<PeriodizacaoResponseDTO> buscarPeriodizacaoPorNome(String nome, UUID idUsuario);

    Optional<PeriodizacaoResponseDTO> buscarPeriodizacaoPorId(UUID idPeriodizacao);

    List<PeriodizacaoResponseDTO> listarPeriodizacoesPorUsuario(UUID idUsuario);

    PeriodizacaoResponseDTO cadastrarPeriodizacao(
            PeriodizacaoRequestDTO dto);

    PeriodizacaoResponseDTO atualizarPeriodizacao(
            UUID idPeriodizacao,
            PeriodizacaoRequestDTO dto);

    void excluirPeriodizacao(UUID idPeriodizacao);
}
