package com.system.system.service.implementation;

import com.system.system.dto.request.ExercicioRequestDTO;
import com.system.system.dto.response.ExercicioResponseDTO;
import com.system.system.entity.Exercicio;
import com.system.system.entity.Usuario;
import com.system.system.exception.ResourceNotFoundException;
import com.system.system.repository.ExercicioRepository;
import com.system.system.repository.UsuarioRepository;
import com.system.system.security.UsuarioAutenticadoService;
import com.system.system.service.ExercicioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExercicioServiceImpl implements ExercicioService {

    private final ExercicioRepository exercicioRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    @Override
    @Transactional(readOnly = true)
    public List<ExercicioResponseDTO> listarExercicios() {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        return exercicioRepository
                .findByUsuario_IdUsuarioOrUsuarioIsNull(idUsuario)
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ExercicioResponseDTO buscarExercicioGlobalPorNome(String nome) {

        Exercicio exercicio = exercicioRepository
                .findByNomeAndUsuarioIsNull(nome)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Exercício global não encontrado."
                ));

        return converterParaResponse(exercicio);
    }

    @Override
    @Transactional(readOnly = true)
    public ExercicioResponseDTO buscarExercicioUsuarioPorNome(String nome) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        Exercicio exercicio = exercicioRepository
                .findByNomeAndUsuario_IdUsuario(nome, idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Exercício do usuário não encontrado."
                ));

        return converterParaResponse(exercicio);
    }

    @Override
    @Transactional(readOnly = true)
    public ExercicioResponseDTO buscarExercicioPorId(UUID idExercicio) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        Exercicio exercicio = exercicioRepository.findById(idExercicio)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Exercício não encontrado."
                ));

        // Exercícios globais são visíveis para todos.
        // Exercícios pessoais só são visíveis para seus proprietários.
        if (exercicio.getUsuario() != null &&
                !exercicio.getUsuario().getIdUsuario().equals(idUsuario)) {

            throw new ResourceNotFoundException("Exercício não encontrado.");
        }

        return converterParaResponse(exercicio);
    }

    @Override
    @Transactional
    public ExercicioResponseDTO cadastrarExercicio(ExercicioRequestDTO dto) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado."
                ));

        Exercicio exercicio = new Exercicio();

        exercicio.setNome(dto.nome().trim());
        exercicio.setDescricao(dto.descricao());
        exercicio.setUsuario(usuario);

        Exercicio exercicioSalvo = exercicioRepository.save(exercicio);

        return converterParaResponse(exercicioSalvo);
    }

    @Override
    @Transactional
    public ExercicioResponseDTO atualizarExercicio(
            UUID idExercicio, ExercicioRequestDTO dto) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        Exercicio exercicio = buscarExercicioPessoal(idExercicio, idUsuario);

        exercicio.setNome(dto.nome().trim());
        exercicio.setDescricao(dto.descricao());

        Exercicio exercicioAtualizado = exercicioRepository.save(exercicio);

        return converterParaResponse(exercicioAtualizado);
    }

    @Override
    @Transactional
    public void excluirExercicio(UUID idExercicio) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        Exercicio exercicio = buscarExercicioPessoal(idExercicio, idUsuario);

        exercicioRepository.delete(exercicio);
    }

    private Exercicio buscarExercicioPessoal(UUID idExercicio, UUID idUsuario) {

        Exercicio exercicio = exercicioRepository.findById(idExercicio)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Exercício não encontrado."
                ));

        // Não permite alterar ou excluir exercícios globais
        // nem exercícios pertencentes a outros usuários.
        if (exercicio.getUsuario() == null ||
                !exercicio.getUsuario().getIdUsuario().equals(idUsuario)) {

            throw new ResourceNotFoundException("Exercício não encontrado.");
        }

        return exercicio;
    }

    private ExercicioResponseDTO converterParaResponse(Exercicio exercicio) {

        return new ExercicioResponseDTO(
                exercicio.getIdExercicio(),
                exercicio.getNome(),
                exercicio.getDescricao(),
                exercicio.getUsuario() != null
                        ? exercicio.getUsuario().getIdUsuario()
                        : null
        );
    }
}
