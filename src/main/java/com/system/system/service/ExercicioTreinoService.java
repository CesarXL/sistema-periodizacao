package com.system.system.service;

import com.system.system.dto.request.ExercicioRequestDTO;
import com.system.system.dto.request.ExercicioTreinoRequestDTO;
import com.system.system.dto.response.ExercicioTreinoResponseDTO;
import com.system.system.entity.ExercicioTreino;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ExercicioTreinoService {

    List<ExercicioTreinoResponseDTO> listarExerciciosPorTreino(UUID idTreino);

    ExercicioTreinoResponseDTO adicionarExercicio(ExercicioTreinoRequestDTO dto);

    ExercicioTreinoResponseDTO alterarExercicio(
            UUID idExercicioTreino,
            ExercicioTreinoRequestDTO dto
    );

    void removerExercicio(
            UUID idExercicioTreino);
}
