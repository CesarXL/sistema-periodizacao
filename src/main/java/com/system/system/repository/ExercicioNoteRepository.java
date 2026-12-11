
package com.system.system.repository;

import com.system.system.entity.ExercicioNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExercicioNoteRepository extends JpaRepository<ExercicioNote, UUID> {

    List<ExercicioNote> findByPeriodizacaoTreino_IdPeriodizacaoTreino(
            UUID idPeriodizacaoTreino
    );

    List<ExercicioNote> findByPeriodizacaoTreino_IdPeriodizacaoTreinoAndPeriodizacaoTreino_Periodizacao_Usuario_IdUsuario(
            UUID idPeriodizacaoTreino,
            UUID idUsuario
    );

    Optional<ExercicioNote> findByIdNoteAndPeriodizacaoTreino_Periodizacao_Usuario_IdUsuario(
            UUID idNote,
            UUID idUsuario
    );

    boolean existsByPeriodizacaoTreino_IdPeriodizacaoTreinoAndExercicioTreino_IdExercicioTreino(
            UUID idPeriodizacaoTreino,
            UUID idExercicioTreino
    );
}
