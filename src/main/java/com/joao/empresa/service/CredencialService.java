package com.joao.empresa.service;

import com.joao.empresa.model.Administrador;
import com.joao.empresa.model.Usuario;
import com.joao.empresa.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class CredencialService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void definirSenha(Integer usuarioId, String senha) {

        Usuario usuario = usuarioService.buscarPorId(usuarioId);

        validarNovaSenha(senha);

        usuario.definirSenhaHash(
                passwordEncoder.encode(senha)
        );
    }

    @Transactional
    public void alterarPropriaSenha(
            Integer usuarioId,
            String senhaAtual,
            String novaSenha
    ) {

        Usuario usuario = usuarioService.buscarPorId(usuarioId);

        if (senhaAtual.getBytes(StandardCharsets.UTF_8).length > 72
                || usuario.getSenhaHash() == null
                || !passwordEncoder.matches(
                senhaAtual,
                usuario.getSenhaHash()
        )) {

            throw new IllegalArgumentException(
                    "A senha atual está incorreta."
            );
        }

        validarNovaSenha(novaSenha);

        usuario.definirSenhaHash(
                passwordEncoder.encode(novaSenha)
        );
    }

    @Transactional
    public void inicializarAdministrador(
            String email,
            String senha
    ) {

        Usuario existente = usuarioRepository
                .findByEmail(email)
                .orElse(null);

        if (existente != null) {

            if (!(existente instanceof Administrador)) {

                throw new IllegalStateException(
                        "O e-mail inicial não pertence a um administrador."
                );
            }

            // Nunca sobrescreve uma credencial existente.
            if (existente.getSenhaHash() != null) {
                return;
            }

            validarNovaSenha(senha);

            existente.definirSenhaHash(
                    passwordEncoder.encode(senha)
            );

            return;
        }

        validarNovaSenha(senha);

        Administrador administrador = new Administrador(
                "Administrador inicial",
                email,
                "Administração"
        );

        administrador.definirSenhaHash(
                passwordEncoder.encode(senha)
        );

        usuarioRepository.save(administrador);
    }

    private void validarNovaSenha(String senha) {

        if (senha == null || senha.isBlank()
                || senha.length() < 12
                || senha.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "A senha deve ter pelo menos 12 caracteres "
                            + "e no máximo 72 bytes."
            );
        }
    }
}