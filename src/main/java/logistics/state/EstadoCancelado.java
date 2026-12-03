package logistics.state;


public final class EstadoCancelado implements EstadoPedido {
    @Override public String getNombre() { return "Cancelado"; }
}
