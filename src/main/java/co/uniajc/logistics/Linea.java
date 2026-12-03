package co.uniajc.logistics;

public record Linea(String producto, int cantidad, int stock, long precio, double peso) {
    public Linea {
        if (producto.isBlank() || cantidad <= 0 || stock < 0 || precio < 0
                || !Double.isFinite(peso) || peso < 0) {
            throw new IllegalArgumentException("Línea de pedido inválida");
        }
    }
}
