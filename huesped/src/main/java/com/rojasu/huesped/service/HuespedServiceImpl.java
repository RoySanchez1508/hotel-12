package com.rojasu.huesped.service;

import com.rojasu.commons.dto.HuespedRequest;
import com.rojasu.commons.dto.HuespedResponse;
import com.rojasu.commons.exceptions.ConflictoException;
import com.rojasu.commons.exceptions.RecursoNoEncontradoException;
import com.rojasu.huesped.entity.Huesped;
import com.rojasu.huesped.mapper.HuespedMapper;
import com.rojasu.huesped.repository.HuespedRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class HuespedServiceImpl implements HuespedService {

    private final HuespedRepository repository;
    private final HuespedMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<HuespedResponse> listar() {
        return repository.findAll().stream()
                .map(mapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HuespedResponse obtenerPorId(Long id) {
        return mapper.entidadAResponse(buscarEntidad(id));
    }

    @Override
    public HuespedResponse registrar(HuespedRequest request) {
        if (repository.existsByDni(request.dni()))
            throw new ConflictoException("Ya existe un huésped registrado con el DNI: " + request.dni());

        Huesped huesped = mapper.requestAEntidad(request);
        return mapper.entidadAResponse(repository.save(huesped));
    }

    @Override
    public HuespedResponse actualizar(HuespedRequest request, Long id) {
        Huesped huesped = buscarEntidad(id);

        repository.findByDni(request.dni())
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new ConflictoException("El DNI: " + request.dni() + " ya pertenece a otro huésped.");
                });

        huesped.setNombres(request.nombres());
        huesped.setApellidos(request.apellidos());
        huesped.setDni(request.dni());
        huesped.setCorreo(request.correo());
        huesped.setTelefono(request.telefono());
        huesped.setFechaNacimiento(request.fechaNacimiento());

        return mapper.entidadAResponse(repository.save(huesped));
    }

    @Override
    public void eliminar(Long id) {
        repository.delete(buscarEntidad(id));
    }

    private Huesped buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Huésped no encontrado con id: " + id));
    }
}
