package com.joao.empresa.security;

import com.joao.empresa.model.Usuario;
import lombok.Getter;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

@Getter
public class UsuarioPrincipal extends User {

    private final Integer id;
    private final String versaoCredencial;

    public UsuarioPrincipal(Usuario usuario) {

        super(
                usuario.getEmail(),
                usuario.getSenhaHash(),
                List.of(
                        new SimpleGrantedAuthority(
                                "ROLE_" + usuario.getTipo().name()
                        )
                )
        );

        this.id = usuario.getId();
        this.versaoCredencial = usuario.getVersaoCredencial();
    }
}
