package com.system.system.service.implementation;

import com.system.system.dto.request.TreinoRequestDTO;
import com.system.system.dto.response.TreinoResponseDTO;
import com.system.system.entity.Treino;
import com.system.system.entity.Usuario;
import com.system.system.exception.ResourceNotFoundException;
import com.system.system.repository.TreinoRepository;
import com.system.system.repository.UsuarioRepository;
import com.system.system.service.TreinoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TreinoServiceImpl implements TreinoService {

    private final TreinoRepository treinoRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public TreinoResponseDTO buscarTreinoPorNome(String nome, UUID idUsuario) {

        Treino treino = treinoRepository
                .findByNomeAndUsuario_IdUsuario(nome, idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Treino não encontrado."
                ));

        return converterParaResponse(treino);
    }

    @Override
    @Transactional(readOnly = true)
    public TreinoResponseDTO buscarTreinoPorId(UUID idTreino) {

        Treino treino = treinoRepository.findById(idTreino)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Treino não encontrado."
                ));

        return converterParaResponse(treino);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TreinoResponseDTO> listarTreinosPorUsuario(UUID idUsuario) {

        if (!usuarioRepository.existsById(idUsuario)) {
            throw new ResourceNotFoundException(
                    "Usuário não encontrado."
            );
        }

        return treinoRepository.findByUsuario_IdUsuario(idUsuario)
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    @Override
    @Transactional
    public TreinoResponseDTO cadastrarTreino(TreinoRequestDTO dto) {

        Usuario usuario = usuarioRepository.findById(dto.idUsuario())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado."
                ));

        Treino treino = new Treino();

        treino.setNome(dto.nome().trim());
        treino.setCategoria(dto.categoria());
        treino.setCor(dto.cor());
        treino.setUsuario(usuario);

        Treino treinoSalvo = treinoRepository.save(treino);

        return converterParaResponse(treinoSalvo);
    }

    @Override
    @Transactional
    public TreinoResponseDTO atualizarTreino(
            UUID idTreino, TreinoRequestDTO dto) {

        Treino treino = treinoRepository.findById(idTreino)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Treino não encontrado."
                ));

        Usuario usuario = usuarioRepository.findById(dto.idUsuario())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado."
                ));

        treino.setNome(dto.nome().trim());
        treino.setCategoria(dto.categoria());
        treino.setCor(dto.cor());
        treino.setUsuario(usuario);

        Treino treinoAtualizado = treinoRepository.save(treino);

        return converterParaResponse(treinoAtualizado);
    }

    @Override
    @Transactional
    public void excluirTreino(UUID idTreino) {

        Treino treino = treinoRepository.findById(idTreino)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Treino não encontrado."
                ));

        treinoRepository.delete(treino);
    }

    private TreinoResponseDTO converterParaResponse(Treino treino) {

        return new TreinoResponseDTO(
                treino.getIdTreino(),
                treino.getNome(),
                treino.getCategoria(),
                treino.getCor(),
                treino.getUsuario().getIdUsuario()
        );
    }
}
