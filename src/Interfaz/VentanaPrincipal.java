package Interfaz;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.Color;
import java.time.LocalDate;
import java.util.List;

import modelo.*;
import servicio.*;
import excepciones.*;

/** Interfaz gráfica: captura datos, delega operaciones y presenta resultados. */
public class VentanaPrincipal extends JFrame {
    private final SistemaIndoamerica sistema = new SistemaIndoamerica();
    private final Almacen almacen = Almacen.getInstancia();
    private final JTabbedPane pestanas = new JTabbedPane();

    public VentanaPrincipal() {
        DatosIniciales.cargar(sistema, almacen);
        setTitle("Puesto de Salud Indoamérica - Versión integrada (edad y stock)");
        setSize(1050, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel titulo = new JLabel("  PUESTO DE SALUD INDOAMÉRICA  |  Datos ficticios para demostración");
        titulo.setOpaque(true);
        titulo.setBackground(new Color(22, 78, 99));
        titulo.setForeground(Color.WHITE);
        titulo.setBorder(BorderFactory.createEmptyBorder(16, 8, 16, 8));
        add(titulo, BorderLayout.NORTH);
        pestanas.addTab("Pacientes", crearPanelPacientes());
        pestanas.addTab("Personal de salud", crearPanelProfesionales());
        pestanas.addTab("Citas médicas", crearPanelCitas());
        pestanas.addTab("Atención médica", crearPanelAtencion());
        pestanas.addTab("Farmacia", crearPanelFarmacia());
        pestanas.addTab("Reportes", crearPanelReportes());
        // Evento de cambio de pestaña: actualiza los datos compartidos.
        pestanas.addChangeListener(e -> actualizarPestana());
        add(pestanas, BorderLayout.CENTER);
    }

    // 1. PACIENTES: registro, padrón y consulta de historial.
    private final JTextField dni = new JTextField();
    private final JTextField nombres = new JTextField();
    private final JTextField apellidos = new JTextField();
    private final JTextField nacimiento = new JTextField();
    private final JTextField telefono = new JTextField();
    private final JComboBox<String> seguro = new JComboBox<>(new String[]{"SIS", "Particular"});
    private final JComboBox<String> filtroSeguro = new JComboBox<>(new String[]{"TODOS", "SIS", "Particular"});
    private final JTextField edadMinima = new JTextField("0", 4);
    private final JTextField edadMaxima = new JTextField("120", 4);
    private final JTextField buscarPaciente = new JTextField(12);
    private final DefaultTableModel pacientes = tablaModelo("Historia clínica", "DNI", "Paciente", "Edad", "Seguro");

    private JPanel crearPanelPacientes() {
        JPanel formulario = formulario("Registrar paciente",
                "DNI (8 dígitos)", dni, "Nombres", nombres,
                "Apellidos", apellidos, "Nacimiento (dd/MM/aaaa)", nacimiento,
                "Teléfono (9 dígitos)", telefono, "Seguro", seguro);
        JPanel superior = new JPanel(new BorderLayout());
        superior.add(formulario, BorderLayout.CENTER);
        superior.add(botones(boton("Registrar paciente", () -> registrarPaciente())), BorderLayout.SOUTH);
        JPanel filtros = botones(new JLabel("Seguro:"), filtroSeguro, new JLabel("Edad desde:"), edadMinima,
                new JLabel("Hasta:"), edadMaxima,
                new JLabel("Nombre / HC:"), buscarPaciente, boton("Filtrar", () -> listarPacientes()),
                boton("Historial por DNI", () -> mostrarHistorial()));
        filtroSeguro.addActionListener(e -> ejecutar(() -> listarPacientes()));
        JPanel panel = panelTabla(superior, filtros, new JTable(pacientes));
        ejecutar(() -> listarPacientes());
        return panel;
    }

    private void registrarPaciente() throws DniInvalidoException, PacienteDuplicadoException {
        String documento = ValidadorDatos.validarDni(dni.getText());
        LocalDate fecha = ValidadorDatos.validarFechaNacimiento(nacimiento.getText());
        Paciente paciente = (Paciente) PersonaFactory.crearPersona("PACIENTE", documento,
                nombres.getText(), apellidos.getText(), fecha, ValidadorDatos.validarTelefono(telefono.getText()));
        paciente.setTipoSeguro(ValidadorDatos.validarTipoSeguro((String) seguro.getSelectedItem()));
        sistema.registrarPaciente(paciente);
        limpiar(dni, nombres, apellidos, nacimiento, telefono);
        edadMinima.setText("0");
        edadMaxima.setText("120");
        buscarPaciente.setText("");
        filtroSeguro.setSelectedItem("TODOS");
        listarPacientes();
        informar("Paciente registrado: " + paciente.getNumeroHistoriaClinica());
    }

    private void listarPacientes() {
        int edadDesde = entero(edadMinima.getText());
        int edadHasta = entero(edadMaxima.getText());
        if (edadDesde < 0 || edadDesde > 120 || edadHasta < 0 || edadHasta > 120) {
            throw new IllegalArgumentException("Las edades deben estar entre 0 y 120 años.");
        }
        if (edadDesde > edadHasta) {
            throw new IllegalArgumentException("La edad desde no puede superar la edad hasta.");
        }
        String tipo = (String) filtroSeguro.getSelectedItem();
        String texto = buscarPaciente.getText().trim().toLowerCase();
        // Función de orden superior existente: la interfaz entrega el criterio.
        List<Paciente> lista = sistema.filtrarPacientesPorCriterio(p ->
                ("TODOS".equals(tipo) || p.getTipoSeguro().equalsIgnoreCase(tipo))
                && p.getEdad() >= edadDesde && p.getEdad() <= edadHasta && (p.obtenerNombreCompleto().toLowerCase().contains(texto)
                || p.getNumeroHistoriaClinica().toLowerCase().contains(texto)));
                pacientes.setRowCount(0);
        for (Paciente p : lista) pacientes.addRow(new Object[]{p.getNumeroHistoriaClinica(),
                p.obtenerDniEnmascarado(), p.obtenerNombreCompleto(), p.getEdad(), p.getTipoSeguro()});
    }

    private void mostrarHistorial() throws DniInvalidoException {
        String entrada = JOptionPane.showInputDialog(this, "DNI exacto del paciente:");
        if (entrada == null) return;
        Paciente p = buscarPorDni(entrada);
        StringBuilder resumen = new StringBuilder(p.obtenerNombreCompleto() + " | " + p.obtenerDniEnmascarado()
                + " | " + p.getNumeroHistoriaClinica() + "\n");
        List<CitaMedica> historial = sistema.buscarCitasPorDniPaciente(p.getDni());
        if (historial.isEmpty()) resumen.append("Sin citas registradas.");
        for (CitaMedica c : historial) {
            resumen.append("\n").append(c.mostrarResumenCita()).append("\n");
            for (DetalleReceta d : c.getDetalleReceta()) resumen.append("  - ").append(d.mostrarResumen()).append("\n");
        }
        JTextArea area = new JTextArea(resumen.toString(), 15, 55);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Historial clínico", JOptionPane.INFORMATION_MESSAGE);
    }

    // 2. PERSONAL DE SALUD.
    private final JTextField dniProf = new JTextField(), nombreProf = new JTextField(), apellidoProf = new JTextField(),
            fechaProf = new JTextField(), telefonoProf = new JTextField(), especialidad = new JTextField(), colegiatura = new JTextField();
    private final DefaultTableModel profesionales = tablaModelo("DNI", "Profesional", "Especialidad", "Colegiatura");

    private JPanel crearPanelProfesionales() {
        JPanel form = formulario("Registrar profesional", "DNI", dniProf, "Nombres", nombreProf,
                "Apellidos", apellidoProf, "Nacimiento (dd/MM/aaaa)", fechaProf, "Teléfono", telefonoProf,
                "Especialidad", especialidad, "Colegiatura", colegiatura);
        JPanel panel = panelTabla(form, botones(boton("Registrar profesional", () -> registrarProfesional())), new JTable(profesionales));
        listarProfesionales();
        return panel;
    }

    private void registrarProfesional() throws DniInvalidoException {
        ProfesionalSalud p = new ProfesionalSalud(ValidadorDatos.validarDni(dniProf.getText()),
                nombreProf.getText(), apellidoProf.getText(), ValidadorDatos.validarFechaNacimiento(fechaProf.getText()),
                ValidadorDatos.validarTelefono(telefonoProf.getText()), especialidad.getText(), colegiatura.getText());
        sistema.registrarProfesional(p);
        limpiar(dniProf, nombreProf, apellidoProf, fechaProf, telefonoProf, especialidad, colegiatura);
        listarProfesionales();
        informar("Profesional registrado correctamente.");
    }

    private void listarProfesionales() {
        profesionales.setRowCount(0);
        for (ProfesionalSalud p : sistema.getProfesionales()) profesionales.addRow(new Object[]{
                p.obtenerDniEnmascarado(), p.obtenerNombreCompleto(), p.getEspecialidad(), p.getColegiatura()});
    }

    // 3. CITAS MÉDICAS: programación y consulta de agenda.
    private final JTextField dniCita = new JTextField(), fechaCita = new JTextField(hoy()), horaCita = new JTextField("08:30");
    private final JTextField filtroFecha = new JTextField(hoy(), 10);
    private final JComboBox<String> comboProfesionales = new JComboBox<>();
    private final DefaultTableModel citas = tablaModelo("Código", "Fecha", "Hora", "DNI", "Paciente", "Profesional", "Diagnóstico");
    private final JTable tablaCitas = new JTable(citas);
    private List<ProfesionalSalud> opcionesProfesionales = List.of();
    private List<CitaMedica> citasVisibles = List.of();

    private JPanel crearPanelCitas() {
        JPanel form = formulario("Agendar cita (07:30 a 13:30)", "DNI paciente", dniCita,
                "Profesional", comboProfesionales, "Fecha (dd/MM/aaaa)", fechaCita, "Hora (HH:mm)", horaCita);
        JPanel superior = new JPanel(new BorderLayout());
        superior.add(form, BorderLayout.CENTER);
        superior.add(botones(boton("Verificar paciente", () -> informar(buscarPorDni(dniCita.getText()).obtenerNombreCompleto())),
                boton("Guardar cita", () -> agendarCita())), BorderLayout.SOUTH);
        JPanel filtros = botones(new JLabel("Fecha de consulta:"), filtroFecha,
                boton("Consultar fecha", () -> listarCitas()), boton("Ver todas", () -> { filtroFecha.setText(""); listarCitas(); }));
        cargarProfesionales();
        listarCitas();
        return panelTabla(superior, filtros, tablaCitas);
    }

    private void cargarProfesionales() {
        opcionesProfesionales = sistema.getProfesionales();
        comboProfesionales.removeAllItems();
        for (ProfesionalSalud p : opcionesProfesionales) comboProfesionales.addItem(p.obtenerNombreCompleto() + " - " + p.getEspecialidad());
    }

    private Paciente buscarPorDni(String entrada) throws DniInvalidoException {
        Paciente p = sistema.buscarPacientePorDni(ValidadorDatos.validarDni(entrada));
        if (p == null) throw new IllegalArgumentException("Paciente no registrado.");
        return p;
    }

    private void agendarCita() throws DniInvalidoException {
        Paciente p = buscarPorDni(dniCita.getText());
        int indice = comboProfesionales.getSelectedIndex();
        if (indice < 0) throw new IllegalArgumentException("Seleccione un profesional.");
        LocalDate fecha = ValidadorDatos.validarFechaCita(fechaCita.getText());
        String hora = ValidadorDatos.validarHoraAtencion(horaCita.getText());
        CitaMedica c = new CitaMedica(fecha, hora, p, opcionesProfesionales.get(indice));
        sistema.registrarCita(c);
        filtroFecha.setText(c.getFechaFormateada());
        listarCitas();
        dniCita.setText("");
        informar("Cita registrada: " + c.getCodigoCita());
    }

    private void listarCitas() {
        citasVisibles = filtroFecha.getText().isBlank() ? sistema.getCitas()
                : sistema.buscarCitasPorFecha(ValidadorDatos.parsearFecha(filtroFecha.getText()));
        citas.setRowCount(0);
        for (CitaMedica c : citasVisibles) citas.addRow(new Object[]{c.getCodigoCita(), c.getFechaFormateada(),
                c.getHoraFormateada(), c.getPaciente().obtenerDniEnmascarado(), c.getPaciente().obtenerNombreCompleto(),
                c.getProfesionalSalud().obtenerNombreCompleto(), c.getDiagnostico()});
    }

    // 4. ATENCIÓN MÉDICA: consulta de citas y registro del diagnóstico.

    private final DefaultTableModel atenciones = tablaModelo("Código", "Fecha", "Hora", "DNI",
            "Paciente", "Profesional", "Diagnóstico");
    private final JTable tablaAtenciones = new JTable(atenciones);
    private final JTextField fechaAtencion = new JTextField(hoy(), 10);
    private final JTextArea diagnosticoAtencion = new JTextArea(5, 40);
    private List<CitaMedica> atencionesVisibles = List.of();

    private JPanel crearPanelAtencion() {
      
        JPanel form = new JPanel(new BorderLayout(10, 8));
        form.setBorder(BorderFactory.createTitledBorder("Seleccione una cita y escriba el diagnóstico"));
        JPanel campos = new JPanel(new BorderLayout(8, 0));
        campos.add(new JLabel("Diagnóstico:"), BorderLayout.WEST);
        diagnosticoAtencion.setLineWrap(true);
        diagnosticoAtencion.setWrapStyleWord(true);
        campos.add(new JScrollPane(diagnosticoAtencion), BorderLayout.CENTER);
        form.add(campos, BorderLayout.CENTER);

        JPanel accionesConsulta = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        accionesConsulta.add(boton("Registrar atención", () -> atenderCita()));
        accionesConsulta.add(boton("Recetar medicamentos", () -> recetar()));
        form.add(accionesConsulta, BorderLayout.EAST);

        // La fila inferior contiene únicamente los filtros del listado de citas.
        JPanel filtros = botones(new JLabel("Fecha:"), fechaAtencion,
                boton("Consultar fecha", () -> listarAtenciones()),
                boton("Ver todas", () -> { fechaAtencion.setText(""); listarAtenciones(); }));
        JPanel panel = panelTabla(form, filtros, tablaAtenciones);
        listarAtenciones();
        return panel;
    }

    private void listarAtenciones() {
     
        atencionesVisibles = fechaAtencion.getText().isBlank() ? sistema.getCitas()
                : sistema.buscarCitasPorFecha(ValidadorDatos.parsearFecha(fechaAtencion.getText()));
        atenciones.setRowCount(0);
        for (CitaMedica c : atencionesVisibles) {
            atenciones.addRow(new Object[]{c.getCodigoCita(), c.getFechaFormateada(),
                    c.getHoraFormateada(), c.getPaciente().obtenerDniEnmascarado(),
                    c.getPaciente().obtenerNombreCompleto(),
                    c.getProfesionalSalud().obtenerNombreCompleto(), c.getDiagnostico()});
        }
    }

    private CitaMedica citaSeleccionadaAtencion() {
        int fila = tablaAtenciones.getSelectedRow();
        if (fila < 0) throw new IllegalArgumentException("Seleccione una cita de la tabla de atención.");
        return atencionesVisibles.get(tablaAtenciones.convertRowIndexToModel(fila));
    }

    private void atenderCita() {
        CitaMedica cita = citaSeleccionadaAtencion();
        String diagnostico = ValidadorDatos.validarTextoObligatorio(
                diagnosticoAtencion.getText(), "El diagnóstico es obligatorio.");
       
        cita.setDiagnostico(diagnostico);
        diagnosticoAtencion.setText("");
        listarAtenciones();
       
        int fila = atencionesVisibles.indexOf(cita);
        if (fila >= 0) tablaAtenciones.setRowSelectionInterval(fila, fila);
        informar("Atención registrada para la cita " + cita.getCodigoCita());
    }

    // Prescripción médica: registra una receta sin descontar stock.
    private void recetar() {
        CitaMedica cita = citaSeleccionadaAtencion();
        List<Medicamento> lista = almacen.getMedicamentos();
        if (lista.isEmpty()) throw new IllegalArgumentException("No hay medicamentos registrados.");
        JComboBox<String> opciones = new JComboBox<>();
        for (Medicamento m : lista) {
            opciones.addItem(m.getNombre() + " — Stock: " + m.getStockActual());
        }
        JLabel stockDisponible = new JLabel(lista.get(0).getStockActual() + " unidades");
        // Evento: muestra las existencias del medicamento seleccionado.
        opciones.addActionListener(e -> {
            int indice = opciones.getSelectedIndex();
            if (indice >= 0) {
                stockDisponible.setText(lista.get(indice).getStockActual() + " unidades");
            }
        });
        JTextField cantidad = new JTextField("1");
        JTextField indicacion = new JTextField();
        JTextArea receta = new JTextArea(resumenReceta(cita), 5, 45);
        receta.setEditable(false);
        JPanel dialogo = new JPanel(new BorderLayout(5, 5));
        dialogo.add(new JScrollPane(receta), BorderLayout.NORTH);
        dialogo.add(formulario("Nueva prescripción", "Medicamento", opciones,
                "Stock disponible", stockDisponible,
                "Cantidad", cantidad, "Indicación", indicacion), BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, dialogo, "Receta - " + cita.getCodigoCita(),
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        Medicamento seleccionado = lista.get(opciones.getSelectedIndex());
        int unidades = entero(cantidad.getText());
        // Advertencia informativa: recetar no reserva ni descuenta existencias.
        if (unidades > seleccionado.getStockActual()) {
            int respuesta = JOptionPane.showConfirmDialog(this,
                    "La cantidad recetada supera el stock disponible ("
                    + seleccionado.getStockActual() + " unidades).\n¿Desea continuar con la receta?",
                    "Stock insuficiente", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (respuesta != JOptionPane.YES_OPTION) return;
        }
        sistema.recetarMedicamentoEnCita(cita, seleccionado, unidades, indicacion.getText());
        informar("Medicamento recetado. Pendiente de despacho en Farmacia.");
    }

    private String resumenReceta(CitaMedica cita) {
        if (cita.getDetalleReceta().isEmpty()) return "No hay medicamentos recetados para esta cita.";
        StringBuilder texto = new StringBuilder("Receta de la cita:\n");
        for (DetalleReceta detalle : cita.getDetalleReceta()) {
            texto.append(detalle.mostrarResumen()).append("\n");
        }
        return texto.toString();
    }

    // 5. FARMACIA: usa Almacen y Medicamento, como la consola.
    private final JTextField nombreMed = new JTextField(), stock = new JTextField("0"), minimo = new JTextField("0");
    private final DefaultTableModel medicamentos = tablaModelo("Código", "Medicamento", "Stock", "Mínimo", "Estado");
    private final JTable tablaMedicamentos = new JTable(medicamentos);

    private JPanel crearPanelFarmacia() {
        JPanel form = formulario("Registrar medicamento", "Nombre y concentración", nombreMed, "Stock inicial", stock, "Stock mínimo", minimo);
        JPanel panel = panelTabla(form, botones(boton("Registrar medicamento", () -> registrarMedicamento()),
                boton("Reabastecer seleccionado", () -> reabastecer()), boton("Despachar a cita", () -> elegirCita())), tablaMedicamentos);
        listarMedicamentos();
        return panel;
    }

    private void registrarMedicamento() {
        Medicamento m = new Medicamento(nombreMed.getText(), entero(stock.getText()), entero(minimo.getText()));
        almacen.agregarMedicamento(m);
        nombreMed.setText(""); stock.setText("0"); minimo.setText("0");
        listarMedicamentos();
        informar("Medicamento registrado: " + m.getCodigo());
    }

    private void listarMedicamentos() {
        medicamentos.setRowCount(0);
        for (Medicamento m : almacen.getMedicamentos()) medicamentos.addRow(new Object[]{m.getCodigo(), m.getNombre(),
                m.getStockActual(), m.getStockMinimo(), SistemaIndoamerica.evaluarNivelAlertaStock(m.getStockActual(), m.getStockMinimo())});
    }

    private void reabastecer() {
        int fila = tablaMedicamentos.getSelectedRow();
        if (fila < 0) throw new IllegalArgumentException("Seleccione un medicamento.");
        Medicamento m = almacen.buscarPorCodigo((String) medicamentos.getValueAt(tablaMedicamentos.convertRowIndexToModel(fila), 0));
        String cantidad = JOptionPane.showInputDialog(this, "Cantidad a ingresar para " + m.getNombre() + ":");
        if (cantidad == null) return;
        m.reabastecerStock(entero(cantidad));
        listarMedicamentos();
        informar("Stock actualizado: " + m.getStockActual());
    }

    private void elegirCita() throws StockInsuficienteException {
        List<CitaMedica> lista = sistema.getCitas();
        if (lista.isEmpty()) throw new IllegalArgumentException("No hay citas registradas.");
        JComboBox<String> opciones = new JComboBox<>();
        for (CitaMedica c : lista) opciones.addItem(c.getCodigoCita() + " - " + c.getPaciente().obtenerNombreCompleto());
        if (JOptionPane.showConfirmDialog(this, opciones, "Seleccione cita", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION)
            dispensar(lista.get(opciones.getSelectedIndex()));
    }

    private void dispensar(CitaMedica cita) throws StockInsuficienteException {
        List<DetalleReceta> pendientes = sistema.buscarRecetasPendientes(cita);
        if (pendientes.isEmpty()) {
            throw new IllegalArgumentException("No hay medicamentos pendientes de entrega para esta cita.");
        }
        JComboBox<String> opciones = new JComboBox<>();
        for (DetalleReceta d : pendientes) opciones.addItem(d.getMedicamento().getNombre()
                + " (pendiente: " + d.getCantidadPendiente() + ", stock: " + d.getMedicamento().getStockActual() + ")");
        JTextField cantidad = new JTextField("1");
        JPanel dialogo = new JPanel(new BorderLayout(5, 5));
        JTextArea receta = new JTextArea(resumenReceta(cita), 5, 45);
        receta.setEditable(false);
        dialogo.add(new JScrollPane(receta), BorderLayout.NORTH);
        dialogo.add(formulario("Dispensar medicamento recetado", "Medicamento", opciones,
                "Cantidad a entregar", cantidad), BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, dialogo, "Farmacia - " + cita.getCodigoCita(),
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        DetalleReceta detalle = pendientes.get(opciones.getSelectedIndex());
        Medicamento medicamento = detalle.getMedicamento();
        int stockAnterior = medicamento.getStockActual();
        sistema.dispensarMedicamentoEnCita(cita, medicamento, entero(cantidad.getText()));
        // Volvemos a cargar el inventario desde los objetos actualizados.
        listarMedicamentos();
        informar("Dispensación registrada: " + medicamento.getNombre()
                + "\nStock anterior: " + stockAnterior
                + "\nStock actual: " + medicamento.getStockActual()
                + "\nPendiente de entrega: " + detalle.getCantidadPendiente() + " unidades.");
    }

    // 6. REPORTES: reutiliza las funciones de orden superior y streams del servicio.
    private final JTextArea reporte = new JTextArea();

    private JPanel crearPanelReportes() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        reporte.setEditable(false);
        panel.add(botones(boton("Generar reporte", () -> generarReporte())), BorderLayout.NORTH);
        panel.add(new JScrollPane(reporte), BorderLayout.CENTER);
        generarReporte();
        return panel;
    }

    private void generarReporte() {
        List<String> inventario = sistema.generarReporteMedicamentos(m -> m.mostrarDetalle() + " | "
                + SistemaIndoamerica.evaluarNivelAlertaStock(m.getStockActual(), m.getStockMinimo()));
        reporte.setText("REPORTE OPERATIVO - " + hoy() + "\n\nPacientes registrados: " + sistema.getPacientes().size()
                + "\nCitas del día: " + sistema.buscarCitasPorFecha(LocalDate.now()).size()
                + "\nTotal de unidades dispensadas: " + sistema.calcularTotalUnidadesDispensadas()
                + "\nMedicamentos con stock crítico: " + sistema.obtenerNombresStockCritico()
                + "\n\nINVENTARIO DE FARMACIA\n" + String.join("\n", inventario));
    }


    @FunctionalInterface
    private interface Accion {
        void ejecutar() throws DniInvalidoException, PacienteDuplicadoException, StockInsuficienteException;
    }

    private void ejecutar(Accion accion) {
        try { accion.ejecutar(); }
        catch (DniInvalidoException | PacienteDuplicadoException | StockInsuficienteException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso de validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private JButton boton(String texto, Accion accion) {
        JButton boton = new JButton(texto);
     
        boton.addActionListener(e -> ejecutar(accion));
        return boton;
    }

    private JPanel formulario(String titulo, Object... campos) {
        JPanel panel = new JPanel(new GridLayout(0, 4, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        for (int i = 0; i < campos.length; i += 2) {
            panel.add(new JLabel((String) campos[i]));
            panel.add((java.awt.Component) campos[i + 1]);
        }
        return panel;
    }

    private JPanel botones(java.awt.Component... componentes) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (java.awt.Component c : componentes) panel.add(c);
        return panel;
    }

    private JPanel panelTabla(JPanel form, JPanel acciones, JTable tabla) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel superior = new JPanel(new BorderLayout());
        superior.add(form, BorderLayout.CENTER);
        superior.add(acciones, BorderLayout.SOUTH);
        panel.add(superior, BorderLayout.NORTH);
        tabla.setRowHeight(25);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return panel;
    }

    private static DefaultTableModel tablaModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };
    }

    private void actualizarPestana() {
        ejecutar(() -> {
            switch (pestanas.getSelectedIndex()) {
                case 0 -> listarPacientes();
                case 1 -> listarProfesionales();
                case 2 -> { cargarProfesionales(); listarCitas(); }
                case 3 -> listarAtenciones();
                case 4 -> listarMedicamentos();
                case 5 -> generarReporte();
            }
        });
    }

    private int entero(String texto) {
        try { return Integer.parseInt(texto.trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Ingrese un número entero válido."); }
    }

    private void limpiar(JTextField... campos) {
        for (JTextField campo : campos) campo.setText("");
    }

    private void informar(String mensaje) { JOptionPane.showMessageDialog(this, mensaje); }
    private static String hoy() { return LocalDate.now().format(ValidadorDatos.FORMATO_FECHA_SALIDA); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
