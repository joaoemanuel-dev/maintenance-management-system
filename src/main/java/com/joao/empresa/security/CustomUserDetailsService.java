package com.joao.empresa.security;

import com.joao.empresa.model.Usuario;
import com.joao.empresa.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String email) {

        Usuario usuario = usuarioRepository.findByEmail(email)

                .filter(u -> u.getSenhaHash() != null
                        && u.getVersaoCredencial() != null)

                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Credenciais inválidas."
                        )
                );

        return new UsuarioPrincipal(usuario);
    }
}

