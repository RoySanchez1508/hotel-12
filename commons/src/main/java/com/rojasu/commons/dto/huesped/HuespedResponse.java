package com.rojasu.commons.dto.huesped;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informacion de un huesped")
public record HuespedResponse(
        @Schema(description = "Identificador único del husped", example = "1")
        Long id,

        @Schema(description = "Nombre del huesped", example = "Alan")
        String nombre,

        @Schema(description = "Apellido paterno del huesped", example = "Martinez")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del huesped", example = "Magaña")
        String apellidoMaterno,

        @Schema(description = "Correo electrónico del huesped", example = "AlanMartinez@example.com")
        String email,

        @Schema(description = "Número telefónico de contacto del huesped", example = "5563622995")
        String telefono,

        @Schema(description = "Tipo de documento del huesped ", example = "INE")
        String tipoDeDocumento,

        @Schema(description = "Numero de documento del huesped ", example = "1234567890123")
        String numeroDeDocumento,

        @Schema(description = "Nacionalidad del huesped", example = "Mexicana")
        String nacionalidad,

        @Schema(description = "Estado Registro",example = "Activo")
        String estadoRegistro
) {
}
