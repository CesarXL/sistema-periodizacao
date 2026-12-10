package com.system.system.controller;

import com.system.system.dto.request.ExercicioRequestDTO;
import com.system.system.dto.response.ExercicioResponseDTO;
import com.system.system.service.ExercicioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/exercicios")
@RequiredArgsConstructor
public class ExercicioController {

    private final ExercicioService exercicioService;

    @PostMapping
    public ResponseEntity<ExercicioResponseDTO> cadastrarExercicio(
            @Valid @RequestBody ExercicioRequestDTO dto) {

        ExercicioResponseDTO resposta =
                exercicioService.cadastrarExercicio(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<ExercicioResponseDTO>> listarExercicios(
            @PathVariable UUID idUsuario) {

        return ResponseEntity.ok(
                exercicioService.listarExercicios(idUsuario)
        );
    }

    @GetMapping("/global/nome")
    public ResponseEntity<ExercicioResponseDTO> buscarExercicioGlobalPorNome(
            @RequestParam String nome) {

        return ResponseEntity.ok(
                exercicioService.buscarExercicioGlobalPorNome(nome)
        );
    }

    @GetMapping("/usuario/{idUsuario}/nome")
    public ResponseEntity<ExercicioResponseDTO> buscarExercicioUsuarioPorNome(
            @PathVariable UUID idUsuario,
            @RequestParam String nome) {

        return ResponseEntity.ok(
                exercicioService.buscarExercicioUsuarioPorNome(nome, idUsuario)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExercicioResponseDTO> buscarExercicioPorId(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                exercicioService.buscarExercicioPorId(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExercicioResponseDTO> atualizarExercicio(
            @PathVariable UUID id,
            @Valid @RequestBody ExercicioRequestDTO dto) {

        return ResponseEntity.ok(
                exercicioService.atualizarExercicio(id, dto)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirExercicio(
            @PathVariable UUID id) {

        exercicioService.excluirExercicio(id);

        return ResponseEntity.noContent().build();
    }
}
