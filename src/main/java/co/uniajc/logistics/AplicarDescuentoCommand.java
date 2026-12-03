package co.uniajc.logistics;

public record AplicarDescuentoCommand(Pedido pedido, long monto) implements ComandoPedido {
    public Runnable ejecutar() {
        long anterior = pedido.descuento();
        pedido.aplicarDescuento(monto);
        return () -> pedido.aplicarDescuento(anterior);
    }
}
