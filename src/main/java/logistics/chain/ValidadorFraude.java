package logistics.chain;


import logistics.modelo.Pedido;
import logistics.modelo.ValidacionPedidoException;

public final class ValidadorFraude extends ValidadorPedido {
    private final double umbral;

    public ValidadorFraude(double umbral) {
        if (!Double.isFinite(umbral) || umbral < 0) throw new IllegalArgumentException("Umbral inválido");
        this.umbral = umbral;
    }
    @Override
    protected void ejecutarValidacion(Pedido pedido) {
        if (pedido.getSubtotal() > umbral && !pedido.tieneHistorialValido()) {
            throw new ValidacionPedidoException("Monto sospechoso sin historial válido. Umbral: " + umbral + " COP");
        }
    }
}
