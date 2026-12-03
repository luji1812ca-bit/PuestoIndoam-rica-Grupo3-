package modelo;

import excepciones.DniInvalidoException;
import java.time.LocalDate;
import java.time.Period;

public abstract class Persona {
    private String dni;
    private String nombre;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String telefono;

    public Persona(String dni, String nombre, String apellidos, LocalDate fechaNacimiento, String telefono) throws DniInvalidoException {
        this.setDni(dni);
        this.setNombre(nombre);
        this.setApellidos(apellidos);
        this.setFechaNacimiento(fechaNacimiento);
        this.setTelefono(telefono);
    }

    public String getDni() {
        return dni;
    }
    
    public void setDni(String dni) {
        if(dni == null || !dni.matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe tener exactamente 8 números");
        }
        this.dni = dni;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        if(nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }
    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        if(apellidos == null || apellidos.trim().isEmpty()) {
            throw new IllegalArgumentException("Los apellidos no pueden estar vacíos");
        }
        this.apellidos = apellidos.trim();
    }
    public String obtenerNombreCompleto() {
        return nombre + " " + apellidos;
    }
    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }
    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria.");
        }
        if (fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
        int edadCalculada = Period.between(fechaNacimiento, LocalDate.now()).getYears();
        if (edadCalculada > 120) {
            throw new IllegalArgumentException("La fecha de nacimiento ingresada no es válida.");
        }
        this.fechaNacimiento = fechaNacimiento;
    }

    public int getEdad() {
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }
    public String obtenerEdadDetallada() {
        Period periodo = Period.between(this.fechaNacimiento, LocalDate.now());
        int anios = periodo.getYears();
        int meses = periodo.getMonths();
        int dias = periodo.getDays();

        if (anios == 0 && meses == 0) {
            return dias + (dias == 1 ? " día" : " días");
        }
        String textoAnios = anios + (anios == 1 ? " año" : " años");
        String textoMeses = meses + (meses == 1 ? " mes" : " meses");
        return textoAnios + " y " + textoMeses;
    }

    public String getTelefono() {
        return telefono;
    }
    public void setTelefono(String telefono) {
        if(telefono == null || !telefono.matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 números");
        }
    
        this.telefono = telefono;
    }
    public String obtenerDniEnmascarado() {

        return "****" + dni.substring(4);
    }

    public abstract String mostrarResumen();
    
}
