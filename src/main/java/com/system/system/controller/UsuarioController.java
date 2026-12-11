package com.system.system.controller;

import com.system.system.dto.request.AlterarSenhaRequestDTO;
import com.system.system.dto.request.UsuarioRequestDTO;
import com.system.system.dto.request.UsuarioUpdateDTO;
import com.system.system.dto.response.UsuarioResponseDTO;
import com.system.system.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> cadastrarUsuario(
            @Valid @RequestBody UsuarioRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuarioService.cadastrarUsuario(dto));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> buscarMeuUsuario() {

        return ResponseEntity.ok(
                usuarioService.buscarMeuUsuario()
        );
    }

    @PutMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> atualizarMeuUsuario(
            @Valid @RequestBody UsuarioUpdateDTO dto) {

        return ResponseEntity.ok(
                usuarioService.atualizarMeuUsuario(dto)
        );
    }

    @PutMapping("/me/senha")
    public ResponseEntity<Void> alterarMinhaSenha(
            @Valid @RequestBody AlterarSenhaRequestDTO dto) {

        usuarioService.alterarMinhaSenha(dto);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deletarMinhaConta() {

        usuarioService.deletarMinhaConta();

        return ResponseEntity.noContent().build();
    }
}
