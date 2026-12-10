package com.system.system.service;

import com.system.system.dto.request.TreinoRequestDTO;
import com.system.system.dto.response.TreinoResponseDTO;

import java.util.List;
import java.util.UUID;

public interface TreinoService {

    TreinoResponseDTO buscarTreinoPorNome(String nome, UUID idUsuario);

    TreinoResponseDTO buscarTreinoPorId(UUID id);

    List<TreinoResponseDTO> listarTreinosPorUsuario(UUID idUsuario);

    TreinoResponseDTO cadastrarTreino(TreinoRequestDTO dto);

    TreinoResponseDTO atualizarTreino(UUID idTreino, TreinoRequestDTO dto);

    void excluirTreino(UUID idTreino);
}
