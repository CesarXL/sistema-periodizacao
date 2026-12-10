package com.system.system.controller;

import com.system.system.dto.request.ExercicioTreinoRequestDTO;
import com.system.system.dto.response.ExercicioTreinoResponseDTO;
import com.system.system.service.ExercicioService;
import com.system.system.service.ExercicioTreinoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/treinos")
@RequiredArgsConstructor
public class ExercicioTreinoController {

    private final ExercicioTreinoService exercicioTreinoService;

    @GetMapping("/{idTreino}/exercicios")
    public ResponseEntity<List<ExercicioTreinoResponseDTO>> listarExercicios(
            @PathVariable UUID idTreino) {

        return ResponseEntity.ok(
                exercicioTreinoService.listarExerciciosPorTreino(idTreino)
        );
    }

    @PostMapping("/exercicios")
    public ResponseEntity<ExercicioTreinoResponseDTO> adicionarExercicio(
            @Valid @RequestBody ExercicioTreinoRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(exercicioTreinoService.adicionarExercicio(dto));
    }

    @PutMapping("/exercicios/{idExercicioTreino}")
    public ResponseEntity<ExercicioTreinoResponseDTO> alterarExercicio(
            @PathVariable UUID idExercicioTreino,
            @Valid @RequestBody ExercicioTreinoRequestDTO dto) {

        return ResponseEntity.ok(
                exercicioTreinoService.alterarExercicio(idExercicioTreino, dto)
        );
    }

    @DeleteMapping("/exercicios/{idExercicioTreino}")
    public ResponseEntity<ExercicioTreinoResponseDTO> removerExercicio(
            @PathVariable UUID idExercicioTreino) {

        exercicioTreinoService.removerExercicio(idExercicioTreino);

        return ResponseEntity.noContent().build();
    }
}
