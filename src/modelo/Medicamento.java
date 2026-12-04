package modelo;

import excepciones.StockInsuficienteException;

public class Medicamento {
    private static int contadorMedicamentos = 0;

    private String codigo;
    private String nombre;
    private int stockActual;
    private int stockMinimo;

    public Medicamento(String nombre, int stockActual, int stockMinimo) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del medicamento es obligatorio.");
        }
        if (stockActual < 0 || stockMinimo < 0) {
            throw new IllegalArgumentException("El stock actual y mínimo no pueden ser negativos.");
        }
        this.codigo = String.format("MED-%03d", ++contadorMedicamentos);
        this.nombre = nombre.trim();
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
    }

    public void descontarStock(int cantidad) throws StockInsuficienteException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a descontar debe ser mayor a 0.");
        }
        if (cantidad > stockActual) {
            throw new StockInsuficienteException(
                "Stock insuficiente para " + nombre + ". Disponible: " + stockActual + ", solicitado: " + cantidad
            );
        }
        this.stockActual -= cantidad;
    }

    public void reabastecerStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a reabastecer debe ser mayor que 0.");
        }
        this.stockActual += cantidad;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getStockActual() { return stockActual; }
    public int getStockMinimo() { return stockMinimo; }

    public void setStockActual(int stockActual) {
        if (stockActual < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        this.stockActual = stockActual;
    }

    public String mostrarDetalle() {
        return "[" + codigo + "] " + nombre + " | Stock actual: " + stockActual + " (Mínimo: " + stockMinimo + ")";
    }
}