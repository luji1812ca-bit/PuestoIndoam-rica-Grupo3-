package servicio;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import excepciones.PacienteDuplicadoException;
import modelo.CitaMedica;
import modelo.Paciente;
import modelo.ProfesionalSalud;


public class SistemaIndoamericaTest {

    private SistemaIndoamerica sistema;

    @BeforeEach
    void setUp() {
        sistema = new SistemaIndoamerica();
    }

    // ================================
    // PRUEBAS DE PACIENTES
    // ================================

    @Test
    void testRegistrarPacienteExitoso() throws Exception {

        Paciente paciente = new Paciente(
            "12345678", "Juan", "Pérez",
            LocalDate.of(1995, 5, 10),
            "999888777", "SIS"
        );

        sistema.registrarPaciente(paciente);

        assertEquals(1, sistema.getPacientes().size());
        assertEquals("12345678",
            sistema.getPacientes().get(0).getDni());
    }

    @Test
    void testRegistrarPacienteDuplicado() throws Exception {

        Paciente p1 = new Paciente(
            "87654321", "Carlos", "Ruiz",
            LocalDate.of(1990, 1, 15),
            "911222333", "SIS"
        );

        Paciente p2 = new Paciente(
            "87654321", "Carlos", "Ruiz",
            LocalDate.of(1990, 1, 15),
            "911222333", "SIS"
        );

        sistema.registrarPaciente(p1);

        assertThrows(PacienteDuplicadoException.class,
            () -> sistema.registrarPaciente(p2));
    }

    // ================================
    // PRUEBAS DE PROFESIONALES
    // ================================

    @Test
    void testRegistrarProfesionalExitoso() throws Exception {

        ProfesionalSalud doc = new ProfesionalSalud(
            "11223344", "María", "López",
            LocalDate.of(1985, 8, 12),
            "955444333", "Pediatría", "CMP-12345"
        );

        sistema.registrarProfesional(doc);

        assertEquals(1, sistema.getProfesionales().size());
    }

    // ================================
    // PRUEBAS DE CITAS MÉDICAS
    // ================================

    @Test
    void testRegistrarCitaExitosa() throws Exception {

        Paciente paciente = new Paciente(
            "12345678", "Juan", "Pérez",
            LocalDate.of(1995, 5, 10),
            "999888777", "SIS"
        );

        ProfesionalSalud doc = new ProfesionalSalud(
            "11223344", "María", "López",
            LocalDate.of(1985, 8, 12),
            "955444333", "Medicina General", "CMP-12345"
        );

        CitaMedica cita = new CitaMedica(
            LocalDate.now().plusDays(1),
            "10:00", paciente, doc
        );

        sistema.registrarCita(cita);

        assertEquals(1, sistema.getCitas().size());
    }

    @Test
    void testRegistrarCitaFechaPasada() throws Exception {

        Paciente paciente = new Paciente(
            "12345678", "Juan", "Pérez",
            LocalDate.of(1995, 5, 10),
            "999888777", "SIS"
        );

        ProfesionalSalud doc = new ProfesionalSalud(
            "11223344", "María", "López",
            LocalDate.of(1985, 8, 12),
            "955444333", "Medicina General", "CMP-12345"
        );

        CitaMedica cita = new CitaMedica(
            LocalDate.now().minusDays(1),
            "10:00", paciente, doc
        );

        assertThrows(IllegalArgumentException.class,
            () -> sistema.registrarCita(cita));
    }

    @Test
    void testRegistrarCitaHorarioOcupado() throws Exception {

        Paciente p1 = new Paciente(
            "12345678", "Juan", "Pérez",
            LocalDate.of(1995, 5, 10),
            "999888777", "SIS"
        );

        Paciente p2 = new Paciente(
            "87654321", "Luis", "Díaz",
            LocalDate.of(1990, 12, 25),
            "987654321", "SIS"
        );

        ProfesionalSalud doc = new ProfesionalSalud(
            "11223344", "María", "López",
            LocalDate.of(1985, 8, 12),
            "955444333", "Medicina General", "CMP-12345"
        );

        LocalDate fecha = LocalDate.now().plusDays(2);
        String hora = "09:30";

        CitaMedica cita1 = new CitaMedica(fecha, hora, p1, doc);
        CitaMedica cita2 = new CitaMedica(fecha, hora, p2, doc);

        sistema.registrarCita(cita1);

        assertThrows(IllegalArgumentException.class, () -> {
            sistema.registrarCita(cita2);
        });
    }

    // ================================
    // PRUEBAS DE DEMANDA MENSUAL
    // ================================

    @Test
    void testProyectarDemandaMensual() {

        List<Integer> consumos = List.of(100, 200);

        List<Integer> resultado =
            SistemaIndoamerica.proyectarDemandaMensual(
                consumos, 0.10
            );

        assertEquals(List.of(110, 220), resultado);
    }

    // ================================
    // PRUEBAS DE ALERTA DE STOCK
    // ================================

    @Test
    void testEvaluarNivelAlertaStock() {

        assertEquals("AGOTADO",
            SistemaIndoamerica.evaluarNivelAlertaStock(0, 10));

        assertEquals("CRÍTICO",
            SistemaIndoamerica.evaluarNivelAlertaStock(8, 10));

        assertEquals("PREVENTIVO",
            SistemaIndoamerica.evaluarNivelAlertaStock(15, 10));

        assertEquals("ÓPTIMO",
            SistemaIndoamerica.evaluarNivelAlertaStock(20, 10));
    }
}