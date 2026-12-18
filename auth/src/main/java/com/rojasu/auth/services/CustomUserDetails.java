package com.rojasu.auth.services;

import com.rojasu.auth.entities.Usuario;
import com.rojasu.auth.repositories.UsuarioRepository;
import com.rojasu.commons.enums.EstadoRegistro;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Slf4j
public class CustomUserDetails implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("Buscando usuario {}", username);

        // §9.A: un usuario ELIMINADO no puede autenticarse. El mismo error generico
        // no revela si el username existe o no.
        Usuario usuario = usuarioRepository
                .findByUsernameIgnoreCaseAndEstadoRegistro(username, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario " + username + " no encontrado"));

        // Cada Rol (ej. "ROLE_ADMIN") se convierte en una autoridad de Spring Security.
        return new User(
                usuario.getUsername(),
                usuario.getPassword(), // hash BCrypt; Spring lo compara, nunca lo desencripta
                usuario.getRoles().stream()
                        .map(rol -> new SimpleGrantedAuthority(rol.getNombre()))
                        .collect(Collectors.toSet())
        );
    }
}
