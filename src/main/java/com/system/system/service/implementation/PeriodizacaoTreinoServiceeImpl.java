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
import com.system.system.service.PeriodizacaoTreinoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PeriodizacaoTreinoServiceeImpl implements PeriodizacaoTreinoService {

    private final PeriodizacaoTreinoRepository periodizacaoTreinoRepository;
    private final PeriodizacaoRepository periodizacaoRepository;
    private final TreinoRepository treinoRepository;

    @Override
    public List<PeriodizacaoTreinoResponseDTO> listarTreinosPorPeriodizacao(UUID idPeriodizacao) {

        if (!periodizacaoRepository.existsById(idPeriodizacao)) {
            throw new ResourceNotFoundException("Periodização não encontrada!");
        }

        return periodizacaoTreinoRepository
                .findByPeriodizacao_IdPeriodizacao(idPeriodizacao)
                .stream()
                .map(pt -> new PeriodizacaoTreinoResponseDTO(
                        pt.getIdPeriodizacaoTreino(),
                        pt.getDataTreino(),
                        pt.getStatus(),
                        pt.getPeriodizacao().getIdPeriodizacao(),
                        pt.getTreino().getIdTreino()
                ))
                .toList();
    }

    @Override
    public List<PeriodizacaoTreinoResponseDTO> listarOcorrenciasPorTreino(UUID idTreino) {

        if (!treinoRepository.existsById(idTreino)) {
            throw new ResourceNotFoundException("Treino não encontrado!");
        }

        return periodizacaoTreinoRepository
                .findByTreino_IdTreino(idTreino)
                .stream()
                .map(pt -> new PeriodizacaoTreinoResponseDTO(
                        pt.getIdPeriodizacaoTreino(),
                        pt.getDataTreino(),
                        pt.getStatus(),
                        pt.getPeriodizacao().getIdPeriodizacao(),
                        pt.getTreino().getIdTreino()
                ))
                .toList();
    }

    @Override
    public PeriodizacaoTreinoResponseDTO adicionarTreinoNaPeriodizacao(
            PeriodizacaoTreinoRequestDTO dto) {

        Periodizacao periodizacao =  periodizacaoRepository
                .findById(dto.idPeriodizacao())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Periodização não encontrada!"
                        ));

        Treino treino = treinoRepository
                .findById(dto.idTreino())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Treino não encontrado!"
                        ));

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

        PeriodizacaoTreino salvo = periodizacaoTreinoRepository.save(periodizacaoTreino);

        return new PeriodizacaoTreinoResponseDTO(
                salvo.getIdPeriodizacaoTreino(),
                salvo.getDataTreino(),
                salvo.getStatus(),
                salvo.getPeriodizacao().getIdPeriodizacao(),
                salvo.getTreino().getIdTreino()
        );
    }

    @Override
    public PeriodizacaoTreinoResponseDTO atualizarStatus(
            UUID idPeriodizacaoTreino,
            PeriodizacaoTreinoStatusRequestDTO dto) {

        PeriodizacaoTreino periodizacaoTreino = periodizacaoTreinoRepository
                .findById(idPeriodizacaoTreino)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ocorrência da periodização não encontrada!"
                        ));

        periodizacaoTreino.setStatus(dto.status());

        PeriodizacaoTreino atualizado =
                periodizacaoTreinoRepository.save(periodizacaoTreino);

        return new PeriodizacaoTreinoResponseDTO(
                atualizado.getIdPeriodizacaoTreino(),
                atualizado.getDataTreino(),
                atualizado.getStatus(),
                atualizado.getPeriodizacao().getIdPeriodizacao(),
                atualizado.getTreino().getIdTreino()
        );
    }


    @Override
    public List<PeriodizacaoCalendarioResponseDTO> gerarCalendario(UUID idPeriodizacao) {

        Periodizacao periodizacao = periodizacaoRepository.findById(idPeriodizacao)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Periodização não encontrada!"
                        ));

        List<PeriodizacaoTreino> treinos = periodizacaoTreinoRepository
                .findByPeriodizacao_IdPeriodizacaoOrderByDataTreinoAsc(idPeriodizacao);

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
}
