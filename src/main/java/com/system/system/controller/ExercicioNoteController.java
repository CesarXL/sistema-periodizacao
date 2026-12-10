package com.system.system.controller;

import com.system.system.dto.ExercicioNoteUpdateDTO;
import com.system.system.dto.request.ExercicioNoteRequestDTO;
import com.system.system.dto.response.ExercicioNoteResponseDTO;
import com.system.system.service.ExercicioNoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/exercicio-notes")
@RequiredArgsConstructor
public class ExercicioNoteController {

    private final ExercicioNoteService exercicioNoteService;

    @PostMapping
    public ResponseEntity<ExercicioNoteResponseDTO> criarAnotacao(
            @Valid @RequestBody ExercicioNoteRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(exercicioNoteService.criarAnotacao(dto));
    }

    @GetMapping("/ocorrencia/{idPeriodizacaoTreino}")
    public ResponseEntity<List<ExercicioNoteResponseDTO>> listarAnotacoesPorTreino(
            @PathVariable UUID idPeriodizacaoTreino) {

        return ResponseEntity.ok(
                exercicioNoteService.listarAnotacoesPorTreino(idPeriodizacaoTreino)
        );
    }

    @PutMapping("/{idNote}")
    public ResponseEntity<ExercicioNoteResponseDTO> atualizarAnotacao(
            @PathVariable UUID idNote,
            @Valid @RequestBody ExercicioNoteUpdateDTO dto) {

        return ResponseEntity.ok(
                exercicioNoteService.atualizarAnotacao(idNote, dto)
        );
    }

    @DeleteMapping("/{idNote}")
    public ResponseEntity<Void> excluirAnotacao(@PathVariable UUID idNote) {

        exercicioNoteService.excluirAnotacao(idNote);

        return ResponseEntity.noContent().build();
    }
}
