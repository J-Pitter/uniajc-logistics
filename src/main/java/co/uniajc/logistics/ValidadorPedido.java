package co.uniajc.logistics;

public abstract class ValidadorPedido {
    private final ValidadorPedido siguiente;

    protected ValidadorPedido(ValidadorPedido siguiente) {
        this.siguiente = siguiente;
    }

    public final void validar(Pedido pedido) {
        verificar(pedido);
        if (siguiente != null) {
            siguiente.validar(pedido);
        }
    }

    protected abstract void verificar(Pedido pedido);
}
