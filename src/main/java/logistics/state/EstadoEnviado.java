package logistics.state;

import java.util.function.Consumer;


public final class EstadoEnviado implements EstadoPedido {
    @Override public String getNombre() { return "Enviado"; }

    @Override
    public void entregar(Consumer<EstadoPedido> cambiarEstado) {
        cambiarEstado.accept(new EstadoEntregado());
    }
}
