package servicio;

import excepciones.DniInvalidoException;
import excepciones.PacienteDuplicadoException;
import excepciones.StockInsuficienteException;
import modelo.Almacen;
import modelo.CitaMedica;
import modelo.DetalleReceta;
import modelo.Medicamento;
import modelo.Paciente;
import modelo.ProfesionalSalud;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class SistemaIndoamerica {

    private final List<Paciente> pacientes;
    private final List<ProfesionalSalud> profesionales;
    private final List<CitaMedica> citas;
    private final Almacen almacen;

    public SistemaIndoamerica() {
        this.pacientes = new ArrayList<>();
        this.profesionales = new ArrayList<>();
        this.citas = new ArrayList<>();
        this.almacen = Almacen.getInstancia();
    }

    public void registrarPaciente(Paciente nuevoPaciente)
            throws DniInvalidoException, PacienteDuplicadoException {
        if (nuevoPaciente == null) {
            throw new DniInvalidoException("DNI inválido: Debe tener exactamente 8 dígitos numéricos.");
        }
        ValidadorDatos.validarDni(nuevoPaciente.getDni());

        if (existePacienteConDni(nuevoPaciente.getDni())) {
            throw new PacienteDuplicadoException(
                    "El paciente con DNI " + nuevoPaciente.obtenerDniEnmascarado() + " ya está registrado.");
        }

        pacientes.add(nuevoPaciente);
    }

    public void registrarProfesional(ProfesionalSalud profesional) throws DniInvalidoException {
        if (profesional == null) {
            throw new DniInvalidoException("DNI inválido para el profesional de salud.");
        }
        ValidadorDatos.validarDni(profesional.getDni());

        if (existeProfesionalConDni(profesional.getDni())) {
            throw new IllegalArgumentException(
                    "Ya existe un profesional registrado con DNI " + profesional.obtenerDniEnmascarado() + ".");
        }

        profesionales.add(profesional);
    }

    public void registrarCita(CitaMedica cita) {
        if (cita == null) {
            throw new IllegalArgumentException("La cita no puede ser nula.");
        }
        if (cita.getFecha().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("No se pueden registrar citas en fechas pasadas.");
        }

        boolean horarioOcupado = citas.stream().anyMatch(c ->
                c.getFecha().equals(cita.getFecha()) &&
                c.getHora().equals(cita.getHora()) &&
                c.getProfesionalSalud().getDni().equals(cita.getProfesionalSalud().getDni())
        );

        if (horarioOcupado) {
            throw new IllegalArgumentException(
                    "El profesional de salud " + cita.getProfesionalSalud().obtenerNombreCompleto() +
                    " ya cuenta con una cita agendada para el " + cita.getFechaFormateada() +
                    " a las " + cita.getHoraFormateada() + ". Elija otro horario."
            );
        }

        citas.add(cita);
    }

    // El médico prescribe; esta operación no modifica existencias.
    public void recetarMedicamentoEnCita(CitaMedica cita, Medicamento medicamento,
                                       int cantidad, String indicacion) {
        validarCitaYMedicamento(cita, medicamento);
        if ("Pendiente de atención".equals(cita.getDiagnostico())) {
            throw new IllegalArgumentException("Registre primero el diagnóstico de la cita.");
        }
        cita.agregarMedicamentoRecetado(medicamento, cantidad,
                ValidadorDatos.validarTextoObligatorio(indicacion, "Ingrese una indicación médica."));
    }

    // Farmacia consulta únicamente las líneas que aún tienen unidades pendientes.
    public List<DetalleReceta> buscarRecetasPendientes(CitaMedica cita) {
        if (cita == null || !citas.contains(cita)) {
            throw new IllegalArgumentException("Seleccione una cita registrada.");
        }
        return cita.getDetalleReceta().stream()
                .filter(d -> d.getCantidadPendiente() > 0).toList();
    }

    // Todas las validaciones se realizan antes de descontar stock.
    public void dispensarMedicamentoEnCita(CitaMedica cita, Medicamento medicamento, int cantidad)
            throws StockInsuficienteException {
        validarCitaYMedicamento(cita, medicamento);
        DetalleReceta detalle = cita.buscarDetalleReceta(medicamento);
        if (detalle == null) throw new IllegalArgumentException("El medicamento no está recetado en esta cita.");
        if (cantidad <= 0 || cantidad > detalle.getCantidadPendiente()) {
            throw new IllegalArgumentException("Cantidad inválida. Pendiente de entregar: " + detalle.getCantidadPendiente());
        }
        medicamento.descontarStock(cantidad);
        detalle.registrarEntrega(cantidad);
    }

    private void validarCitaYMedicamento(CitaMedica cita, Medicamento medicamento) {
        if (cita == null || !citas.contains(cita)) {
            throw new IllegalArgumentException("Seleccione una cita registrada.");
        }
        if (medicamento == null || !almacen.getMedicamentos().contains(medicamento)) {
            throw new IllegalArgumentException("Seleccione un medicamento del inventario.");
        }
    }

    public Paciente buscarPacientePorDni(String dni) {
        if (dni == null) return null;
        return pacientes.stream()
                .filter(p -> p.getDni().equals(dni.trim()))
                .findFirst()
                .orElse(null);
    }

    public boolean existePacienteConDni(String dni) {
        return buscarPacientePorDni(dni) != null;
    }

    public boolean existeProfesionalConDni(String dni) {
        if (dni == null) return false;
        return profesionales.stream().anyMatch(p -> p.getDni().equals(dni.trim()));
    }

    public List<CitaMedica> buscarCitasPorFecha(LocalDate fecha) {
        return citas.stream()
                .filter(c -> c.getFecha().equals(fecha))
                .toList();
    }

    public List<CitaMedica> buscarCitasPorDniPaciente(String dni) {
        if (dni == null) return List.of();
        return citas.stream()
                .filter(c -> c.getPaciente().getDni().equals(dni.trim()))
                .toList();
    }

    public List<CitaMedica> buscarAgendaProfesional(String dniProfesional, LocalDate fecha) {
        return citas.stream()
                .filter(c -> c.getProfesionalSalud().getDni().equals(dniProfesional)
                        && c.getFecha().equals(fecha))
                .toList();
    }


    public static String evaluarNivelAlertaStock(int stockActual, int stockMinimo) {
        if (stockActual <= 0) return "AGOTADO";
        if (stockActual <= stockMinimo) return "CRÍTICO";
        if (stockActual <= stockMinimo * 1.5) return "PREVENTIVO";
        return "ÓPTIMO";
    }
    public static List<Integer> proyectarDemandaMensual(List<Integer> consumos, double porcentajeCrecimiento) {
        if (consumos == null) {
            throw new IllegalArgumentException("La lista de consumos no puede ser nula.");
        }
        return consumos.stream()
                .map(c -> (int) Math.round(c * (1 + porcentajeCrecimiento)))
                .toList();
    }

    public List<Paciente> filtrarPacientesPorCriterio(Predicate<Paciente> criterio) {
        if (criterio == null) {
            throw new IllegalArgumentException("El criterio de filtrado no puede ser nulo.");
        }
        return pacientes.stream()
                .filter(criterio)
                .toList();
    }

    public List<String> generarReporteMedicamentos(Function<Medicamento, String> formato) {
        if (formato == null) {
            throw new IllegalArgumentException("La función de formato no puede ser nula.");
        }
        return almacen.getMedicamentos().stream()
                .map(formato)
                .toList();
    }

    public List<String> obtenerNombresStockCritico() {
        return almacen.getMedicamentos().stream()
                .filter(m -> m.getStockActual() <= m.getStockMinimo())
                .map(Medicamento::getNombre)
                .toList();
    }

    public List<String> listarResumenesPorSeguro(String tipoSeguro) {
        final String seguroBuscado = tipoSeguro.trim();
        return pacientes.stream()
                .filter(p -> p.getTipoSeguro().equalsIgnoreCase(seguroBuscado))
                .map(Paciente::mostrarResumen)
                .toList();
    }

    public int calcularTotalUnidadesDispensadas() {
        return citas.stream()
                .flatMap(c -> c.getDetalleReceta().stream())
                .mapToInt(DetalleReceta::getCantidadEntregada)
                .sum();
    }

    public Set<String> obtenerEspecialidadesUnicas() {
        return profesionales.stream()
                .map(ProfesionalSalud::getEspecialidad)
                .collect(Collectors.toSet());
    }


    public List<Paciente> getPacientes() {
        return List.copyOf(pacientes);
    }

    public List<ProfesionalSalud> getProfesionales() {
        return List.copyOf(profesionales);
    }

    public List<CitaMedica> getCitas() {
        return List.copyOf(citas);
    }
}