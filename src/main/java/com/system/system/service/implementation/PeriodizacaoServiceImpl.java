package com.system.system.service.implementation;

import com.system.system.dto.request.PeriodizacaoRequestDTO;
import com.system.system.dto.response.PeriodizacaoResponseDTO;
import com.system.system.entity.Periodizacao;
import com.system.system.entity.Usuario;
import com.system.system.exception.ResourceNotFoundException;
import com.system.system.repository.PeriodizacaoRepository;
import com.system.system.repository.UsuarioRepository;
import com.system.system.service.PeriodizacaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PeriodizacaoServiceImpl implements PeriodizacaoService {

    private final PeriodizacaoRepository periodizacaoRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    public Optional<PeriodizacaoResponseDTO> buscarPeriodizacaoPorNome(
            String nome, UUID idUsuario) {

        return periodizacaoRepository
                .findByNomeAndUsuario_IdUsuario(nome, idUsuario)
                .map(p -> new PeriodizacaoResponseDTO(
                        p.getIdPeriodizacao(),
                        p.getNome(),
                        p.getDescricao(),
                        p.getDataInicio(),
                        p.getDataFim(),
                        p.getUsuario().getIdUsuario()
                ));
    }

    @Override
    public Optional<PeriodizacaoResponseDTO> buscarPeriodizacaoPorId(UUID idPeriodizacao) {

        return periodizacaoRepository.findById(idPeriodizacao)
                .map(p -> new PeriodizacaoResponseDTO(
                        p.getIdPeriodizacao(),
                        p.getNome(),
                        p.getDescricao(),
                        p.getDataInicio(),
                        p.getDataFim(),
                        p.getUsuario().getIdUsuario()
                ));
    }

    @Override
    public List<PeriodizacaoResponseDTO> listarPeriodizacoesPorUsuario(UUID idUsuario) {

        return periodizacaoRepository.findByUsuario_IdUsuario(idUsuario)
                .stream()
                .map(p -> new PeriodizacaoResponseDTO(
                        p.getIdPeriodizacao(),
                        p.getNome(),
                        p.getDescricao(),
                        p.getDataInicio(),
                        p.getDataFim(),
                        p.getUsuario().getIdUsuario()
                ))
                .toList();
    }

    @Override
    public PeriodizacaoResponseDTO cadastrarPeriodizacao(PeriodizacaoRequestDTO dto) {

        Usuario usuario = usuarioRepository.findById(dto.idUsuario())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado."
                ));

        if (dto.dataFim().isBefore(dto.dataInicio())) {
            throw new IllegalArgumentException(
                    "A data final não pode ser anterior à data inicial."
            );
        }

        Periodizacao periodizacao = new Periodizacao();
        periodizacao.setNome(dto.nome());
        periodizacao.setDescricao(dto.descricao());
        periodizacao.setDataInicio(dto.dataInicio());
        periodizacao.setDataFim(dto.dataFim());
        periodizacao.setUsuario(usuario);

        Periodizacao salva = periodizacaoRepository.save(periodizacao);

        return new PeriodizacaoResponseDTO(
                salva.getIdPeriodizacao(),
                salva.getNome(),
                salva.getDescricao(),
                salva.getDataInicio(),
                salva.getDataFim(),
                salva.getUsuario().getIdUsuario()
        );
    }

    @Override
    public PeriodizacaoResponseDTO atualizarPeriodizacao(
            UUID idPeriodizacao, PeriodizacaoRequestDTO dto) {

        Periodizacao periodizacao = periodizacaoRepository.findById(idPeriodizacao)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Periodização não encontrada."
                ));

        Usuario usuario = usuarioRepository.findById(dto.idUsuario())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado."
                ));

        if (dto.dataFim().isBefore(dto.dataInicio())) {
            throw new IllegalArgumentException(
                    "A data final não pode ser anterior à data inicial."
            );
        }

        periodizacao.setNome(dto.nome());
        periodizacao.setDescricao(dto.descricao());
        periodizacao.setDataInicio(dto.dataInicio());
        periodizacao.setDataFim(dto.dataFim());
        periodizacao.setUsuario(usuario);

        Periodizacao atualizada = periodizacaoRepository.save(periodizacao);

        return new PeriodizacaoResponseDTO(
                atualizada.getIdPeriodizacao(),
                atualizada.getNome(),
                atualizada.getDescricao(),
                atualizada.getDataInicio(),
                atualizada.getDataFim(),
                atualizada.getUsuario().getIdUsuario()
        );
    }

    @Override
    public void excluirPeriodizacao(UUID idPeriodizacao) {

        if (!periodizacaoRepository.existsById(idPeriodizacao)) {
            throw new ResourceNotFoundException(
                    "Periodização não encontrada."
            );
        }

        periodizacaoRepository.deleteById(idPeriodizacao);
    }
}
