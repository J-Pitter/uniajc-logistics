package logistics.state;

import java.util.function.Consumer;


public final class EstadoEnPreparacion extends EstadoEditable {
    @Override public String getNombre() { return "EnPreparacion"; }

    @Override
    public void enviar(Consumer<EstadoPedido> cambiarEstado) {
        cambiarEstado.accept(new EstadoEnviado());
    }
}
