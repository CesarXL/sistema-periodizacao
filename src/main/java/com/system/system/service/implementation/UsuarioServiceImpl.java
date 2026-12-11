package com.system.system.service.implementation;

import com.system.system.dto.request.AlterarSenhaRequestDTO;
import com.system.system.dto.request.UsuarioRequestDTO;
import com.system.system.dto.request.UsuarioUpdateDTO;
import com.system.system.dto.response.UsuarioResponseDTO;
import com.system.system.entity.Usuario;
import com.system.system.exception.ResourceAlreadyExistsException;
import com.system.system.exception.ResourceNotFoundException;
import com.system.system.repository.UsuarioRepository;
import com.system.system.security.UsuarioAutenticadoService;
import com.system.system.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarMeuUsuario() {

        Usuario usuario = buscarUsuarioAutenticado();

        return converterParaDTO(usuario);
    }

    @Override
    @Transactional
    public UsuarioResponseDTO cadastrarUsuario(UsuarioRequestDTO dto) {

        String email = normalizarEmail(dto.email());

        if (usuarioRepository.existsByEmail(email)) {
            throw new ResourceAlreadyExistsException(
                    "Este email já está cadastrado."
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNome(dto.nome().trim());
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(dto.senha()));

        Usuario salvo = usuarioRepository.save(usuario);

        return converterParaDTO(salvo);
    }

    @Override
    @Transactional
    public UsuarioResponseDTO atualizarMeuUsuario(UsuarioUpdateDTO dto) {

        Usuario usuario = buscarUsuarioAutenticado();

        String email = normalizarEmail(dto.email());

        if (usuarioRepository.existsByEmailAndIdUsuarioNot(
                email, usuario.getIdUsuario())) {

            throw new ResourceAlreadyExistsException(
                    "Este email já está sendo utilizado por outro usuário."
            );
        }

        usuario.setNome(dto.nome().trim());
        usuario.setEmail(email);

        Usuario atualizado = usuarioRepository.save(usuario);

        return converterParaDTO(atualizado);
    }

    @Override
    @Transactional
    public void alterarMinhaSenha(AlterarSenhaRequestDTO dto) {

        Usuario usuario = buscarUsuarioAutenticado();

        if (!passwordEncoder.matches(dto.senhaAtual(), usuario.getSenha())) {
            throw new IllegalArgumentException("Senha atual incorreta!");
        }

        usuario.setSenha(passwordEncoder.encode(dto.novaSenha()));

        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void deletarMinhaConta() {

        Usuario usuario = buscarUsuarioAutenticado();

        usuarioRepository.delete(usuario);
    }

    private Usuario buscarUsuarioAutenticado() {

        UUID idUsuario =
                usuarioAutenticadoService.getIdUsuarioAutenticado();

        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado."
                ));
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private UsuarioResponseDTO converterParaDTO(Usuario usuario) {

        return new UsuarioResponseDTO(
                usuario.getIdUsuario(),
                usuario.getNome(),
                usuario.getEmail()
        );
    }
}
