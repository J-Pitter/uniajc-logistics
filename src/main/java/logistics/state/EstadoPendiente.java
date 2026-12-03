package logistics.state;

import java.util.function.Consumer;


public final class EstadoPendiente extends EstadoEditable {
    @Override public String getNombre() { return "Pendiente"; }

    @Override
    public void pagar(Consumer<EstadoPedido> cambiarEstado) {
        cambiarEstado.accept(new EstadoPagado());
    }

    @Override public void verificarCambioEnvio() {}
}
