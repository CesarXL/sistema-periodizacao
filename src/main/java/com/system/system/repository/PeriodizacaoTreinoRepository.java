
package com.system.system.repository;

import com.system.system.entity.PeriodizacaoTreino;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PeriodizacaoTreinoRepository
        extends JpaRepository<PeriodizacaoTreino, UUID> {

    List<PeriodizacaoTreino> findByPeriodizacao_IdPeriodizacaoAndPeriodizacao_Usuario_IdUsuario(
            UUID idPeriodizacao,
            UUID idUsuario
    );

    List<PeriodizacaoTreino> findByTreino_IdTreinoAndPeriodizacao_Usuario_IdUsuario(
            UUID idTreino,
            UUID idUsuario
    );

    List<PeriodizacaoTreino> findByPeriodizacao_IdPeriodizacaoAndPeriodizacao_Usuario_IdUsuarioOrderByDataTreinoAsc(
            UUID idPeriodizacao,
            UUID idUsuario
    );

    Optional<PeriodizacaoTreino> findByIdPeriodizacaoTreinoAndPeriodizacao_Usuario_IdUsuario(
            UUID idPeriodizacaoTreino,
            UUID idUsuario
    );

    boolean existsByPeriodizacao_IdPeriodizacaoAndDataTreino(
            UUID idPeriodizacao,
            LocalDate dataTreino
    );
}
