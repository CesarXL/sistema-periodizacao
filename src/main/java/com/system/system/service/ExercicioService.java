package com.system.system.service;

import com.system.system.dto.request.ExercicioRequestDTO;
import com.system.system.dto.response.ExercicioResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ExercicioService {

    List<ExercicioResponseDTO> listarExercicios();

    ExercicioResponseDTO buscarExercicioGlobalPorNome(String nome);

    ExercicioResponseDTO buscarExercicioUsuarioPorNome(String nome);

    ExercicioResponseDTO buscarExercicioPorId(UUID idExercicio);

    ExercicioResponseDTO cadastrarExercicio(ExercicioRequestDTO dto);

    ExercicioResponseDTO atualizarExercicio(UUID idExercicio, ExercicioRequestDTO dto);

    void excluirExercicio(UUID idExercicio);
}
