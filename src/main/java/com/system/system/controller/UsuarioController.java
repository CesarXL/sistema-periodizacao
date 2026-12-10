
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

import java.util.UUID;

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

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarUsuarioPorId(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                usuarioService.buscarUsuarioPorId(id)
        );
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UsuarioResponseDTO> buscarUsuarioPorEmail(
            @PathVariable String email) {

        return ResponseEntity.ok(
                usuarioService.buscarUsuarioPorEmail(email)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> atualizarUsuario(
            @PathVariable UUID id,
            @Valid @RequestBody UsuarioUpdateDTO dto) {

        return ResponseEntity.ok(
                usuarioService.atualizarUsuario(id, dto)
        );
    }

    @PutMapping("/{idUsuario}/senha")
    public ResponseEntity<Void> alterarSenha(
            @PathVariable UUID idUsuario,
            @Valid @RequestBody AlterarSenhaRequestDTO dto) {

        usuarioService.alterarSenha(idUsuario, dto);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarUsuario(
            @PathVariable UUID id) {

        usuarioService.deletarUsuario(id);

        return ResponseEntity.noContent().build();
    }
}
