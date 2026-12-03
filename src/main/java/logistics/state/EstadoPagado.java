package logistics.state;

import java.util.function.Consumer;


public final class EstadoPagado extends EstadoEditable {
    @Override public String getNombre() { return "Pagado"; }

    @Override
    public void preparar(Consumer<EstadoPedido> cambiarEstado) {
        cambiarEstado.accept(new EstadoEnPreparacion());
    }
}
