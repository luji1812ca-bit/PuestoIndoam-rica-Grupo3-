package modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CitaMedica {

    private String codigoCita;
    private LocalDate fecha;
    private LocalTime hora;
    private Paciente paciente;
    private ProfesionalSalud profesionalSalud;
    private String diagnostico;
    private List<DetalleReceta> detalleReceta;

    public CitaMedica(LocalDate fecha, String horaTexto, Paciente paciente, ProfesionalSalud profesionalSalud) {
        this.codigoCita = "CIT-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        this.fecha = fecha;
        this.hora = LocalTime.parse(horaTexto);
        this.paciente = paciente;
        this.profesionalSalud = profesionalSalud;
        this.diagnostico = "Pendiente de atención";
        this.detalleReceta = new ArrayList<>();
    }

    public void agregarMedicamentoRecetado(Medicamento medicamento, int cantidad) {
        agregarMedicamentoRecetado(medicamento, cantidad, "Indicado en consulta médica");
    }

    public void agregarMedicamentoRecetado(Medicamento medicamento, int cantidad, String indicacion) {
        if (medicamento == null) throw new IllegalArgumentException("Seleccione un medicamento.");
        if (buscarDetalleReceta(medicamento) != null) {
            throw new IllegalArgumentException("Este medicamento ya figura en la receta de esta cita.");
        }
        detalleReceta.add(new DetalleReceta(medicamento, cantidad, indicacion));
    }

    public DetalleReceta buscarDetalleReceta(Medicamento medicamento) {
        return detalleReceta.stream()
                .filter(d -> d.getMedicamento().getCodigo().equals(medicamento.getCodigo()))
                .findFirst().orElse(null);
    }

    public String getCodigoCita() { return codigoCita; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHora() { return hora; }
    public String getFechaFormateada() { return fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
    public String getHoraFormateada() { return hora.format(DateTimeFormatter.ofPattern("HH:mm")); }
    public Paciente getPaciente() { return paciente; }
    public ProfesionalSalud getProfesionalSalud() { return profesionalSalud; }
    
    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(String diagnostico) { this.diagnostico = diagnostico; }
    
    public List<DetalleReceta> getDetalleReceta() { return List.copyOf(detalleReceta); }

    public String mostrarResumenCita() {
        return "Cita [" + codigoCita + "] | Fecha: " + getFechaFormateada() + " " + getHoraFormateada() +
               "\n  -> Paciente (HC: " + paciente.getNumeroHistoriaClinica() + "): " + paciente.obtenerNombreCompleto() +
               "\n  -> Profesional: " + profesionalSalud.obtenerNombreCompleto() + " (" + profesionalSalud.getEspecialidad() + ")" +
               "\n  -> Diagnóstico: " + diagnostico;
    }
}