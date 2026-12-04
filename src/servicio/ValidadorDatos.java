package servicio;

import excepciones.DniInvalidoException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public final class ValidadorDatos {

    public static final LocalTime HORA_INICIO_ATENCION = LocalTime.of(7, 30);
    public static final LocalTime HORA_FIN_ATENCION = LocalTime.of(13, 30);
    public static final int EDAD_MAXIMA_PERMITIDA = 120;

    public static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter FORMATO_FECHA_ENTRADA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter FORMATO_FECHA_SALIDA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ValidadorDatos() {}

    public static String validarDni(String dni) throws DniInvalidoException {
        if (dni == null || !dni.trim().matches("\\d{8}")) {
            throw new DniInvalidoException("El DNI debe tener exactamente 8 dígitos numéricos.");
        }
        return dni.trim();
    }

    public static String validarTextoObligatorio(String texto, String mensajeError) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(mensajeError);
        }
        return texto.trim();
    }

    public static String validarTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        return telefono.trim();
    }

    public static String validarTipoSeguro(String seguro) {
        if (seguro != null && seguro.trim().equalsIgnoreCase("SIS")) return "SIS";
        if (seguro != null && seguro.trim().equalsIgnoreCase("Particular")) return "Particular";
        throw new IllegalArgumentException("Solo se permite SIS o Particular.");
    }

    public static String validarFiltroSeguro(String seguro) {
        if (seguro != null && seguro.trim().equalsIgnoreCase("TODOS")) return "TODOS";
        return validarTipoSeguro(seguro);
    }

    public static LocalDate parsearFecha(String entrada) {
        if (entrada == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula.");
        }
        String normalizada = entrada.trim().replace('-', '/');
        try {
            return LocalDate.parse(normalizada, FORMATO_FECHA_ENTRADA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha inválida. Use DD/MM/AAAA o DD-MM-AAAA (ej. 20/08/2026).");
        }
    }

    public static LocalDate validarFechaNacimiento(String entrada) {
        LocalDate fecha = parsearFecha(entrada);
        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
        if (Period.between(fecha, LocalDate.now()).getYears() > EDAD_MAXIMA_PERMITIDA) {
            throw new IllegalArgumentException("La fecha de nacimiento excede el rango permitido.");
        }
        return fecha;
    }

    public static LocalDate validarFechaCita(String entrada) {
        LocalDate fecha = parsearFecha(entrada);
        if (fecha.isBefore(LocalDate.now())) {
            String hoy = LocalDate.now().format(FORMATO_FECHA_SALIDA);
            throw new IllegalArgumentException("La fecha de la cita no puede ser anterior al día de hoy (" + hoy + ").");
        }
        return fecha;
    }

    public static String validarHoraAtencion(String entrada) {
        String horaTexto = entrada == null ? "" : entrada.trim();
        if (!horaTexto.matches("\\d{2}:\\d{2}")) {
            throw new IllegalArgumentException("Formato de hora inválido. Use HH:mm (ej. 08:30).");
        }
        try {
            LocalTime hora = LocalTime.parse(horaTexto, FORMATO_HORA);
            if (hora.isBefore(HORA_INICIO_ATENCION) || hora.isAfter(HORA_FIN_ATENCION)) {
                throw new IllegalArgumentException("Hora fuera de atención (permitido: 07:30 a 13:30).");
            }
            return horaTexto;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Hora o minutos inválidos (horas 00-23, minutos 00-59).");
        }
    }
}