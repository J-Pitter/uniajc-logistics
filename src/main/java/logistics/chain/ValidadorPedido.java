package logistics.chain;


import java.util.Objects;
import logistics.modelo.Pedido;

public abstract class ValidadorPedido {
    private ValidadorPedido siguiente;

    public final ValidadorPedido enlazarCon(ValidadorPedido siguiente) {
        this.siguiente = Objects.requireNonNull(siguiente);
        return siguiente;
    }

    public final void validar(Pedido pedido) {
        ejecutarValidacion(pedido);
        if (siguiente != null) siguiente.validar(pedido);
    }

    protected abstract void ejecutarValidacion(Pedido pedido);
}
