package logistics.state;


import java.util.function.Consumer;

public abstract class EstadoEditable implements EstadoPedido {
    @Override public final void verificarEdicion() {}

    @Override
    public final void cancelar(Consumer<EstadoPedido> cambiarEstado) {
        cambiarEstado.accept(new EstadoCancelado());
    }
}
