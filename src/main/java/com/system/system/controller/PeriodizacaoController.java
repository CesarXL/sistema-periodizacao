package com.system.system.controller;

import com.system.system.dto.request.PeriodizacaoRequestDTO;
import com.system.system.dto.response.PeriodizacaoResponseDTO;
import com.system.system.service.PeriodizacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/periodizacoes")
@RequiredArgsConstructor
public class PeriodizacaoController {

    private final PeriodizacaoService periodizacaoService;

    @GetMapping
    public ResponseEntity<List<PeriodizacaoResponseDTO>> listarPorUsuario(
            @RequestParam UUID idUsuario) {

        return ResponseEntity.ok(
                periodizacaoService.listarPeriodizacoesPorUsuario(idUsuario)
        );
    }

    @GetMapping("/{idPeriodizacao}")
    public ResponseEntity<PeriodizacaoResponseDTO> buscarPorId(
            @PathVariable UUID idPeriodizacao) {

        return periodizacaoService.buscarPeriodizacaoPorId(idPeriodizacao)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/buscar")
    public ResponseEntity<PeriodizacaoResponseDTO> buscarPorNome(
            @RequestParam String nome,
            @RequestParam UUID idUsuario) {

        return periodizacaoService.buscarPeriodizacaoPorNome(nome, idUsuario)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PeriodizacaoResponseDTO> cadastrarPeriodizacao(
            @Valid @RequestBody PeriodizacaoRequestDTO dto) {

        PeriodizacaoResponseDTO periodizacao =
                periodizacaoService.cadastrarPeriodizacao(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(periodizacao);
    }

    @PutMapping("/{idPeriodizacao}")
    public ResponseEntity<PeriodizacaoResponseDTO> atualizarPeriodizacao(
            @PathVariable UUID idPeriodizacao,
            @Valid @RequestBody PeriodizacaoRequestDTO dto) {

        return ResponseEntity.ok(
                periodizacaoService.atualizarPeriodizacao(idPeriodizacao, dto)
        );
    }

    @DeleteMapping("/{idPeriodizacao}")
    public ResponseEntity<Void> excluirPeriodizacao(
            @PathVariable UUID idPeriodizacao) {

        periodizacaoService.excluirPeriodizacao(idPeriodizacao);
        return ResponseEntity.noContent().build();
    }
}
