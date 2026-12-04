package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Almacen {

    private static Almacen instancia;
    private String nombreAlmacen;
    private List<Medicamento> medicamentos;

    private Almacen() {
        this.nombreAlmacen = "Almacén Central - Puesto de Salud Indoamérica";
        this.medicamentos = new ArrayList<>();
    }

    public static Almacen getInstancia() {
        if (instancia == null) {
            instancia = new Almacen();
        }
        return instancia;
    }

    public String getNombreAlmacen() {
        return nombreAlmacen;
    }

    public void agregarMedicamento(Medicamento medicamento) {
        if (medicamento == null) {
            throw new IllegalArgumentException("Error: los datos del medicamento son obligatorios para el registro.");
        }
        this.medicamentos.add(medicamento);
    }

    public Medicamento buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        for (Medicamento m : medicamentos) {
            if (m.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return m;
            }
        }
        return null;
    }

    public List<Medicamento> getMedicamentos() {
        return Collections.unmodifiableList(medicamentos);
    }
}