package com.rojasu.huesped.repository;

import com.rojasu.commons.enums.EstadoRegistro;
import com.rojasu.commons.enums.TipoDocumento;
import com.rojasu.huesped.entity.Huesped;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HuespedRepository extends JpaRepository<Huesped, Long> {

    List<Huesped> findByEstadoRegistro(EstadoRegistro estadoRegistro);

    Optional<Huesped> findByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro);

    boolean existsByEmailIgnoreCaseAndEstadoRegistro(String email, EstadoRegistro estadoRegistro);

    boolean existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
            String email, EstadoRegistro estadoRegistro, Long id);

    boolean existsByTelefonoAndEstadoRegistro(String telefono, EstadoRegistro estadoRegistro);

    boolean existsByTelefonoAndEstadoRegistroAndIdNot(
            String telefono, EstadoRegistro estadoRegistro, Long id);

    boolean existsByTipoDocumentoAndNumeroDocumentoIgnoreCaseAndEstadoRegistro(
            TipoDocumento tipoDocumento, String numeroDocumento, EstadoRegistro estadoRegistro);

    boolean existsByTipoDocumentoAndNumeroDocumentoIgnoreCaseAndEstadoRegistroAndIdNot(
            TipoDocumento tipoDocumento, String numeroDocumento, EstadoRegistro estadoRegistro, Long id);
}
