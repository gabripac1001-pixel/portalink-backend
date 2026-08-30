package com.portalink.security;

import com.portalink.usuario.Usuario;
import com.portalink.usuario.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Carga un usuario desde la base de datos a partir de su codigo institucional
 * y lo entrega en el formato que entiende Spring Security.
 */
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarios;

    public AppUserDetailsService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public UserDetails loadUserByUsername(String codigo) throws UsernameNotFoundException {
        Usuario u = usuarios.findByCodigo(codigo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + codigo));

        return new User(
                u.getCodigo(),
                u.getPasswordHash(),
                u.isActivo(),
                true, true, true,
                List.of(new SimpleGrantedAuthority("ROLE_" + u.getRol().name()))
        );
    }
}
