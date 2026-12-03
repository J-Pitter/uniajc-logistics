package logistics.command;


import java.util.Objects;
import logistics.modelo.Pedido;


public final class AplicarDescuentoCommand implements ComandoPedido {
    private final Pedido pedido;
    private final Double nuevoValor;
    private Double valorAnterior;

    public AplicarDescuentoCommand(Pedido pedido, Double descuento) {
        this.pedido = Objects.requireNonNull(pedido);
        this.nuevoValor = Objects.requireNonNull(descuento);
    }

    @Override
    public void ejecutar() {
        if (valorAnterior != null) throw new IllegalStateException("El comando ya fue ejecutado");
        Double anterior = pedido.getDescuento();
        pedido.aplicarDescuento(nuevoValor);
        valorAnterior = anterior;
    }

    @Override
    public void undo() {
        if (valorAnterior == null) throw new IllegalStateException("El comando no está ejecutado");
        pedido.aplicarDescuento(valorAnterior);
        valorAnterior = null;
    }
}
