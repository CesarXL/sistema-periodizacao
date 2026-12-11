
package com.system.system.service;

import com.system.system.dto.request.AlterarSenhaRequestDTO;
import com.system.system.dto.request.UsuarioRequestDTO;
import com.system.system.dto.request.UsuarioUpdateDTO;
import com.system.system.dto.response.UsuarioResponseDTO;

public interface UsuarioService {

    UsuarioResponseDTO buscarMeuUsuario();

    UsuarioResponseDTO cadastrarUsuario(UsuarioRequestDTO dto);

    UsuarioResponseDTO atualizarMeuUsuario(UsuarioUpdateDTO dto);

    void alterarMinhaSenha(AlterarSenhaRequestDTO dto);

    void deletarMinhaConta();
}
