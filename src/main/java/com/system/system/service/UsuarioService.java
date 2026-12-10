
package com.system.system.service;

import com.system.system.dto.request.AlterarSenhaRequestDTO;
import com.system.system.dto.request.UsuarioRequestDTO;
import com.system.system.dto.request.UsuarioUpdateDTO;
import com.system.system.dto.response.UsuarioResponseDTO;

import java.util.UUID;

public interface UsuarioService {

    UsuarioResponseDTO buscarUsuarioPorId(UUID idUsuario);

    UsuarioResponseDTO buscarUsuarioPorEmail(String email);

    UsuarioResponseDTO cadastrarUsuario(UsuarioRequestDTO dto);

    UsuarioResponseDTO atualizarUsuario(
            UUID idUsuario,
            UsuarioUpdateDTO dto
    );


    void alterarSenha(UUID idUsuario, AlterarSenhaRequestDTO dto);


    void deletarUsuario(UUID idUsuario);
}
