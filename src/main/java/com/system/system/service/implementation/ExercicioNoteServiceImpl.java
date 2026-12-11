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
import com.system.system.security.UsuarioAutenticadoService;
import com.system.system.service.ExercicioNoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExercicioNoteServiceImpl implements ExercicioNoteService {

    private final ExercicioNoteRepository exercicioNoteRepository;
    private final PeriodizacaoTreinoRepository periodizacaoTreinoRepository;
    private final ExercicioTreinoRepository exercicioTreinoRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    @Override
    @Transactional
    public ExercicioNoteResponseDTO criarAnotacao(ExercicioNoteRequestDTO dto) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        // Verifica se a ocorrência pertence ao usuário autenticado.
        PeriodizacaoTreino periodizacaoTreino =
                buscarOcorrenciaDoUsuario(dto.idPeriodizacaoTreino(), idUsuario);

        // Verifica se o exercício está associado a um treino do usuário.
        ExercicioTreino exercicioTreino = exercicioTreinoRepository
                .findByIdExercicioTreinoAndTreino_Usuario_IdUsuario(
                        dto.idExercicioTreino(),
                        idUsuario
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Exercício do treino não encontrado!"
                ));

        // Verifica se o exercício pertence ao treino da ocorrência.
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
            );
        }

        ExercicioNote note = new ExercicioNote();

        note.setAnotacao(dto.anotacao());
        note.setIntensidade(dto.intensidade());
        note.setPeriodizacaoTreino(periodizacaoTreino);
        note.setExercicioTreino(exercicioTreino);

        ExercicioNote salvo = exercicioNoteRepository.save(note);

        return converterParaResponse(salvo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExercicioNoteResponseDTO> listarAnotacoesPorTreino(
            UUID idPeriodizacaoTreino) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        // Verifica se a ocorrência pertence ao usuário.
        buscarOcorrenciaDoUsuario(idPeriodizacaoTreino, idUsuario);

        return exercicioNoteRepository
                .findByPeriodizacaoTreino_IdPeriodizacaoTreinoAndPeriodizacaoTreino_Periodizacao_Usuario_IdUsuario(
                        idPeriodizacaoTreino,
                        idUsuario
                )
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    @Override
    @Transactional
    public ExercicioNoteResponseDTO atualizarAnotacao(
            UUID idNote,
            ExercicioNoteUpdateDTO dto) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        ExercicioNote note = buscarAnotacaoDoUsuario(idNote, idUsuario);

        note.setAnotacao(dto.anotacao());
        note.setIntensidade(dto.intensidade());

        ExercicioNote atualizado = exercicioNoteRepository.save(note);

        return converterParaResponse(atualizado);
    }

    @Override
    @Transactional
    public void excluirAnotacao(UUID idNote) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        ExercicioNote note = buscarAnotacaoDoUsuario(idNote, idUsuario);

        exercicioNoteRepository.delete(note);
    }

    private PeriodizacaoTreino buscarOcorrenciaDoUsuario(
            UUID idPeriodizacaoTreino,
            UUID idUsuario) {

        return periodizacaoTreinoRepository
                .findByIdPeriodizacaoTreinoAndPeriodizacao_Usuario_IdUsuario(
                        idPeriodizacaoTreino,
                        idUsuario
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ocorrência do treino não encontrada!"
                ));
    }

    private ExercicioNote buscarAnotacaoDoUsuario(
            UUID idNote,
            UUID idUsuario) {

        return exercicioNoteRepository
                .findByIdNoteAndPeriodizacaoTreino_Periodizacao_Usuario_IdUsuario(
                        idNote,
                        idUsuario
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Anotação não encontrada!"
                ));
    }

    private ExercicioNoteResponseDTO converterParaResponse(ExercicioNote note) {

        return new ExercicioNoteResponseDTO(
                note.getIdNote(),
                note.getAnotacao(),
                note.getIntensidade(),
                note.getPeriodizacaoTreino().getIdPeriodizacaoTreino(),
                note.getExercicioTreino().getIdExercicioTreino()
        );
    }
}
