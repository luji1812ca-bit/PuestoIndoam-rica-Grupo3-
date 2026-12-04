package modelo;

public class Medicamento {
    private static int contadorMedicamentos = 0;
    
    private String codigo;
    private String nombre;
    private int stockActual;
    private int stockMinimo;
    
    public Medicamento(String nombre, int stockActual, int stockMinimo) {
        this.codigo = String.format("MED-%03d", ++contadorMedicamentos);
        this.nombre = nombre;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
    }

    public void descontarStock(int cantidad) throws excepciones.StockInsuficienteException {
        if (cantidad > stockActual) {
            throw new excepciones.StockInsuficienteException(
                "Stock insuficiente para " + nombre + ". Disponible: " + stockActual + ", solicitado: " + cantidad
            );
        }
        this.stockActual -= cantidad;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getStockActual() { return stockActual; }
    public int getStockMinimo() { return stockMinimo; }

    public void setStockActual(int stockActual) {
        this.stockActual = stockActual;
    }

    public String mostrarDetalle() {
        return "[" + codigo + "] " + nombre + " | Stock actual: " + stockActual + " (Mínimo: " + stockMinimo + ")";
    }
}