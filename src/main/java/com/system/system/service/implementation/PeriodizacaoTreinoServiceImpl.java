package com.system.system.service.implementation;

import com.system.system.dto.request.PeriodizacaoTreinoRequestDTO;
import com.system.system.dto.request.PeriodizacaoTreinoStatusRequestDTO;
import com.system.system.dto.response.PeriodizacaoCalendarioResponseDTO;
import com.system.system.dto.response.PeriodizacaoTreinoResponseDTO;
import com.system.system.entity.Periodizacao;
import com.system.system.entity.PeriodizacaoTreino;
import com.system.system.entity.Treino;
import com.system.system.entity.enums.Status;
import com.system.system.exception.ResourceAlreadyExistsException;
import com.system.system.exception.ResourceNotFoundException;
import com.system.system.repository.PeriodizacaoRepository;
import com.system.system.repository.PeriodizacaoTreinoRepository;
import com.system.system.repository.TreinoRepository;
import com.system.system.security.UsuarioAutenticadoService;
import com.system.system.service.PeriodizacaoTreinoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PeriodizacaoTreinoServiceImpl implements PeriodizacaoTreinoService {

    private final PeriodizacaoTreinoRepository periodizacaoTreinoRepository;
    private final PeriodizacaoRepository periodizacaoRepository;
    private final TreinoRepository treinoRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    @Override
    @Transactional(readOnly = true)
    public List<PeriodizacaoTreinoResponseDTO> listarTreinosPorPeriodizacao(
            UUID idPeriodizacao) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        buscarPeriodizacaoDoUsuario(idPeriodizacao, idUsuario);

        return periodizacaoTreinoRepository
                .findByPeriodizacao_IdPeriodizacaoAndPeriodizacao_Usuario_IdUsuario(
                        idPeriodizacao, idUsuario
                )
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PeriodizacaoTreinoResponseDTO> listarOcorrenciasPorTreino(
            UUID idTreino) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        buscarTreinoDoUsuario(idTreino, idUsuario);

        return periodizacaoTreinoRepository
                .findByTreino_IdTreinoAndPeriodizacao_Usuario_IdUsuario(
                        idTreino, idUsuario
                )
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    @Override
    @Transactional
    public PeriodizacaoTreinoResponseDTO adicionarTreinoNaPeriodizacao(
            PeriodizacaoTreinoRequestDTO dto) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        Periodizacao periodizacao = buscarPeriodizacaoDoUsuario(
                dto.idPeriodizacao(), idUsuario
        );

        Treino treino = buscarTreinoDoUsuario(
                dto.idTreino(), idUsuario
        );

        if (dto.dataTreino().isBefore(periodizacao.getDataInicio()) ||
                dto.dataTreino().isAfter(periodizacao.getDataFim())) {

            throw new IllegalArgumentException(
                    "A data do treino está fora do período da periodização!"
            );
        }

        boolean dataOcupada = periodizacaoTreinoRepository
                .existsByPeriodizacao_IdPeriodizacaoAndDataTreino(
                        dto.idPeriodizacao(),
                        dto.dataTreino()
                );

        if (dataOcupada) {
            throw new ResourceAlreadyExistsException(
                    "Já existe um treino cadastrado nesta data da periodização!"
            );
        }

        PeriodizacaoTreino periodizacaoTreino = new PeriodizacaoTreino();

        periodizacaoTreino.setDataTreino(dto.dataTreino());
        periodizacaoTreino.setStatus(Status.PENDENTE);
        periodizacaoTreino.setPeriodizacao(periodizacao);
        periodizacaoTreino.setTreino(treino);

        PeriodizacaoTreino salvo =
                periodizacaoTreinoRepository.save(periodizacaoTreino);

        return converterParaResponse(salvo);
    }

    @Override
    @Transactional
    public PeriodizacaoTreinoResponseDTO atualizarStatus(
            UUID idPeriodizacaoTreino,
            PeriodizacaoTreinoStatusRequestDTO dto) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        PeriodizacaoTreino periodizacaoTreino =
                periodizacaoTreinoRepository
                        .findByIdPeriodizacaoTreinoAndPeriodizacao_Usuario_IdUsuario(
                                idPeriodizacaoTreino, idUsuario
                        )
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Ocorrência da periodização não encontrada!"
                        ));

        periodizacaoTreino.setStatus(dto.status());

        PeriodizacaoTreino atualizado =
                periodizacaoTreinoRepository.save(periodizacaoTreino);

        return converterParaResponse(atualizado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PeriodizacaoCalendarioResponseDTO> gerarCalendario(
            UUID idPeriodizacao) {

        UUID idUsuario = usuarioAutenticadoService.getIdUsuarioAutenticado();

        Periodizacao periodizacao = buscarPeriodizacaoDoUsuario(
                idPeriodizacao, idUsuario
        );

        List<PeriodizacaoTreino> treinos = periodizacaoTreinoRepository
                .findByPeriodizacao_IdPeriodizacaoAndPeriodizacao_Usuario_IdUsuarioOrderByDataTreinoAsc(
                        idPeriodizacao, idUsuario
                );

        List<PeriodizacaoCalendarioResponseDTO> calendario = new ArrayList<>();

        for (LocalDate data = periodizacao.getDataInicio();
             !data.isAfter(periodizacao.getDataFim());
             data = data.plusDays(1)) {

            LocalDate dataAtual = data;

            PeriodizacaoTreino treinoDoDia = treinos.stream()
                    .filter(t -> t.getDataTreino().equals(dataAtual))
                    .findFirst()
                    .orElse(null);

            if (treinoDoDia == null) {

                calendario.add(new PeriodizacaoCalendarioResponseDTO(
                        data, null, null, null, true
                ));

            } else {

                calendario.add(new PeriodizacaoCalendarioResponseDTO(
                        data,
                        treinoDoDia.getTreino().getIdTreino(),
                        treinoDoDia.getTreino().getNome(),
                        treinoDoDia.getStatus(),
                        false
                ));
            }
        }

        return calendario;
    }

    private Periodizacao buscarPeriodizacaoDoUsuario(
            UUID idPeriodizacao, UUID idUsuario) {

        return periodizacaoRepository
                .findByIdPeriodizacaoAndUsuario_IdUsuario(
                        idPeriodizacao, idUsuario
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Periodização não encontrada!"
                ));
    }

    private Treino buscarTreinoDoUsuario(UUID idTreino, UUID idUsuario) {

        return treinoRepository
                .findByIdTreinoAndUsuario_IdUsuario(idTreino, idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Treino não encontrado!"
                ));
    }

    private PeriodizacaoTreinoResponseDTO converterParaResponse(
            PeriodizacaoTreino pt) {

        return new PeriodizacaoTreinoResponseDTO(
                pt.getIdPeriodizacaoTreino(),
                pt.getDataTreino(),
                pt.getStatus(),
                pt.getPeriodizacao().getIdPeriodizacao(),
                pt.getTreino().getIdTreino()
        );
    }
}
