package co.uniajc.logistics;

public final class ValidadorFraude extends ValidadorPedido {
    private final long umbral;

    public ValidadorFraude(long umbral, ValidadorPedido siguiente) {
        super(siguiente);
        this.umbral = umbral;
    }

    protected void verificar(Pedido pedido) {
        if (pedido.subtotal() > umbral && !pedido.clienteConHistorial()) {
            throw new ErrorPedido("Monto sospechoso para un cliente sin historial");
        }
    }
}
