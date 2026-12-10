package com.system.system.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "exercicio_treino",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_exercicio_treino",
                        columnNames = {"id_treino", "id_exercicio"}
                )
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExercicioTreino {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_exercicio_treino")
    private UUID idExercicioTreino;

    @Positive
    @Column(nullable = false)
    private int series;

    @Positive
    @Column(nullable = false)
    private int repeticoes;

    @Column(precision = 7, scale = 2)
    private BigDecimal carga;

    @ManyToOne
    @JoinColumn(name = "id_exercicio", nullable = false)
    private Exercicio exercicio;
    @ManyToOne
    @JoinColumn(name = "id_treino", nullable = false)
    private Treino treino;
}
