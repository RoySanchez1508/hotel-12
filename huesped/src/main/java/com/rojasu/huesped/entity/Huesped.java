package com.rojasu.huesped.entity;

import com.rojasu.commons.enums.EstadoRegistro;
import com.rojasu.commons.enums.TipoDocumento;
import com.rojasu.commons.exceptions.ConflictoException;
import com.rojasu.commons.exceptions.DatoInvalidoException;
import com.rojasu.commons.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Locale;

@Entity
@Table(name = "HUESPED")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
public class Huesped {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HUESPED")
    private Long id;

    @Column(name = "NOMBRE", length = 50, nullable = false)
    private String nombre;

    @Column(name = "APELLIDO_PATERNO", length = 50, nullable = false)
    private String apellidoPaterno;

    @Column(name = "APELLIDO_MATERNO", length = 50, nullable = false)
    private String apellidoMaterno;

    @Column(name = "EMAIL", length = 100, nullable = false)
    private String email;

    @Column(name = "TELEFONO", length = 10, nullable = false)
    private String telefono;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO_DOCUMENTO", length = 20, nullable = false)
    private TipoDocumento tipoDocumento;

    @Column(name = "NUMERO_DOCUMENTO", length = 20, nullable = false)
    private String numeroDocumento;

    @Column(name = "NACIONALIDAD", length = 50, nullable = false)
    private String nacionalidad;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO_REGISTRO", nullable = false)
    private EstadoRegistro estadoRegistro;

    public String obtenerNombreCompleto() {
        return String.join(" ", nombre, apellidoPaterno, apellidoMaterno);
    }

    public static void validarDatos(String nombre, String apellidoPaterno, String apellidoMaterno,
                                    String email, String telefono, TipoDocumento tipoDocumento,
                                    String numeroDocumento, String nacionalidad) {
        StringCustomUtils.validarTamanio(nombre == null ? null : nombre.trim(), 2, 50,
                "El nombre es requerido y debe tener entre 1 y 50 caracteres");
        StringCustomUtils.validarTamanio(apellidoPaterno == null ? null : apellidoPaterno.trim(), 2, 50,
                "El apellido paterno es requerido y debe tener entre 1 y 50 caracteres");
        StringCustomUtils.validarTamanio(apellidoMaterno == null ? null : apellidoMaterno.trim(), 2, 50,
                "El apellido materno es requerido y debe tener entre 1 y 50 caracteres");
        StringCustomUtils.validarEmail(email == null ? null : email.trim(),
                "El email es requerido y debe tener un formato válido");
        StringCustomUtils.validarTelefono(telefono,
                "El teléfono es requerido y debe contener exactamente 10 dígitos (0-9)");

        if (tipoDocumento == null)
            throw new DatoInvalidoException("El tipo de documento es requerido");

        StringCustomUtils.validarTamanio(numeroDocumento == null ? null : numeroDocumento.trim(), 8, 20,
                "El número de documento es requerido y debe tener entre 1 y 20 caracteres");
        StringCustomUtils.validarTamanio(nacionalidad == null ? null : nacionalidad.trim(), 1, 50,
                "La nacionalidad es requerida y debe tener entre 1 y 50 caracteres");
    }

    private void validarNoEliminado() {
        if (this.estadoRegistro == EstadoRegistro.ELIMINADO)
            throw new ConflictoException("El huésped ya está eliminado");
    }

    public void eliminar() {
        validarNoEliminado();
        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }

    public void actualizar(String nombre, String apellidoPaterno, String apellidoMaterno,
                           String email, String telefono, TipoDocumento tipoDocumento,
                           String numeroDocumento, String nacionalidad) {
        validarNoEliminado();
        validarDatos(nombre, apellidoPaterno, apellidoMaterno, email, telefono,
                tipoDocumento, numeroDocumento, nacionalidad);

        this.nombre = nombre.trim();
        this.apellidoPaterno = apellidoPaterno.trim();
        this.apellidoMaterno = apellidoMaterno.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.telefono = telefono.trim();
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento.trim();
        this.nacionalidad = nacionalidad.trim();
    }

    public static Huesped crear(String nombre, String apellidoPaterno, String apellidoMaterno,
                                String email, String telefono, TipoDocumento tipoDocumento,
                                String numeroDocumento, String nacionalidad) {
        validarDatos(nombre, apellidoPaterno, apellidoMaterno, email, telefono,
                tipoDocumento, numeroDocumento, nacionalidad);

        return Huesped.builder()
                .nombre(nombre.trim())
                .apellidoPaterno(apellidoPaterno.trim())
                .apellidoMaterno(apellidoMaterno.trim())
                .email(email.trim().toLowerCase(Locale.ROOT))
                .telefono(telefono.trim())
                .tipoDocumento(tipoDocumento)
                .numeroDocumento(numeroDocumento.trim())
                .nacionalidad(nacionalidad.trim())
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }
}
