package com.rojasu.huesped.service;

import com.rojasu.commons.dto.huesped.HuespedRequest;
import com.rojasu.commons.dto.huesped.HuespedResponse;
import com.rojasu.commons.enums.EstadoRegistro;
import com.rojasu.commons.enums.TipoDocumento;
import com.rojasu.commons.exceptions.ConflictoException;
import com.rojasu.commons.exceptions.DatoInvalidoException;
import com.rojasu.commons.exceptions.RecursoNoEncontradoException;
import com.rojasu.commons.utils.StringCustomUtils;
import com.rojasu.huesped.client.ReservasClient;
import com.rojasu.huesped.entity.Huesped;
import com.rojasu.huesped.mapper.HuespedMapper;
import com.rojasu.huesped.repository.HuespedRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class HuespedServiceImpl implements HuespedService {

    private final HuespedRepository huespedRepository;
    private final HuespedMapper huespedMapper;
    private final ReservasClient reservasClient;

    @Override
    @Transactional(readOnly = true)
    public List<HuespedResponse> listar() {
        log.info("Listando huéspedes activos");
        return huespedRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(huespedMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HuespedResponse obtenerPorId(Long id) {
        return huespedMapper.entidadAResponse(obtenerHuespedActivoPorId(id));
    }

    @Override
    @Transactional(readOnly = true)
    public HuespedResponse obtenerHuespedPorIdSinEstado(Long id) {
        log.info("Buscando huésped por id sin filtrar estado: {}", id);
        Huesped huesped = huespedRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Huésped no encontrado con id: " + id));
        return huespedMapper.entidadAResponse(huesped);
    }

    @Override
    public HuespedResponse registrar(HuespedRequest request) {
        validarRequest(request);
        validarLongitudesDeNegocio(request);
        validarDatosUnicos(request, convertirTipoDocumento(request.tipoDeDocumento()));

        Huesped huesped = huespedMapper.requestAEntidad(request);
        huespedRepository.saveAndFlush(huesped);

        log.info("Huésped registrado con id: {}", huesped.getId());
        return huespedMapper.entidadAResponse(huesped);
    }

    @Override
    public HuespedResponse actualizar(HuespedRequest request, Long id) {
        validarRequest(request);
        validarLongitudesDeNegocio(request);
        Huesped huesped = obtenerHuespedActivoPorId(id);
        TipoDocumento tipoDocumento = convertirTipoDocumento(request.tipoDeDocumento());
        validarCambiosUnicos(request, tipoDocumento, id);

        log.info("Actualizando huésped activo con id: {}", id);
        huesped.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.email(),
                request.telefono(),
                tipoDocumento,
                request.numeroDeDocumento(),
                request.nacionalidad());

        huespedRepository.saveAndFlush(huesped);
        return huespedMapper.entidadAResponse(huesped);
    }

    @Override
    public void eliminar(Long id) {
        Huesped huesped = obtenerHuespedActivoPorId(id);
        validarSinReservasVigentes(id);

        log.info("Eliminando huésped activo con id: {}", id);
        huesped.eliminar();
        huespedRepository.saveAndFlush(huesped);
    }

    private void validarSinReservasVigentes(Long idHuesped) {
        log.info("Validando que el huésped {} no tenga reservas CONFIRMADA o EN_CURSO", idHuesped);
        if (reservasClient.huespedTieneReservasActivas(idHuesped)) {
            throw new ConflictoException(
                    "No se puede eliminar al huésped porque tiene reservas en estado CONFIRMADA o EN_CURSO");
        }
    }

    private Huesped obtenerHuespedActivoPorId(Long id) {
        return huespedRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Huésped activo no encontrado con id: " + id));
    }

    private void validarDatosUnicos(HuespedRequest request, TipoDocumento tipoDocumento) {
        String email = request.email().trim().toLowerCase();
        String telefono = normalizarTelefono(request.telefono());
        String numeroDocumento = request.numeroDeDocumento().trim();

        if (huespedRepository.existsByEmailIgnoreCaseAndEstadoRegistro(email, EstadoRegistro.ACTIVO))
            throw new ConflictoException("Ya existe un huésped activo con el email: " + email);

        if (huespedRepository.existsByTelefonoAndEstadoRegistro(telefono, EstadoRegistro.ACTIVO))
            throw new ConflictoException("Ya existe un huésped activo con el teléfono: " + telefono);

        if (huespedRepository.existsByTipoDocumentoAndNumeroDocumentoIgnoreCaseAndEstadoRegistro(
                tipoDocumento, numeroDocumento, EstadoRegistro.ACTIVO))
            throw new ConflictoException("Ya existe un huésped activo con ese tipo y número de documento");
    }

    private void validarCambiosUnicos(HuespedRequest request, TipoDocumento tipoDocumento, Long id) {
        String email = request.email().trim().toLowerCase();
        String telefono = normalizarTelefono(request.telefono());
        String numeroDocumento = request.numeroDeDocumento().trim();

        if (huespedRepository.existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
                email, EstadoRegistro.ACTIVO, id))
            throw new ConflictoException("Ya existe otro huésped activo con el email: " + email);

        if (huespedRepository.existsByTelefonoAndEstadoRegistroAndIdNot(
                telefono, EstadoRegistro.ACTIVO, id))
            throw new ConflictoException("Ya existe otro huésped activo con el teléfono: " + telefono);

        if (huespedRepository.existsByTipoDocumentoAndNumeroDocumentoIgnoreCaseAndEstadoRegistroAndIdNot(
                tipoDocumento, numeroDocumento, EstadoRegistro.ACTIVO, id))
            throw new ConflictoException("Ya existe otro huésped activo con ese tipo y número de documento");
    }

    private void validarRequest(HuespedRequest request) {
        if (request == null)
            throw new DatoInvalidoException("Los datos del huésped son requeridos");
    }

    private void validarLongitudesDeNegocio(HuespedRequest request) {
        StringCustomUtils.validarTamanio(request.nombre(), 2, 50,
                "El nombre debe tener entre 2 y 50 caracteres");
        StringCustomUtils.validarTamanio(request.apellidoPaterno(), 2, 50,
                "El apellido paterno debe tener entre 2 y 50 caracteres");
        StringCustomUtils.validarTamanio(request.apellidoMaterno(), 2, 50,
                "El apellido materno debe tener entre 2 y 50 caracteres");
        StringCustomUtils.validarTamanio(request.numeroDeDocumento(), 8, 20,
                "El número de documento debe tener entre 8 y 20 caracteres");
    }

    // §5.2: normalizar telefono conservando unicamente digitos antes de comparar
    private String normalizarTelefono(String telefono) {
        return telefono == null ? null : telefono.replaceAll("\\D", "");
    }

    private TipoDocumento convertirTipoDocumento(String tipoDocumento) {
        if (tipoDocumento == null || tipoDocumento.isBlank())
            throw new DatoInvalidoException("El tipo de documento es requerido");

        try {
            return TipoDocumento.valueOf(tipoDocumento.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new DatoInvalidoException("Tipo de documento no válido: " + tipoDocumento);
        }
    }
}
