package com.system.system.service.implementation;

import com.system.system.dto.request.PeriodizacaoRequestDTO;
import com.system.system.dto.response.PeriodizacaoResponseDTO;
import com.system.system.entity.Periodizacao;
import com.system.system.entity.Usuario;
import com.system.system.exception.ResourceNotFoundException;
import com.system.system.repository.PeriodizacaoRepository;
import com.system.system.repository.UsuarioRepository;
import com.system.system.security.UsuarioAutenticadoService;
import com.system.system.service.PeriodizacaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PeriodizacaoServiceImpl implements PeriodizacaoService {

    private final PeriodizacaoRepository periodizacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    @Override
    @Transactional(readOnly = true)
    public Optional<PeriodizacaoResponseDTO> buscarPeriodizacaoPorNome(String nome) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        return periodizacaoRepository
                .findByNomeAndUsuario_IdUsuario(nome, idUsuario)
                .map(this::converterParaResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PeriodizacaoResponseDTO> buscarPeriodizacaoPorId(
            UUID idPeriodizacao) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        return periodizacaoRepository
                .findByIdPeriodizacaoAndUsuario_IdUsuario(idPeriodizacao, idUsuario)
                .map(this::converterParaResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PeriodizacaoResponseDTO> listarMinhasPeriodizacoes() {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        return periodizacaoRepository.findByUsuario_IdUsuario(idUsuario)
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    @Override
    @Transactional
    public PeriodizacaoResponseDTO cadastrarPeriodizacao(PeriodizacaoRequestDTO dto) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado."
                ));

        validarDatas(dto);

        Periodizacao periodizacao = new Periodizacao();
        periodizacao.setNome(dto.nome());
        periodizacao.setDescricao(dto.descricao());
        periodizacao.setDataInicio(dto.dataInicio());
        periodizacao.setDataFim(dto.dataFim());
        periodizacao.setUsuario(usuario);

        Periodizacao salva = periodizacaoRepository.save(periodizacao);

        return converterParaResponse(salva);
    }

    @Override
    @Transactional
    public PeriodizacaoResponseDTO atualizarPeriodizacao(
            UUID idPeriodizacao,
            PeriodizacaoRequestDTO dto) {

        Periodizacao periodizacao = buscarPeriodizacaoDoUsuario(idPeriodizacao);

        validarDatas(dto);

        periodizacao.setNome(dto.nome());
        periodizacao.setDescricao(dto.descricao());
        periodizacao.setDataInicio(dto.dataInicio());
        periodizacao.setDataFim(dto.dataFim());

        Periodizacao atualizada = periodizacaoRepository.save(periodizacao);

        return converterParaResponse(atualizada);
    }

    @Override
    @Transactional
    public void excluirPeriodizacao(UUID idPeriodizacao) {

        Periodizacao periodizacao = buscarPeriodizacaoDoUsuario(idPeriodizacao);

        periodizacaoRepository.delete(periodizacao);
    }

    private Periodizacao buscarPeriodizacaoDoUsuario(UUID idPeriodizacao) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        return periodizacaoRepository
                .findByIdPeriodizacaoAndUsuario_IdUsuario(idPeriodizacao, idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Periodização não encontrada."
                ));
    }

    private void validarDatas(PeriodizacaoRequestDTO dto) {

        if (dto.dataFim().isBefore(dto.dataInicio())) {
            throw new IllegalArgumentException(
                    "A data final não pode ser anterior à data inicial."
            );
        }
    }

    private PeriodizacaoResponseDTO converterParaResponse(Periodizacao p) {

        return new PeriodizacaoResponseDTO(
                p.getIdPeriodizacao(),
                p.getNome(),
                p.getDescricao(),
                p.getDataInicio(),
                p.getDataFim(),
                p.getUsuario().getIdUsuario()
        );
    }
}
