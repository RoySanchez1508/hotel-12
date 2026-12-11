package com.rojasu.commons.utils;

import com.rojasu.commons.exceptions.DatoInvalidoException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class StringCustomUtils {

    private static final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String localDateString(LocalDate fecha){
        return fecha == null ? null : fecha.format(formato);
    }

    public static void validarTelefono(String telefono, String mensaje) {

        validarNoVacio(telefono, mensaje);

        if (!telefono.matches("^[0-9]{10}$")) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static void validarEmail(String email, String mensaje) {

        validarTamanio(email, 5, 100, mensaje);

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static <T> void validarNoVacio(T texto, String mensaje){
        if (texto == null)
            throw new DatoInvalidoException(mensaje);
    }

    public static void validarTamanio(String texto, Integer min, Integer max, String mensaje){

        validarNoVacio(texto, mensaje);

        if(texto.length() < min || texto.length() > max)
            throw new DatoInvalidoException(mensaje);
    }

    public static String normalizarTexto(String texto){
        return texto.toLowerCase()
                .replace("á", "a").replace("é","e")
                .replace("í", "i").replace("ó","o")
                .replace("ú", "u").replace("ü","u")
                .replace("ñ", "n");
    }
}
