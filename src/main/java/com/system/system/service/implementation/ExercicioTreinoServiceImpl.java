package com.system.system.service.implementation;

import com.system.system.dto.request.ExercicioRequestDTO;
import com.system.system.dto.request.ExercicioTreinoRequestDTO;
import com.system.system.dto.response.ExercicioTreinoResponseDTO;
import com.system.system.entity.Exercicio;
import com.system.system.entity.ExercicioTreino;
import com.system.system.entity.Treino;
import com.system.system.exception.ResourceAlreadyExistsException;
import com.system.system.exception.ResourceNotFoundException;
import com.system.system.repository.ExercicioRepository;
import com.system.system.repository.ExercicioTreinoRepository;
import com.system.system.repository.TreinoRepository;
import com.system.system.service.ExercicioTreinoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExercicioTreinoServiceImpl implements ExercicioTreinoService {

    private final ExercicioTreinoRepository exercicioTreinoRepository;
    private final TreinoRepository treinoRepository;
    private final ExercicioRepository exercicioRepository;

    @Override
    public List<ExercicioTreinoResponseDTO> listarExerciciosPorTreino(UUID idTreino) {

        if (!treinoRepository.existsById(idTreino)) {
            throw new ResourceNotFoundException("Treino não encontrado!");
        }

        return exercicioTreinoRepository.findByTreino_IdTreino(idTreino)
                .stream()
                .map(et -> new ExercicioTreinoResponseDTO(
                        et.getIdExercicioTreino(),
                        et.getSeries(),
                        et.getRepeticoes(),
                        et.getCarga(),
                        et.getExercicio().getIdExercicio(),
                        et.getTreino().getIdTreino()
                ))
                .toList();
    }

    @Override
    public ExercicioTreinoResponseDTO adicionarExercicio(ExercicioTreinoRequestDTO dto) {

        Treino treino = treinoRepository.findById(dto.idTreino())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Treino não encontrado!"
                        ));

        Exercicio exercicio = exercicioRepository.findById(dto.idExercicio())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Exercício não encontrado!"
                        ));

        boolean exercicioJaAdicionado = exercicioTreinoRepository
                .existsByTreino_IdTreinoAndExercicio_IdExercicio(
                        dto.idTreino(),
                        dto.idExercicio()
                );

        if (exercicioJaAdicionado) {
            throw new ResourceAlreadyExistsException(
                    "Este exercício já foi adicionado ao treino!"
            );
        }

        ExercicioTreino exercicioTreino = new ExercicioTreino();

        exercicioTreino.setTreino(treino);
        exercicioTreino.setExercicio(exercicio);
        exercicioTreino.setSeries(dto.series());
        exercicioTreino.setRepeticoes(dto.repeticoes());
        exercicioTreino.setCarga(dto.carga());

        ExercicioTreino salvo = exercicioTreinoRepository.save(exercicioTreino);

        return new ExercicioTreinoResponseDTO(
                salvo.getIdExercicioTreino(),
                salvo.getSeries(),
                salvo.getRepeticoes(),
                salvo.getCarga(),
                salvo.getExercicio().getIdExercicio(),
                salvo.getTreino().getIdTreino()
        );
    }

    @Override
    public ExercicioTreinoResponseDTO alterarExercicio(
            UUID idExercicioTreino,
            ExercicioTreinoRequestDTO dto) {

        ExercicioTreino exercicioTreino = exercicioTreinoRepository.findById(idExercicioTreino)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Exercício do treino não encontrado!"
                        ));

        exercicioTreino.setSeries(dto.series());
        exercicioTreino.setRepeticoes(dto.repeticoes());
        exercicioTreino.setCarga(dto.carga());

        ExercicioTreino exercicioAtualizado = exercicioTreinoRepository.save(exercicioTreino);

        return new ExercicioTreinoResponseDTO(
                exercicioAtualizado.getIdExercicioTreino(),
                exercicioAtualizado.getSeries(),
                exercicioAtualizado.getRepeticoes(),
                exercicioAtualizado.getCarga(),
                exercicioAtualizado.getExercicio().getIdExercicio(),
                exercicioAtualizado.getTreino().getIdTreino()
        );
    }

    @Override
    public void removerExercicio(UUID idExercicioTreino) {
        ExercicioTreino exercicioTreino = exercicioTreinoRepository.findById(idExercicioTreino)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Exercício do treino não encontrado!"
                        ));

        exercicioTreinoRepository.delete(exercicioTreino);

    }
}
