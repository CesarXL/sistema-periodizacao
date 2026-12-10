package com.system.system.repository;

import com.system.system.entity.PeriodizacaoTreino;
import com.system.system.entity.Treino;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface PeriodizacaoTreinoRepository extends JpaRepository<PeriodizacaoTreino, UUID> {
    // Busca todos os treinos de uma periodização
    List<PeriodizacaoTreino> findByPeriodizacao_IdPeriodizacao(
            UUID idPeriodizacao
    );

    // Busca todas as ocorrências de um treino nas periodizações.
    List<PeriodizacaoTreino> findByTreino_IdTreino(
            UUID idTreino
    );

    List<PeriodizacaoTreino> findByPeriodizacao_IdPeriodizacaoOrderByDataTreinoAsc(
            UUID idPeriodizacao
    );

    boolean existsByPeriodizacao_IdPeriodizacaoAndDataTreino(
            UUID idPeriodizacao,
            LocalDate dataTreino
    );
}
