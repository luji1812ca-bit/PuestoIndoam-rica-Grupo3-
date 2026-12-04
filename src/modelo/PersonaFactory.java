package modelo;

import excepciones.DniInvalidoException;
import java.time.LocalDate;

public class PersonaFactory {

   public static Persona crearPersona(String tipo, String dni, String nombres,
                                       String apellidos, LocalDate fechaNacimiento,
                                       String telefono) throws DniInvalidoException {
        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar el tipo de persona (PACIENTE o PROFESIONAL).");
        }

        return switch (tipo.trim().toUpperCase()) {
            case "PACIENTE" -> new Paciente(dni, nombres, apellidos, fechaNacimiento, telefono, "SIS");
            case "PROFESIONAL" -> new ProfesionalSalud(dni, nombres, apellidos, fechaNacimiento, telefono, "Medicina General", "CMP-PENDIENTE");
            default -> throw new IllegalArgumentException("Tipo de persona no reconocido: " + tipo);
        };
    }
}
