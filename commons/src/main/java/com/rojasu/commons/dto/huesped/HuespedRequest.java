package com.rojasu.commons.dto.huesped;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos necesarios para registrar un huesped")
public record HuespedRequest(

        @Schema(description = "Nombre del huesped", example = "Alan")
        @NotBlank(message = "El nombre del huesped es requerido")
        @Size(min =1 , max=50, message = "El nombre debe tener entre 1 y 50 caracteres")
        String nombre,

        @Schema(description = "Apellido paterno del huesped", example = "Martínez")
        @NotBlank(message = "El apellido paterno es requerido")
        @Size(min =1 , max=50, message = "El apellido paterno debe tener entre 1 y 50 caracteres")
        String apellidoPaterno,

        @Schema(description = "Apellido Materno del huesped", example = "Magaña")
        @NotBlank(message = "El Apellido Materno es requerido")
        @Size(min =1 , max=50, message = "El apellido materno debe tener entre 1 y 50 caracteres")
        String apellidoMaterno,

        @Schema(description = "Email del huesped", example = "AlanMartinez@example.com")
        @NotBlank(message = "El Email es requerido")
        @Size(min =1 , max=100, message = "El email debe tener entre 1 y 100 caracteres")
        String email,

        @Schema(description = "Telefono del huesped", example = "5563622995")
        @NotBlank(message = "El Telelfono es requerido")
        @Pattern(regexp = "^[0-9]{10}$", message = "El teléfono debe contener solo 10 dígitos numéricos")
        String telefono,

        @Schema(description = "Tipo de Documento ", example = "INE")
        @NotBlank(message = "El tipo de documento es requerido")
        @Size(min = 1, max = 20,
                message = "El tipo de documento debe tener entre máximo 20 caracteres")
        String tipoDeDocumento,

        @Schema(description = "Numero de Documento ", example = "1234567890123")
        @NotBlank(message = "El numero de documento es requerido")
        @Size(min = 1, max = 20,
                message = "El numero de documento debe tener entre máximo 20 caracteres")
        String numeroDeDocumento,

        @Schema(description = "Nacionalidad", example = "Mexicana")
        @NotBlank(message = "La nacionalidad es requerida")
        @Size(min = 1,max = 50,message = "la nacionalidad debe tener entre 1 y 50 caractere")
        String nacionalidad

) { }
