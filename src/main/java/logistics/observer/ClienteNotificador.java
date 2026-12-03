package logistics.observer;


import java.util.Objects;
import java.util.function.Consumer;

public final class ClienteNotificador implements ObservadorPedido {
    private final Consumer<String> salida;

    public ClienteNotificador(Consumer<String> salida) {
        this.salida = Objects.requireNonNull(salida);
    }

    @Override
    public void actualizar(EventoPedido evento) {
        salida.accept("[Cliente] " + evento.cliente() + ": pedido " + evento.pedidoId()
                + " en estado " + evento.estadoNuevo());
    }
}
