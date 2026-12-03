package co.uniajc.logistics;

public final class ValidadorStock extends ValidadorPedido {
    public ValidadorStock(ValidadorPedido siguiente) {
        super(siguiente);
    }

    protected void verificar(Pedido pedido) {
        var cantidades = new java.util.HashMap<String, Long>();
        for (Linea linea : pedido.lineas()) {
            long cantidad = cantidades.merge(linea.producto(), (long) linea.cantidad(), Long::sum);
            if (cantidad > linea.stock()) {
                throw new ErrorPedido("Stock insuficiente para " + linea.producto());
            }
        }
    }
}
