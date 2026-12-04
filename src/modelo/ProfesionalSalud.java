package modelo;

import excepciones.DniInvalidoException;
import java.time.LocalDate;

public class ProfesionalSalud extends Persona {

    private String especialidad;
    private String colegiatura;

    public ProfesionalSalud(String dni, String nombres, String apellidos,
                            LocalDate fechaNacimiento, String telefono,
                            String especialidad, String colegiatura) throws DniInvalidoException {
        super(dni, nombres, apellidos, fechaNacimiento, telefono);
        setEspecialidad(especialidad);
        setColegiatura(colegiatura);
    }
    public String getEspecialidad() {
        return especialidad;
    }
    public void setEspecialidad(String especialidad) {
        if (especialidad == null || especialidad.trim().isEmpty()) {
            throw new IllegalArgumentException("La especialidad no puede estar vacía");
        }
        this.especialidad = especialidad.trim();
    }
    public void setColegiatura(String colegiatura) {
        if (colegiatura == null || colegiatura.trim().isEmpty()) {
            throw new IllegalArgumentException("La colegiatura no puede estar vacía");
        }
        this.colegiatura = colegiatura.trim();
    }

    public String getColegiatura() {
        
        return colegiatura;
    }

    @Override
    public String mostrarResumen() {
        return "Profesional de Salud: " + getNombre() + ", DNI: " + obtenerDniEnmascarado() + ", Edad: " + getEdad() + ", Teléfono: " + getTelefono() + ", Especialidad: " + getEspecialidad() + ", Colegiatura: " + getColegiatura();
    }

}
