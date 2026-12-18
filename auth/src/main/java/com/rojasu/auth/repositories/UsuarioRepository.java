package com.rojasu.auth.repositories;

import com.rojasu.auth.entities.Usuario;
import com.rojasu.commons.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    // Prompt §8.B: unicidad comparando sin distinguir mayusculas y solo entre ACTIVOS
    Optional<Usuario> findByUsernameIgnoreCaseAndEstadoRegistro(String username, EstadoRegistro estado);

    boolean existsByUsernameIgnoreCaseAndEstadoRegistro(String username, EstadoRegistro estado);

    // PDF §6.1: los endpoints de usuarios son por ID; un ELIMINADO se trata como inexistente (404)
    Optional<Usuario> findByIdAndEstadoRegistro(Long id, EstadoRegistro estado);

    List<Usuario> findByEstadoRegistro(EstadoRegistro estado);

    // Prompt §9.A: no permitir eliminar al ultimo ADMIN activo
    long countByRoles_NombreAndEstadoRegistro(String nombreRol, EstadoRegistro estado);
}
