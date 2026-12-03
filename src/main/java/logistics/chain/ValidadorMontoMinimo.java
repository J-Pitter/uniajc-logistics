package logistics.chain;


import logistics.modelo.Pedido;
import logistics.modelo.ValidacionPedidoException;

public final class ValidadorMontoMinimo extends ValidadorPedido {
    private final double minimo;

    public ValidadorMontoMinimo(double minimo) {
        if (!Double.isFinite(minimo) || minimo < 0) throw new IllegalArgumentException("Mínimo inválido");
        this.minimo = minimo;
    }
    @Override
    protected void ejecutarValidacion(Pedido pedido) {
        if (pedido.getSubtotal() < minimo) {
            throw new ValidacionPedidoException("Subtotal inferior al mínimo de " + minimo + " COP");
        }
    }
}
