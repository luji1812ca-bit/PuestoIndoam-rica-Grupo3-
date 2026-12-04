import excepciones.DniInvalidoException;
import excepciones.PacienteDuplicadoException;
import excepciones.StockInsuficienteException;
import modelo.Almacen;
import modelo.CitaMedica;
import modelo.DetalleReceta;
import modelo.Medicamento;
import modelo.Paciente;
import modelo.Persona;
import modelo.PersonaFactory;
import modelo.ProfesionalSalud;
import servicio.DatosIniciales;
import servicio.SistemaIndoamerica;
import servicio.ValidadorDatos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final SistemaIndoamerica sistema = new SistemaIndoamerica();
    private static final Almacen almacen = Almacen.getInstancia();

    private static class OperacionCanceladaException extends RuntimeException {}

    public static void main(String[] args) {
        DatosIniciales.cargar(sistema, almacen);

        int opcion = -1;
        while (opcion != 0) {
            mostrarMenu();
            opcion = leerEnteroMenu("Seleccione una opción: ");

            try {
                ejecutarOpcionMenu(opcion);
            } catch (OperacionCanceladaException e) {
                System.out.println("\n[<-] Operación cancelada. Volviendo al menú principal...");
            }
        }

        scanner.close();
    }

    private static void ejecutarOpcionMenu(int opcion) {
        switch (opcion) {
            case 1 -> registrarPacienteUI();
            case 2 -> registrarProfesionalUI();
            case 3 -> gestionarFarmaciaUI();
            case 4 -> agendarCitaMedicaUI();
            case 5 -> registrarAtencionMedicaUI();
            case 6 -> consultarAgendaYCitasUI();
            case 7 -> despacharMedicamentoUI();
            case 8 -> mostrarDirectorioEInventarioUI();
            case 0 -> System.out.println("\nCerrando sistema del Puesto de Salud Indoamérica. ¡Hasta pronto!");
            default -> System.out.println("\n[!] Opción no válida. Ingrese un número del 0 al 8.");
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n============================================================");
        System.out.println("   PUESTO DE SALUD INDOAMÉRICA - SISTEMA DE ATENCIÓN");
        System.out.println("============================================================");
        System.out.println("1. Registrar Nuevo Paciente");
        System.out.println("2. Registrar Profesional de Salud");
        System.out.println("3. Gestión de Farmacia (Nuevo / Reabastecer Stock)");
        System.out.println("4. Agendar Cita Médica");
        System.out.println("5. Atender Cita (Diagnóstico y Receta Médica)");
        System.out.println("6. Consultar Agenda y Citas Médicas");
        System.out.println("7. Despachar Medicamento en Farmacia");
        System.out.println("8. Buscar Paciente o Consultar Inventario");
        System.out.println("0. Salir del Sistema");
        System.out.println("------------------------------------------------------------");
    }

    // -------------------------------------------------------------------------
    // OPCIÓN 1: ADMISIÓN DE PACIENTE
    // -------------------------------------------------------------------------
    private static void registrarPacienteUI() {
        System.out.println("\n--- ADMISIÓN DE PACIENTE (escriba 'salir' para cancelar) ---");
        try {
            String dni = leerDniValido("DNI (8 dígitos): ");
            if (sistema.existePacienteConDni(dni)) {
                throw new PacienteDuplicadoException("Ya existe un paciente registrado con ese DNI.");
            }

            String nombres = leerTextoObligatorio("Nombres: ", "Los nombres no pueden estar vacíos.");
            String apellidos = leerTextoObligatorio("Apellidos: ", "Los apellidos no pueden estar vacíos.");
            LocalDate fechaNacimiento = leerFechaNacimientoValida("Fecha de nacimiento (DD/MM/AAAA o DD-MM-AAAA): ");
            String telefono = leerTelefonoValido("Teléfono celular (9 dígitos): ");
            String seguro = leerTipoSeguroValido("Tipo de Seguro (SIS / Particular): ");

            Paciente nuevoPaciente = (Paciente) PersonaFactory.crearPersona(
                    "PACIENTE", dni, nombres, apellidos, fechaNacimiento, telefono);
            nuevoPaciente.setTipoSeguro(seguro);

            sistema.registrarPaciente(nuevoPaciente);
            System.out.println("[OK] Paciente registrado con éxito: " + nuevoPaciente.mostrarResumen());

        } catch (DniInvalidoException e) {
            System.out.println("[AVISO DE VALIDACIÓN]: " + e.getMessage());
        } catch (PacienteDuplicadoException e) {
            System.out.println("[AVISO DE VALIDACIÓN]: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("[AVISO DE VALIDACIÓN]: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // OPCIÓN 2: REGISTRO DE PROFESIONAL DE SALUD
    // -------------------------------------------------------------------------
    private static void registrarProfesionalUI() {
        System.out.println("\n--- REGISTRO DE PERSONAL DE SALUD (escriba 'salir' para cancelar) ---");
        try {
            String dni = leerDniValido("DNI (8 dígitos): ");
            if (sistema.existeProfesionalConDni(dni)) {
                throw new IllegalArgumentException("Ya existe un profesional registrado con ese DNI.");
            }

            String nombres = leerTextoObligatorio("Nombres: ", "Los nombres no pueden estar vacíos.");
            String apellidos = leerTextoObligatorio("Apellidos: ", "Los apellidos no pueden estar vacíos.");
            LocalDate fechaNacimiento = leerFechaNacimientoValida("Fecha de nacimiento (DD/MM/AAAA o DD-MM-AAAA): ");
            String telefono = leerTelefonoValido("Teléfono celular (9 dígitos): ");
            String especialidad = leerTextoObligatorio("Especialidad (ej. Medicina General, Enfermería): ", "La especialidad es obligatoria.");
            String colegiatura = leerTextoObligatorio("Número de Colegiatura (ej. CMP-54321): ", "La colegiatura es obligatoria.");

            ProfesionalSalud prof = new ProfesionalSalud(
                    dni, nombres, apellidos, fechaNacimiento, telefono, especialidad, colegiatura);
            sistema.registrarProfesional(prof);
            System.out.println("[OK] Profesional registrado: " + prof.mostrarResumen());

        } catch (DniInvalidoException | IllegalArgumentException e) {
            System.out.println("[AVISO DE VALIDACIÓN]: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // OPCIÓN 3: GESTIÓN DE FARMACIA (NUEVO / REABASTECER)
    // -------------------------------------------------------------------------
    private static void gestionarFarmaciaUI() {
        int subOpcion;
        do {
            System.out.println("\n--- MÓDULO DE FARMACIA E INVENTARIO ---");
            System.out.println("1. Registrar nuevo medicamento (Crear en catálogo)");
            System.out.println("2. Reabastecer stock de medicamento existente");
            System.out.println("0. Volver al menú principal");

            subOpcion = leerEnteroEnRango("Seleccione una opción: ", 0, 2);

            switch (subOpcion) {
                case 1 -> registrarNuevoMedicamentoUI();
                case 2 -> reabastecerStockUI();
                case 0 -> System.out.println("Regresando al menú principal...");
            }
        } while (subOpcion != 0);
    }

    private static void registrarNuevoMedicamentoUI() {
        System.out.println("\n--- NUEVO MEDICAMENTO (escriba 'salir' para cancelar) ---");
        try {
            String nombre = leerTextoObligatorio("Nombre comercial y concentración (ej. Ibuprofeno 400mg): ", "El nombre es obligatorio.");
            int stockActual = leerEnteroNoNegativo("Cantidad inicial que ingresa al almacén: ", "El stock no puede ser negativo.");
            int stockMinimo = leerEnteroNoNegativo("Stock mínimo para alerta de reposición: ", "El stock mínimo no puede ser negativo.");

            Medicamento med = new Medicamento(nombre, stockActual, stockMinimo);
            almacen.agregarMedicamento(med);

            System.out.println("\n[OK] ¡Medicamento registrado con éxito!");
            System.out.println("  * Código Asignado : " + med.getCodigo());
            System.out.println("  * Producto        : " + med.getNombre());
            System.out.println("  * Stock Inicial   : " + med.getStockActual() + " unidades");
        } catch (IllegalArgumentException e) {
            System.out.println("[AVISO DE FARMACIA]: " + e.getMessage());
        }
    }

    private static void reabastecerStockUI() {
        System.out.println("\n--- REABASTECIMIENTO DE STOCK (escriba 'salir' para cancelar) ---");
        List<Medicamento> listaMeds = almacen.getMedicamentos();
        if (listaMeds.isEmpty()) {
            System.out.println("[!] No hay medicamentos registrados en el inventario.");
            return;
        }

        System.out.println("Inventario actual:");
        listaMeds.forEach(m -> System.out.printf("  [%s] %-18s | Stock Actual: %2d%n",
                m.getCodigo(), m.getNombre(), m.getStockActual()));

        try {
            String codigo = leerTextoObligatorio("Código del medicamento a reabastecer (ej. MED-001): ", "Debe ingresar un código.");
            Medicamento medEncontrado = almacen.buscarPorCodigo(codigo);
            if (medEncontrado == null) {
                System.out.println("[!] No se encontró ningún medicamento con el código: " + codigo);
                return;
            }

            int cantidadExtra = leerEnteroPositivo("Cantidad de unidades que ingresan al almacén: ");
            medEncontrado.reabastecerStock(cantidadExtra);

            System.out.println("[OK] Stock actualizado para " + medEncontrado.getNombre()
                    + ". Nuevo stock total: " + medEncontrado.getStockActual() + " unidades.");
        } catch (IllegalArgumentException e) {
            System.out.println("[AVISO DE FARMACIA]: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // OPCIÓN 4: AGENDAR CITA MÉDICA
    // -------------------------------------------------------------------------
    private static void agendarCitaMedicaUI() {
        System.out.println("\n--- AGENDAR CITA MÉDICA (escriba 'salir' para cancelar) ---");
        List<ProfesionalSalud> profesionales = sistema.getProfesionales();
        if (profesionales.isEmpty()) {
            System.out.println("[!] Debe haber al menos un profesional de salud registrado.");
            return;
        }

        try {
            String dni = leerDniValido("Ingrese DNI del paciente (8 dígitos): ");
            Paciente paciente = sistema.buscarPacientePorDni(dni);
            if (paciente == null) {
                System.out.println("[!] El paciente NO figura en el sistema. Regístrelo en la Opción 1 (Admisión).");
                return;
            }

            System.out.println("[OK] Paciente verificado -> HC: " + paciente.getNumeroHistoriaClinica()
                    + " | " + paciente.obtenerNombreCompleto());

            ProfesionalSalud profesional = seleccionarProfesionalUI(profesionales);
            LocalDate fecha = leerFechaCitaValida("Fecha de cita (DD/MM/AAAA o DD-MM-AAAA): ");
            mostrarAgendaDelDia(profesional, fecha);

            String hora = leerHoraAtencionValida("Hora de atención (HH:mm, entre 07:30 y 13:30): ");
            CitaMedica cita = new CitaMedica(fecha, hora, paciente, profesional);
            sistema.registrarCita(cita);

            System.out.println("\n============================================================");
            System.out.println("             CONSTANCIA DE CITA AGENDADA");
            System.out.println("============================================================");
            System.out.println(cita.mostrarResumenCita());
            System.out.println("============================================================");

        } catch (IllegalArgumentException e) {
            System.out.println("[ALERTA EN DATOS DE CITA]: " + e.getMessage());
        }
    }

    private static ProfesionalSalud seleccionarProfesionalUI(List<ProfesionalSalud> profesionales) {
        System.out.println("\nProfesionales de turno:");
        for (int i = 0; i < profesionales.size(); i++) {
            ProfesionalSalud p = profesionales.get(i);
            System.out.println("  " + (i + 1) + ". " + p.obtenerNombreCompleto() + " - " + p.getEspecialidad());
        }
        int indice = leerEnteroEnRango("Seleccione el número del profesional: ", 1, profesionales.size());
        return profesionales.get(indice - 1);
    }

    private static void mostrarAgendaDelDia(ProfesionalSalud profesional, LocalDate fecha) {
        String fechaTexto = fecha.format(ValidadorDatos.FORMATO_FECHA_SALIDA);
        System.out.println("\n------------------------------------------------------------");
        System.out.println(" Agenda ocupada para " + profesional.obtenerNombreCompleto() + " el " + fechaTexto + ":");

        List<CitaMedica> citasDelDia = sistema.buscarAgendaProfesional(profesional.getDni(), fecha);
        if (citasDelDia.isEmpty()) {
            System.out.println(" [i] No hay citas registradas. Horario 100% disponible.");
        } else {
            citasDelDia.forEach(c -> System.out.println("  [X] Hora reservada: " + c.getHoraFormateada()
                    + " | Paciente: " + c.getPaciente().obtenerNombreCompleto()
                    + " (HC: " + c.getPaciente().getNumeroHistoriaClinica() + ")"));
        }
        System.out.println("------------------------------------------------------------\n");
    }

    // -------------------------------------------------------------------------
    // OPCIÓN 5: ATENDER CITA (DIAGNÓSTICO Y RECETA CLÍNICA)
    // -------------------------------------------------------------------------
    private static void registrarAtencionMedicaUI() {
        System.out.println("\n--- ATENCIÓN MÉDICA Y RECETA CLÍNICA (escriba 'salir' para cancelar) ---");
        List<CitaMedica> citas = sistema.getCitas();
        if (citas.isEmpty()) {
            System.out.println("[!] No hay citas registradas en el sistema.");
            return;
        }

        try {
            CitaMedica citaSeleccionada = seleccionarCitaUI(citas, "Seleccione el número de la cita a atender: ");
            System.out.println("\n[OK] Atendiendo a paciente: " + citaSeleccionada.getPaciente().obtenerNombreCompleto());

            String diagnostico = leerTextoObligatorio("Diagnóstico clínico (ej. Infección respiratoria aguda): ", "El diagnóstico no puede estar vacío.");
            citaSeleccionada.setDiagnostico(diagnostico);
            System.out.println("[OK] Diagnóstico clínico registrado correctamente.");

            if (leerConfirmacionSiNo("¿Desea recetar medicamentos en esta consulta? (si / no): ")) {
                dispensarMedicamentoParaCitaUI(citaSeleccionada);
            }

            System.out.println("\n============================================================");
            System.out.println("          ATENCIÓN REGISTRADA EN HISTORIAL CLÍNICO");
            System.out.println("============================================================");
            System.out.println(citaSeleccionada.mostrarResumenCita());
            System.out.println("============================================================");

        } catch (StockInsuficienteException | IllegalArgumentException e) {
            System.out.println("[ALERTA DE ATENCIÓN]: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // OPCIÓN 6: CONSULTA DE AGENDA Y CITAS MÉDICAS
    // -------------------------------------------------------------------------
    private static void consultarAgendaYCitasUI() {
        int subOpcion;
        do {
            System.out.println("\n--- CONSULTA DE AGENDA Y CITAS MÉDICAS ---");
            System.out.println("1. Ver todas las citas registradas");
            System.out.println("2. Consultar citas por Fecha específica");
            System.out.println("3. Buscar citas por DNI de paciente");
            System.out.println("0. Volver al menú principal");

            subOpcion = leerEnteroEnRango("Seleccione una opción: ", 0, 3);

            switch (subOpcion) {
                case 1 -> imprimirListaCitas("TODAS LAS CITAS REGISTRADAS", sistema.getCitas());
                case 2 -> {
                    LocalDate fecha = leerFechaValida("Ingrese la fecha a consultar (DD/MM/AAAA o DD-MM-AAAA): ");
                    String titulo = "CITAS PARA EL " + fecha.format(ValidadorDatos.FORMATO_FECHA_SALIDA);
                    imprimirListaCitas(titulo, sistema.buscarCitasPorFecha(fecha));
                }
                case 3 -> {
                    String dni = leerDniValido("Ingrese el DNI exacto del paciente (8 dígitos): ");
                    imprimirListaCitas("CITAS DEL PACIENTE (DNI: " + dni + ")", sistema.buscarCitasPorDniPaciente(dni));
                }
                case 0 -> System.out.println("Regresando al menú principal...");
            }
        } while (subOpcion != 0);
    }

    private static void imprimirListaCitas(String titulo, List<CitaMedica> citas) {
        if (citas.isEmpty()) {
            System.out.println("[!] No se encontraron citas médicas para este criterio.");
            return;
        }
        System.out.println("\n--- " + titulo + " (" + citas.size() + ") ---");
        for (int i = 0; i < citas.size(); i++) {
            CitaMedica c = citas.get(i);
            System.out.printf("  [%d] Código: %s | Fecha: %s %s | Paciente: %s | Diagnóstico: %s%n",
                    (i + 1), c.getCodigoCita(), c.getFechaFormateada(), c.getHoraFormateada(),
                    c.getPaciente().obtenerNombreCompleto(), c.getDiagnostico());
        }
    }

    // -------------------------------------------------------------------------
    // OPCIÓN 7: DESPACHO DIRECTO DE MEDICAMENTO EN FARMACIA
    // -------------------------------------------------------------------------
    private static void despacharMedicamentoUI() {
        System.out.println("\n--- DESPACHO DIRECTO DE MEDICAMENTO EN FARMACIA (escriba 'salir' para cancelar) ---");
        List<CitaMedica> citas = sistema.getCitas();
        if (citas.isEmpty()) {
            System.out.println("[!] No hay citas registradas para despachar medicamentos.");
            return;
        }

        try {
            CitaMedica citaSeleccionada = seleccionarCitaUI(citas, "Seleccione el número de cita: ");
            dispensarMedicamentoParaCitaUI(citaSeleccionada);
        } catch (StockInsuficienteException | IllegalArgumentException e) {
            System.out.println("[ALERTA DE FARMACIA]: " + e.getMessage());
        }
    }

    private static CitaMedica seleccionarCitaUI(List<CitaMedica> citas, String mensaje) {
        System.out.println("Citas registradas:");
        for (int i = 0; i < citas.size(); i++) {
            CitaMedica c = citas.get(i);
            System.out.printf("  [%d] %s | %s %s | Paciente: %s (DNI: %s)%n",
                    (i + 1), c.getCodigoCita(), c.getFechaFormateada(), c.getHoraFormateada(),
                    c.getPaciente().obtenerNombreCompleto(), c.getPaciente().obtenerDniEnmascarado());
        }
        int numCita = leerEnteroEnRango(mensaje, 1, citas.size());
        return citas.get(numCita - 1);
    }

    private static void dispensarMedicamentoParaCitaUI(CitaMedica cita) throws StockInsuficienteException {
        System.out.println("\nMedicamentos disponibles en farmacia:");
        almacen.getMedicamentos().forEach(m -> System.out.println("  * " + m.mostrarDetalle()));

        String codMed = leerTextoObligatorio("Código del medicamento (ej. MED-001): ", "Debe ingresar un código.");
        Medicamento med = almacen.buscarPorCodigo(codMed);
        if (med == null) {
            throw new IllegalArgumentException("No se encontró medicamento con código: " + codMed);
        }

        int cantidad = leerEnteroPositivo("Cantidad de unidades a entregar de " + med.getNombre() + ": ");
        sistema.dispensarMedicamentoEnCita(cita, med, cantidad);
        System.out.println("[OK] Entrega registrada en la cita " + cita.getCodigoCita()
                + ". Stock restante de " + med.getNombre() + ": " + med.getStockActual());
    }

    // -------------------------------------------------------------------------
    // OPCIÓN 8: DIRECTORIO DE PACIENTES, PERSONAL E INVENTARIO (CON STREAMS)
    // -------------------------------------------------------------------------
    private static void mostrarDirectorioEInventarioUI() {
        int subOpcion;
        do {
            System.out.println("\n--- BÚSQUEDA DE PACIENTES E INVENTARIO ---");
            System.out.println("1. Consultar padrón de pacientes (Todos / Por Seguro / Por Edad)");
            System.out.println("2. Buscar paciente por DNI (Historia Clínica, Citas y Recetas)");
            System.out.println("3. Directorio de Personal de Salud Registrado");
            System.out.println("4. Ver inventario de farmacia y alertas de stock");
            System.out.println("0. Volver al menú principal");

            subOpcion = leerEnteroEnRango("Seleccione una opción: ", 0, 4);

            switch (subOpcion) {
                case 1 -> listarPacientesUI();
                case 2 -> buscarPacienteConHistorialUI();
                case 3 -> listarProfesionalesUI();
                case 4 -> mostrarInventarioUI();
                case 0 -> System.out.println("Regresando al menú principal...");
            }
        } while (subOpcion != 0);
    }

    private static void listarPacientesUI() {
        if (sistema.getPacientes().isEmpty()) {
            System.out.println("[!] No hay pacientes registrados.");
            return;
        }

        System.out.println("\n--- PADRÓN DE PACIENTES ---");
        System.out.println("1. Ver todos");
        System.out.println("2. Filtrar por tipo de seguro (SIS / Particular)");
        System.out.println("3. Filtrar por edad mínima");
        int filtro = leerEnteroEnRango("Seleccione vista: ", 1, 3);

        switch (filtro) {
            case 1 -> {
                List<Paciente> todos = sistema.getPacientes();
                System.out.println("\nTotal registrados: " + todos.size());
                todos.forEach(p -> System.out.println("  * " + p.mostrarResumen()));
            }
            case 2 -> {
                String seguro = leerTipoSeguroValido("Tipo de seguro a filtrar (SIS / Particular): ");
                List<String> resultados = sistema.listarResumenesPorSeguro(seguro);
                System.out.println("\nPacientes con seguro " + seguro + " (" + resultados.size() + "):");
                resultados.forEach(r -> System.out.println("  * " + r));
            }
            case 3 -> {
                int edadMin = leerEnteroNoNegativo("Edad mínima a consultar (ej. 60): ", "La edad no puede ser negativa.");
                List<Paciente> filtrados = sistema.filtrarPacientesPorCriterio(p -> p.getEdad() >= edadMin);
                System.out.println("\nPacientes de " + edadMin + " años a más (" + filtrados.size() + "):");
                filtrados.forEach(p -> System.out.println("  * " + p.obtenerNombreCompleto()
                        + " | DNI: " + p.obtenerDniEnmascarado()
                        + " | Edad: " + p.obtenerEdadDetallada()));
            }
        }
    }

    private static void buscarPacienteConHistorialUI() {
        String dni = leerDniValido("Ingrese el DNI exacto a buscar (8 dígitos): ");
        Paciente paciente = sistema.buscarPacientePorDni(dni);
        if (paciente == null) {
            System.out.println("[!] No se encontró ningún paciente registrado con ese DNI.");
            return;
        }

        System.out.println("[OK] Paciente encontrado:");
        System.out.println("  * " + paciente.mostrarResumen());

        List<CitaMedica> historial = sistema.buscarCitasPorDniPaciente(paciente.getDni());
        if (historial.isEmpty()) {
            System.out.println("    -> Historial Clínico: No registra citas médicas previas.");
            return;
        }

        System.out.println("    -> Historial Clínico - Citas y Recetas (" + historial.size() + "):");
        for (int i = 0; i < historial.size(); i++) {
            imprimirDetalleCitaHistorial(i + 1, historial.get(i));
        }
    }

    private static void imprimirDetalleCitaHistorial(int numero, CitaMedica cita) {
        System.out.println("       [" + numero + "] Cita: " + cita.getCodigoCita()
                + " | Fecha: " + cita.getFechaFormateada() + " " + cita.getHoraFormateada()
                + " | Diagnóstico: " + cita.getDiagnostico()
                + " | Profesional: " + cita.getProfesionalSalud().obtenerNombreCompleto());

        List<DetalleReceta> receta = cita.getDetalleReceta();
        if (receta.isEmpty()) {
            System.out.println("           Medicamentos entregados: Ninguno en esta cita.");
            return;
        }
        System.out.println("           Medicamentos entregados:");
        receta.forEach(det -> System.out.println("             - " + det.getMedicamento().getNombre()
                + " | Cantidad: " + det.getCantidad()));
    }

    private static void listarProfesionalesUI() {
        System.out.println("\n--- DIRECTORIO DE PERSONAL DE SALUD REGISTRADO ---");
        List<Persona> profesionales = new ArrayList<>(sistema.getProfesionales());
        if (profesionales.isEmpty()) {
            System.out.println("[!] No hay personal de salud registrado.");
            return;
        }
        profesionales.forEach(prof -> System.out.println("  * " + prof.mostrarResumen()));
        System.out.println("  -> Especialidades activas: " + sistema.obtenerEspecialidadesUnicas());
    }

    private static void mostrarInventarioUI() {
        System.out.println("\n--- INVENTARIO ACTUAL DE FARMACIA ---");
        List<Medicamento> medicamentos = almacen.getMedicamentos();
        if (medicamentos.isEmpty()) {
            System.out.println("[!] No hay medicamentos en el inventario.");
            return;
        }
        for (Medicamento m : medicamentos) {
            String alerta = SistemaIndoamerica.evaluarNivelAlertaStock(m.getStockActual(), m.getStockMinimo());
            System.out.printf("  [%s] %-18s | Disponible: %2d (Mínimo: %2d) | Estado: %s%n",
                    m.getCodigo(), m.getNombre(), m.getStockActual(), m.getStockMinimo(), alerta);
        }
        System.out.println("------------------------------------------------------------");
        System.out.println("  * Alertas de stock crítico     : " + sistema.obtenerNombresStockCritico());
        System.out.println("  * Total unidades dispensadas   : " + sistema.calcularTotalUnidadesDispensadas());
    }

    // -------------------------------------------------------------------------
    // LECTORES DE CONSOLA (DELEGAN TODA VALIDACIÓN A ValidadorDatos)
    // -------------------------------------------------------------------------
    private static String leerEntrada(String mensaje) {
        System.out.print(mensaje);
        String entrada = scanner.nextLine().trim();
        if (entrada.equalsIgnoreCase("salir") || entrada.equalsIgnoreCase("cancelar")) {
            throw new OperacionCanceladaException();
        }
        return entrada;
    }

    private static String leerDniValido(String mensaje) {
        while (true) {
            try {
                return ValidadorDatos.validarDni(leerEntrada(mensaje));
            } catch (DniInvalidoException e) {
                System.out.println("[AVISO DE VALIDACIÓN]: " + e.getMessage() + " Intente nuevamente (o escriba 'salir').");
            }
        }
    }

    private static String leerTextoObligatorio(String mensaje, String mensajeError) {
        while (true) {
            try {
                return ValidadorDatos.validarTextoObligatorio(leerEntrada(mensaje), mensajeError);
            } catch (IllegalArgumentException e) {
                System.out.println("[AVISO DE VALIDACIÓN]: " + e.getMessage() + " Intente nuevamente (o escriba 'salir').");
            }
        }
    }

    private static String leerTelefonoValido(String mensaje) {
        while (true) {
            try {
                return ValidadorDatos.validarTelefono(leerEntrada(mensaje));
            } catch (IllegalArgumentException e) {
                System.out.println("[AVISO DE VALIDACIÓN]: " + e.getMessage() + " Intente nuevamente (o escriba 'salir').");
            }
        }
    }

    private static String leerTipoSeguroValido(String mensaje) {
        while (true) {
            try {
                return ValidadorDatos.validarTipoSeguro(leerEntrada(mensaje));
            } catch (IllegalArgumentException e) {
                System.out.println("[AVISO DE VALIDACIÓN]: " + e.getMessage() + " Intente nuevamente (o escriba 'salir').");
            }
        }
    }

    private static boolean leerConfirmacionSiNo(String mensaje) {
        while (true) {
            String respuesta = leerEntrada(mensaje);
            if (respuesta.equalsIgnoreCase("si") || respuesta.equalsIgnoreCase("sí")) return true;
            if (respuesta.equalsIgnoreCase("no")) return false;
            System.out.println("[AVISO DE VALIDACIÓN]: Responda 'si' o 'no' (o escriba 'salir').");
        }
    }

    private static LocalDate leerFechaValida(String mensaje) {
        while (true) {
            try {
                return ValidadorDatos.parsearFecha(leerEntrada(mensaje));
            } catch (IllegalArgumentException e) {
                System.out.println("[AVISO DE VALIDACIÓN]: " + e.getMessage());
            }
        }
    }

    private static LocalDate leerFechaNacimientoValida(String mensaje) {
        while (true) {
            try {
                return ValidadorDatos.validarFechaNacimiento(leerEntrada(mensaje));
            } catch (IllegalArgumentException e) {
                System.out.println("[AVISO DE VALIDACIÓN]: " + e.getMessage() + " Intente nuevamente.");
            }
        }
    }

    private static LocalDate leerFechaCitaValida(String mensaje) {
        while (true) {
            try {
                return ValidadorDatos.validarFechaCita(leerEntrada(mensaje));
            } catch (IllegalArgumentException e) {
                System.out.println("[AVISO DE VALIDACIÓN]: " + e.getMessage() + " Intente nuevamente.");
            }
        }
    }

    private static String leerHoraAtencionValida(String mensaje) {
        while (true) {
            try {
                return ValidadorDatos.validarHoraAtencion(leerEntrada(mensaje));
            } catch (IllegalArgumentException e) {
                System.out.println("[AVISO DE VALIDACIÓN]: " + e.getMessage() + " Intente nuevamente.");
            }
        }
    }

    private static int leerEnteroEstricto(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerEntrada(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("[AVISO DE VALIDACIÓN]: Debe ingresar un número entero válido. Intente nuevamente (o escriba 'salir').");
            }
        }
    }

    private static int leerEnteroPositivo(String mensaje) {
        while (true) {
            int valor = leerEnteroEstricto(mensaje);
            if (valor > 0) return valor;
            System.out.println("[AVISO DE VALIDACIÓN]: La cantidad debe ser mayor que 0. Intente nuevamente (o escriba 'salir').");
        }
    }

    private static int leerEnteroNoNegativo(String mensaje, String mensajeError) {
        while (true) {
            int valor = leerEnteroEstricto(mensaje);
            if (valor >= 0) return valor;
            System.out.println("[AVISO DE VALIDACIÓN]: " + mensajeError + " Intente nuevamente (o escriba 'salir').");
        }
    }

    private static int leerEnteroEnRango(String mensaje, int min, int max) {
        while (true) {
            int valor = leerEnteroEstricto(mensaje);
            if (valor >= min && valor <= max) return valor;
            System.out.println("[AVISO DE VALIDACIÓN]: Ingrese un número entre " + min + " y " + max + ".");
        }
    }

    private static int leerEnteroMenu(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Por favor, ingrese un número válido.");
            }
        }
    }
}