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
import java.util.Map;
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
    
    // VALIDACIONES Y REGISTROS    
    public void registrarPaciente(Paciente nuevoPaciente)
            throws DniInvalidoException, PacienteDuplicadoException {

        if (nuevoPaciente == null || !nuevoPaciente.getDni().matches("\\d{8}")) {
            throw new DniInvalidoException("DNI inválido: Debe tener exactamente 8 dígitos numéricos.");
        }

        boolean existe = pacientes.stream()
                .anyMatch(p -> p.getDni().equals(nuevoPaciente.getDni()));

        if (existe) {
            throw new PacienteDuplicadoException(
                    "El paciente con DNI " + nuevoPaciente.obtenerDniEnmascarado() + " ya está registrado.");
        }

        pacientes.add(nuevoPaciente);
    }

    public void registrarProfesional(ProfesionalSalud profesional) throws DniInvalidoException {
        if (profesional == null || !profesional.getDni().matches("\\d{8}")) {
            throw new DniInvalidoException("DNI inválido para el profesional de salud.");
        }
        profesionales.add(profesional);
    }

    public void registrarCita(CitaMedica cita) throws IllegalArgumentException {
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

    public void dispensarMedicamentoEnCita(CitaMedica cita, Medicamento medicamento, int cantidad)
            throws StockInsuficienteException {
        if (cita == null || medicamento == null) {
            throw new IllegalArgumentException("La cita y el medicamento son obligatorios.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a dispensar debe ser mayor que 0: " + cantidad);
        }

        medicamento.descontarStock(cantidad);
        cita.agregarMedicamentoRecetado(medicamento, cantidad);
    }

    // FUNCIONES PURAS E INMUTABILIDAD
    public static List<Integer> proyectarDemandaMensual(List<Integer> consumosActuales, double porcentajeAumento) {
        List<Integer> proyeccion = new ArrayList<>();
        for (int consumo : consumosActuales) {
            int estimado = (int) Math.ceil(consumo * (1 + porcentajeAumento));
            proyeccion.add(estimado);
        }
        return List.copyOf(proyeccion);
    }

    public static String evaluarNivelAlertaStock(int stockActual, int stockMinimo) {
        if (stockActual <= 0) {
            return "AGOTADO";
        }
        if (stockActual <= stockMinimo) {
            return "CRÍTICO";
        }
        if (stockActual <= stockMinimo * 1.5) {
            return "PREVENTIVO";
        }
        return "ÓPTIMO";
    }

    // FUNCIONES DE ORDEN SUPERIOR Y LAMBDAS
    public List<Paciente> filtrarPacientesPorCriterio(Predicate<Paciente> criterio) {
        if (criterio == null) {
            throw new IllegalArgumentException("El criterio de filtrado no puede ser nulo.");
        }
        List<Paciente> resultado = new ArrayList<>();
        for (Paciente p : pacientes) {
            if (criterio.test(p)) {
                resultado.add(p);
            }
        }
        return List.copyOf(resultado);
    }

    public List<String> generarReporteMedicamentos(Function<Medicamento, String> formato) {
        List<String> reporte = new ArrayList<>();
        for (Medicamento m : almacen.getMedicamentos()) {
            reporte.add(formato.apply(m));
        }
        return List.copyOf(reporte);
    }

    // STREAMS DECLARATIVOS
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
                .mapToInt(DetalleReceta::getCantidad)
                .sum();
    }

    public Set<String> obtenerEspecialidadesUnicas() {
        return profesionales.stream()
                .map(ProfesionalSalud::getEspecialidad)
                .collect(Collectors.toSet());
    }

    public Map<String, Integer> obtenerMapaStockPorCodigo() {
        return almacen.getMedicamentos().stream()
                .collect(Collectors.toMap(
                        Medicamento::getCodigo,
                        Medicamento::getStockActual
                ));
    }

    // GETTERS DEFENSIVOS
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