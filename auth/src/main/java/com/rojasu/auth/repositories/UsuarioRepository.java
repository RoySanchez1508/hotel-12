package com.rojasu.auth.repositories;

import com.rojasu.auth.entities.Usuario;
import com.rojasu.commons.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro);

    Optional<Usuario> findByUsernameIgnoreCaseAndEstadoRegistro(String username, EstadoRegistro estadoRegistro);

    boolean existsByUsernameIgnoreCaseAndEstadoRegistro(String username, EstadoRegistro estadoRegistro);

    boolean existsByUsernameIgnoreCaseAndEstadoRegistroAndIdNot(String username, EstadoRegistro estadoRegistro, Long id);

    java.util.List<Usuario> findByEstadoRegistro(EstadoRegistro estadoRegistro);
}
