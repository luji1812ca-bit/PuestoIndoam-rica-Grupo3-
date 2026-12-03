package modelo;

import excepciones.DniInvalidoException;
import java.time.LocalDate;

public class Paciente extends Persona {
    private static int contadorHistoriaClinica = 1;
    private String numeroHistoriaClinica;
    private String tipoSeguro;

    public Paciente(String dni, String nombres, String apellidos, LocalDate fechaNacimiento, String telefono, String tipoSeguro) 
            throws DniInvalidoException {
        super(dni, nombres, apellidos, fechaNacimiento, telefono);
        this.numeroHistoriaClinica = String.format("HC-%03d", contadorHistoriaClinica++);
        setTipoSeguro(tipoSeguro);
        
    }
    public String getNumeroHistoriaClinica() {
        return numeroHistoriaClinica;
    }
    public void setNumeroHistoriaClinica(String numeroHistoriaClinica) {
       if(numeroHistoriaClinica == null || numeroHistoriaClinica.trim().isEmpty()) {
            throw new IllegalArgumentException("El número de historia clínica no puede estar vacío");   
        }
        this.numeroHistoriaClinica = numeroHistoriaClinica.trim();   
    }
    public String getTipoSeguro() {
        return tipoSeguro;
    }   
    public void setTipoSeguro(String tipoSeguro) {
        if(tipoSeguro == null || tipoSeguro.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de seguro no puede estar vacío");
        }
        this.tipoSeguro = tipoSeguro.trim();
    }
    @Override
    public String mostrarResumen(){
        return "Paciente: " + getNombre() + ", DNI: " + obtenerDniEnmascarado() + ", Edad: " + getEdad() + ", Teléfono: " + getTelefono() + ", Historia Clínica: " + getNumeroHistoriaClinica() + ", Tipo de Seguro: " + getTipoSeguro();
    }
}
