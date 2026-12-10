package com.system.system.service;

import com.system.system.dto.request.ExercicioRequestDTO;
import com.system.system.dto.response.ExercicioResponseDTO;
import com.system.system.entity.Exercicio;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface ExercicioService {

    List<ExercicioResponseDTO> listarExercicios(UUID idUsuario);

    ExercicioResponseDTO buscarExercicioGlobalPorNome(String nome);

    ExercicioResponseDTO buscarExercicioUsuarioPorNome(String nome, UUID idUsuario);

    ExercicioResponseDTO buscarExercicioPorId(UUID idExercicio);

    ExercicioResponseDTO cadastrarExercicio(ExercicioRequestDTO dto);

    ExercicioResponseDTO atualizarExercicio(UUID idExercicio, ExercicioRequestDTO dto);

    void excluirExercicio(UUID idExercicio);
}
