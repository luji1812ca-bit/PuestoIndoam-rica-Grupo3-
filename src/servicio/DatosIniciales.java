package servicio;

import modelo.Almacen;
import modelo.Medicamento;
import modelo.Paciente;
import modelo.ProfesionalSalud;

import java.time.LocalDate;

public final class DatosIniciales {

    private DatosIniciales() {}

    public static void cargar(SistemaIndoamerica sistema, Almacen almacen) {
        try {
            if (almacen.getMedicamentos().isEmpty()) {
                almacen.agregarMedicamento(new Medicamento("Paracetamol 500mg", 50, 15));
                almacen.agregarMedicamento(new Medicamento("Amoxicilina 500mg", 14, 15));
                almacen.agregarMedicamento(new Medicamento("Ibuprofeno 400mg", 5, 10));
                almacen.agregarMedicamento(new Medicamento("Supracal 1g", 10, 20));
                almacen.agregarMedicamento(new Medicamento("Azitromicina 500mg", 12, 18));
                almacen.agregarMedicamento(new Medicamento("Losartán 50mg", 9, 14));
            }

            if (sistema.getPacientes().isEmpty()) {
                sistema.registrarPaciente(new Paciente("45678912", "Juan Carlos", "Pérez", LocalDate.of(1958, 4, 12), "944112233", "SIS"));
                sistema.registrarPaciente(new Paciente("78945612", "Lucía", "Mendoza", LocalDate.of(2001, 9, 5), "955667788", "Particular"));
                sistema.registrarPaciente(new Paciente("72168233", "Miguel", "Vásquez Castro", LocalDate.of(1993, 2, 18), "998574135", "SIS"));
            }

            if (sistema.getProfesionales().isEmpty()) {
                sistema.registrarProfesional(new ProfesionalSalud("18902345", "Elena", "Rojas", LocalDate.of(1985, 6, 20), "949887766", "Medicina General", "CMP-54321"));
                sistema.registrarProfesional(new ProfesionalSalud("19203456", "Carlos", "Vargas", LocalDate.of(1990, 11, 3), "948112233", "Enfermería", "CEP-98765"));
            }
        } catch (Exception e) {
            System.err.println("[Error en carga inicial]: " + e.getMessage());
        }
    }
}
