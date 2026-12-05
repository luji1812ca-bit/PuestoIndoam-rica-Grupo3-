package modelo;

/** Una línea de receta: distingue lo prescrito de lo realmente entregado. */
public class DetalleReceta {
    private final Medicamento medicamento;
    private final int cantidad;
    private int cantidadEntregada;
    private final String indicacion;

    public DetalleReceta(Medicamento medicamento, int cantidad, String indicacion) {
        if (medicamento == null || cantidad <= 0) {
            throw new IllegalArgumentException("Seleccione un medicamento y una cantidad mayor que cero.");
        }
        this.medicamento = medicamento;
        this.cantidad = cantidad;
        this.indicacion = indicacion;
        this.cantidadEntregada = 0;
    }

    public Medicamento getMedicamento() { return medicamento; }
    public int getCantidad() { return cantidad; }
    public int getCantidadEntregada() { return cantidadEntregada; }
    public int getCantidadPendiente() { return cantidad - cantidadEntregada; }
    public String getIndicacion() { return indicacion; }

    public void registrarEntrega(int unidades) {
        if (unidades <= 0 || unidades > getCantidadPendiente()) {
            throw new IllegalArgumentException("La entrega debe ser mayor que cero y no superar la cantidad pendiente.");
        }
        cantidadEntregada += unidades;
    }

    public String mostrarResumen() {
        return medicamento.getNombre() + " | Recetado: " + cantidad
                + " | Entregado: " + cantidadEntregada + " | Pendiente: " + getCantidadPendiente()
                + " | Indicación: " + indicacion;
    }
}
