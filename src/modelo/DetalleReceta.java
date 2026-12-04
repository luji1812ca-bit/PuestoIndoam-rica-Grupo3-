package modelo;

public class DetalleReceta {

    private Medicamento medicamento;
    private int cantidad;
    private String indicacion;

    public DetalleReceta(Medicamento medicamento, int cantidad, String indicacion) {
        this.medicamento = medicamento;
        this.cantidad = cantidad;
        this.indicacion = indicacion;
    }

    public Medicamento getMedicamento() {
        return medicamento;
    }

    public int getCantidad() {
        return cantidad;
    }
    
    public int getCantidadEntregada() {
        return cantidad;
    }

    public String getIndicacion() {
        return indicacion;
    }
}