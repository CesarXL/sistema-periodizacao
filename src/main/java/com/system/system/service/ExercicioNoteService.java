package com.system.system.service;

import com.system.system.dto.ExercicioNoteUpdateDTO;
import com.system.system.dto.request.ExercicioNoteRequestDTO;
import com.system.system.dto.response.ExercicioNoteResponseDTO;
import com.system.system.entity.ExercicioNote;

import java.util.List;
import java.util.UUID;

public interface ExercicioNoteService {

    ExercicioNoteResponseDTO criarAnotacao(ExercicioNoteRequestDTO dto);

    List<ExercicioNoteResponseDTO> listarAnotacoesPorTreino(UUID idPeriodizacaoTreino);

    ExercicioNoteResponseDTO atualizarAnotacao(UUID idNote, ExercicioNoteUpdateDTO dto);

    void excluirAnotacao(UUID idNote);
}

