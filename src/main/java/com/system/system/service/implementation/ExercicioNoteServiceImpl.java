package com.system.system.service.implementation;

import com.system.system.dto.ExercicioNoteUpdateDTO;
import com.system.system.dto.request.ExercicioNoteRequestDTO;
import com.system.system.dto.response.ExercicioNoteResponseDTO;
import com.system.system.entity.ExercicioNote;
import com.system.system.entity.ExercicioTreino;
import com.system.system.entity.PeriodizacaoTreino;
import com.system.system.exception.ResourceAlreadyExistsException;
import com.system.system.exception.ResourceNotFoundException;
import com.system.system.repository.ExercicioNoteRepository;
import com.system.system.repository.ExercicioTreinoRepository;
import com.system.system.repository.PeriodizacaoTreinoRepository;
import com.system.system.service.ExercicioNoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExercicioNoteServiceImpl implements ExercicioNoteService {

    private final ExercicioNoteRepository exercicioNoteRepository;
    private final PeriodizacaoTreinoRepository periodizacaoTreinoRepository;
    private final ExercicioTreinoRepository exercicioTreinoRepository;

    @Override
    public ExercicioNoteResponseDTO criarAnotacao(ExercicioNoteRequestDTO dto) {

        PeriodizacaoTreino periodizacaoTreino = periodizacaoTreinoRepository
                .findById(dto.idPeriodizacaoTreino())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ocorrência do treino não encontrada!"
                        ));

        ExercicioTreino exercicioTreino = exercicioTreinoRepository
                .findById(dto.idExercicioTreino())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Exercício do treino não encontrado!"
                        ));

        if (!exercicioTreino.getTreino().getIdTreino()
                .equals(periodizacaoTreino.getTreino().getIdTreino())) {

            throw new IllegalArgumentException(
                    "O exercício não pertence ao treino desta ocorrência!"
            );
        }

        boolean anotacaoExistente = exercicioNoteRepository
                .existsByPeriodizacaoTreino_IdPeriodizacaoTreinoAndExercicioTreino_IdExercicioTreino(
                        dto.idPeriodizacaoTreino(),
                        dto.idExercicioTreino()
                );

        if (anotacaoExistente) {
            throw new ResourceAlreadyExistsException(
                    "Já existe uma anotação para este exercício!"
            );        }

        ExercicioNote note = new ExercicioNote();
        note.setAnotacao(dto.anotacao());
        note.setIntensidade(dto.intensidade());
        note.setPeriodizacaoTreino(periodizacaoTreino);
        note.setExercicioTreino(exercicioTreino);

        ExercicioNote salvo = exercicioNoteRepository.save(note);

        return new ExercicioNoteResponseDTO(
                salvo.getIdNote(),
                salvo.getAnotacao(),
                salvo.getIntensidade(),
                salvo.getPeriodizacaoTreino().getIdPeriodizacaoTreino(),
                salvo.getExercicioTreino().getIdExercicioTreino()
        );
    }

    @Override
    public List<ExercicioNoteResponseDTO> listarAnotacoesPorTreino(UUID idPeriodizacaoTreino) {

        if (!periodizacaoTreinoRepository.existsById(idPeriodizacaoTreino)) {
            throw new ResourceNotFoundException(
                    "Ocorrência do treino não encontrada!"
            );
        }

        return exercicioNoteRepository
                .findByPeriodizacaoTreino_IdPeriodizacaoTreino(idPeriodizacaoTreino)
                .stream()
                .map(note -> new ExercicioNoteResponseDTO(
                        note.getIdNote(),
                        note.getAnotacao(),
                        note.getIntensidade(),
                        note.getPeriodizacaoTreino().getIdPeriodizacaoTreino(),
                        note.getExercicioTreino().getIdExercicioTreino()
                ))
                .toList();
    }

    @Override
    public ExercicioNoteResponseDTO atualizarAnotacao(
            UUID idNote,
            ExercicioNoteUpdateDTO dto) {

        ExercicioNote note = exercicioNoteRepository.findById(idNote)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Anotação não encontrada!"
                        ));

        note.setAnotacao(dto.anotacao());
        note.setIntensidade(dto.intensidade());

        ExercicioNote atualizado = exercicioNoteRepository.save(note);

        return new ExercicioNoteResponseDTO(
                atualizado.getIdNote(),
                atualizado.getAnotacao(),
                atualizado.getIntensidade(),
                atualizado.getPeriodizacaoTreino().getIdPeriodizacaoTreino(),
                atualizado.getExercicioTreino().getIdExercicioTreino()
        );
    }

    @Override
    public void excluirAnotacao(UUID idNote) {
        ExercicioNote note = exercicioNoteRepository.findById(idNote)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Anotação não encontrada!"
                        ));

        exercicioNoteRepository.delete(note);
    }
}
