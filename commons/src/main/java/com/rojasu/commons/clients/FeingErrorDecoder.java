package com.rojasu.commons.clients;

import com.rojasu.commons.exceptions.ConflictoException;
import com.rojasu.commons.exceptions.DatoInvalidoException;
import com.rojasu.commons.exceptions.RecursoNoEncontradoException;
import com.rojasu.commons.exceptions.ServicioNoDisponibleException;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;


//Se gestionan las excepciones de FEING
@Slf4j
public class FeingErrorDecoder implements ErrorDecoder {

    private static final String DETALLE_POR_DEFECTO = "Error en servicio remoto";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode (String methoKey, Response response){

        String detalle = extraerDetalle(response);
        log.warn("Error en {}: status={}, detalle{}", methoKey, response.status(), detalle);

        //Transforma una de Feing a nuestras excepciones
        return switch (response.status()){
            case 400 -> new DatoInvalidoException(detalle);
            case 404 -> new RecursoNoEncontradoException(detalle);
            case 409 -> new ConflictoException(detalle);
            case 502, 503, 504 -> new ServicioNoDisponibleException("El servicio remoto no esta disponible");

            default -> defaultDecoder.decode (methoKey, response);
        };
    }

    private String extraerDetalle(Response response) {
        if (response.body() == null)
            return DETALLE_POR_DEFECTO;

        try (InputStream body = response.body().asInputStream()) {
            JsonNode json = MAPPER.readTree(body);
            return json.path("detail")
                    .asText(DETALLE_POR_DEFECTO);
        } catch (Exception e) {
            return DETALLE_POR_DEFECTO;
        }
    }
}
