package com.system.system.repository;

import com.system.system.entity.Exercicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExercicioRepository extends JpaRepository<Exercicio, UUID> {

    Optional<Exercicio> findByNomeAndUsuarioIsNull(String nome);

    Optional<Exercicio> findByNomeAndUsuario_IdUsuario(
            String nome,
            UUID idUsuario
            // Busca exercício pelo nome, pertencente a determinado usuário
    );

    List<Exercicio> findByUsuario_IdUsuarioOrUsuarioIsNull(UUID idUsuario);

    boolean existsByNomeAndUsuarioIsNull(String nome); // Verifica se já existe um exercício global com esse nome
    boolean existsByNomeAndUsuario_IdUsuario(
            String nome,
            UUID idUsuario
    );
}
