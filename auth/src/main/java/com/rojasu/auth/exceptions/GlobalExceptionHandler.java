package com.rojasu.auth.exceptions;

import com.rojasu.commons.exceptions.ConflictoException;
import com.rojasu.commons.exceptions.RecursoNoEncontradoException;
import com.rojasu.commons.exceptions.ServicioNoDisponibleException;
import feign.RetryableException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // -------- Nuestras execepciones -------

    // 404: el recurso no existe
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail handleNoEncontrado(RecursoNoEncontradoException e) {
        log.warn("No encontrado: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 400: el path variable no es del tipo esperado (ej: /pacientes/abc en lugar de un Long)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTipoInvalido(MethodArgumentTypeMismatchException e) {
        log.warn("Tipo inválido en '{}': {}", e.getName(), e.getValue());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "El parámetro '" + e.getName() + "' no es válido: " + e.getValue());
    }

    // 400: falló @Positive/@Min en un @PathVariable (la lanza el proxy de @Validated)
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleViolacionRestriccion(ConstraintViolationException e) {
        List<String> errores = e.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .toList();
        log.warn("Restricción violada: {}", errores);
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Uno o más parámetros no son válidos.");
        pd.setProperty("errores", errores);
        return pd;
    }

    // 400: el cliente mandó un dato inválido
    @ExceptionHandler(DatoInvalidoException.class)
    public ProblemDetail handleDatoInvalido(DatoInvalidoException e) {
        log.warn("Dato inválido: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // 409: regla de negocio violada (duplicado, etc.)
    @ExceptionHandler(ConflictoException.class)

    public ProblemDetail handleConflicto(ConflictoException e) {
        log.warn("Conflicto: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    // 409: la base de datos rechazó el dato (unique, foreign key...)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleIntegridad(DataIntegrityViolationException e) {
        log.warn("Integridad de datos: {}", e.getMostSpecificCause().getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "La operación viola una restricción de datos (duplicado o registro en uso).");
    }

    //401: credenciales incorrectas en /api/login (agragado a este proyecto)

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleCredenciales(BadCredentialsException e){
        log.warn("Login fallido: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Credenciales invalidas");
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ProblemDetail handleUsernameNotFoundException(UsernameNotFoundException e){
        log.warn("Usuario no encontrado: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
    // ---------- Validaciones (sobrescriben a la clase base) ----------

    
    // 400: falló @Valid en el @RequestBody cuando algo que tiene valid falla salen estas excepciones
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        List<String> errores = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Los datos enviados no son válidos.");
        pd.setProperty("errores", errores);
        return handleExceptionInternal(e, pd, headers, status, request);
    }

    // 400: falló @Positive, @Min... en un @PathVariable o @RequestParam Solo es en variables
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException e, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        List<String> errores = e.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .toList();
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Uno o más parámetros no son válidos.");
        pd.setProperty("errores", errores);
        return handleExceptionInternal(e, pd, headers, status, request);
    }

    @ExceptionHandler({ServicioNoDisponibleException.class, RetryableException.class})
    public ProblemDetail handleServicioNoDisponible(Exception e){
        log.error("Servicio remoto no disponible", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Un servicio requerido no esta disponible. Intente mas tarde");
    }

    // ---------- Red de seguridad ----------

    // 500: cualquier error que no previmos buenas practicas dejar esta excepcion al final
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneral(Exception e) {
        log.error("Error interno", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor. Contacte al administrador.");
    }
}
