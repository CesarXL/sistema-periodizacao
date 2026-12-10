package com.system.system.controller;

import com.system.system.dto.request.PeriodizacaoTreinoRequestDTO;
import com.system.system.dto.request.PeriodizacaoTreinoStatusRequestDTO;
import com.system.system.dto.response.PeriodizacaoCalendarioResponseDTO;
import com.system.system.dto.response.PeriodizacaoResponseDTO;
import com.system.system.dto.response.PeriodizacaoTreinoResponseDTO;
import com.system.system.service.PeriodizacaoTreinoService;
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
public class PeriodizacaoTreinoController {

    private final PeriodizacaoTreinoService periodizacaoTreinoService;

    @GetMapping("/{idPeriodizacao}/treinos")
    public ResponseEntity<List<PeriodizacaoTreinoResponseDTO>> listarTreinosPorPeriodizacao(
            @PathVariable UUID idPeriodizacao) {

        return ResponseEntity.ok(
                periodizacaoTreinoService.listarTreinosPorPeriodizacao(idPeriodizacao)
        );
    }

    @GetMapping("/treinos/{idTreino}")
    public ResponseEntity<List<PeriodizacaoTreinoResponseDTO>> listarOcorrenciasPorTreino(
            @PathVariable UUID idTreino) {

        return ResponseEntity.ok(
                periodizacaoTreinoService.listarOcorrenciasPorTreino(idTreino)
        );
    }

    @PostMapping("/treinos")
    public ResponseEntity<PeriodizacaoTreinoResponseDTO> adicionarTreinoNaPeriodizacao(
            @Valid @RequestBody PeriodizacaoTreinoRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(periodizacaoTreinoService.adicionarTreinoNaPeriodizacao(dto));
    }

    @PutMapping("/treinos/{idPeriodizacaoTreino}/status")
    public ResponseEntity<PeriodizacaoTreinoResponseDTO> atualizarStatus(
            @PathVariable UUID idPeriodizacaoTreino,
            @Valid @RequestBody PeriodizacaoTreinoStatusRequestDTO dto) {

        return ResponseEntity.ok(
                periodizacaoTreinoService.atualizarStatus(idPeriodizacaoTreino, dto)
        );
    }

    @GetMapping("/{idPeriodizacao}/calendario")
    public ResponseEntity<List<PeriodizacaoCalendarioResponseDTO>> gerarCalendario(
            @PathVariable UUID idPeriodizacao) {

        return ResponseEntity.ok(
                periodizacaoTreinoService.gerarCalendario(idPeriodizacao)
        );
    }
}
