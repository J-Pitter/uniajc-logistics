package logistics.command;


import java.util.Objects;
import logistics.modelo.Pedido;
import logistics.modelo.Direccion;

public final class CambiarDireccionCommand implements ComandoPedido {
    private final Pedido pedido;
    private final Direccion nuevoValor;
    private Direccion valorAnterior;

    public CambiarDireccionCommand(Pedido pedido, Direccion direccion) {
        this.pedido = Objects.requireNonNull(pedido);
        this.nuevoValor = Objects.requireNonNull(direccion);
    }

    @Override
    public void ejecutar() {
        if (valorAnterior != null) throw new IllegalStateException("El comando ya fue ejecutado");
        Direccion anterior = pedido.getDireccion();
        pedido.cambiarDireccion(nuevoValor);
        valorAnterior = anterior;
    }

    @Override
    public void undo() {
        if (valorAnterior == null) throw new IllegalStateException("El comando no está ejecutado");
        pedido.cambiarDireccion(valorAnterior);
        valorAnterior = null;
    }
}
