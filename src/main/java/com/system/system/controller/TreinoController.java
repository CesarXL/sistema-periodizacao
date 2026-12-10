package com.system.system.controller;

import com.system.system.dto.request.TreinoRequestDTO;
import com.system.system.dto.response.TreinoResponseDTO;
import com.system.system.service.TreinoService;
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
public class TreinoController {

    private final TreinoService treinoService;

    @PostMapping
    public ResponseEntity<TreinoResponseDTO> cadastrarTreino(
            @Valid @RequestBody TreinoRequestDTO dto) {

        TreinoResponseDTO resposta = treinoService.cadastrarTreino(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TreinoResponseDTO> buscarTreinoPorId(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                treinoService.buscarTreinoPorId(id)
        );
    }

    @GetMapping("/usuario/{idUsuario}/nome")
    public ResponseEntity<TreinoResponseDTO> buscarTreinoPorNome(
            @PathVariable UUID idUsuario,
            @RequestParam String nome) {

        return ResponseEntity.ok(
                treinoService.buscarTreinoPorNome(nome, idUsuario)
        );
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<TreinoResponseDTO>> listarTreinosPorUsuario(
            @PathVariable UUID idUsuario) {

        return ResponseEntity.ok(
                treinoService.listarTreinosPorUsuario(idUsuario)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<TreinoResponseDTO> atualizarTreino(
            @PathVariable UUID id,
            @Valid @RequestBody TreinoRequestDTO dto) {

        return ResponseEntity.ok(
                treinoService.atualizarTreino(id, dto)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirTreino(
            @PathVariable UUID id) {

        treinoService.excluirTreino(id);

        return ResponseEntity.noContent().build();
    }
}
