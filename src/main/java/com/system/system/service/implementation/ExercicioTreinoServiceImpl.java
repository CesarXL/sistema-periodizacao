package com.system.system.service.implementation;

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
import com.system.system.security.UsuarioAutenticadoService;
import com.system.system.service.ExercicioTreinoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExercicioTreinoServiceImpl implements ExercicioTreinoService {

    private final ExercicioTreinoRepository exercicioTreinoRepository;
    private final TreinoRepository treinoRepository;
    private final ExercicioRepository exercicioRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    @Override
    @Transactional(readOnly = true)
    public List<ExercicioTreinoResponseDTO> listarExerciciosPorTreino(UUID idTreino) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        buscarTreinoDoUsuario(idTreino, idUsuario);

        return exercicioTreinoRepository.findByTreino_IdTreino(idTreino)
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    @Override
    @Transactional
    public ExercicioTreinoResponseDTO adicionarExercicio(
            ExercicioTreinoRequestDTO dto) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        // Verifica se o treino pertence ao usuário autenticado.
        Treino treino = buscarTreinoDoUsuario(dto.idTreino(), idUsuario);

        // Busca o exercício.
        Exercicio exercicio = exercicioRepository.findById(dto.idExercicio())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Exercício não encontrado!"
                ));

        // Permite exercícios globais ou pessoais do próprio usuário.
        if (exercicio.getUsuario() != null &&
                !exercicio.getUsuario().getIdUsuario().equals(idUsuario)) {

            throw new ResourceNotFoundException("Exercício não encontrado!");
        }

        // Verifica se o exercício já está no treino.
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

        return converterParaResponse(salvo);
    }

    @Override
    @Transactional
    public ExercicioTreinoResponseDTO alterarExercicio(
            UUID idExercicioTreino,
            ExercicioTreinoRequestDTO dto) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        ExercicioTreino exercicioTreino =
                buscarAssociacaoDoUsuario(idExercicioTreino, idUsuario);

        exercicioTreino.setSeries(dto.series());
        exercicioTreino.setRepeticoes(dto.repeticoes());
        exercicioTreino.setCarga(dto.carga());

        ExercicioTreino atualizado =
                exercicioTreinoRepository.save(exercicioTreino);

        return converterParaResponse(atualizado);
    }

    @Override
    @Transactional
    public void removerExercicio(UUID idExercicioTreino) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        ExercicioTreino exercicioTreino =
                buscarAssociacaoDoUsuario(idExercicioTreino, idUsuario);

        exercicioTreinoRepository.delete(exercicioTreino);
    }

    private Treino buscarTreinoDoUsuario(UUID idTreino, UUID idUsuario) {

        return treinoRepository
                .findByIdTreinoAndUsuario_IdUsuario(idTreino, idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Treino não encontrado!"
                ));
    }

    private ExercicioTreino buscarAssociacaoDoUsuario(
            UUID idExercicioTreino,
            UUID idUsuario) {

        return exercicioTreinoRepository
                .findByIdExercicioTreinoAndTreino_Usuario_IdUsuario(
                        idExercicioTreino,
                        idUsuario
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Exercício do treino não encontrado!"
                ));
    }

    private ExercicioTreinoResponseDTO converterParaResponse(
            ExercicioTreino exercicioTreino) {

        return new ExercicioTreinoResponseDTO(
                exercicioTreino.getIdExercicioTreino(),
                exercicioTreino.getSeries(),
                exercicioTreino.getRepeticoes(),
                exercicioTreino.getCarga(),
                exercicioTreino.getExercicio().getIdExercicio(),
                exercicioTreino.getTreino().getIdTreino()
        );
    }
}
