package logistics.observer;


import java.util.Objects;
import java.util.function.Consumer;

public final class BodegaListener implements ObservadorPedido {
    private final Consumer<String> salida;

    public BodegaListener(Consumer<String> salida) {
        this.salida = Objects.requireNonNull(salida);
    }

    @Override
    public void actualizar(EventoPedido evento) {
        if ("Pagado".equals(evento.estadoNuevo())) {
            salida.accept("[Bodega] Orden de alistamiento para " + evento.pedidoId());
        }
    }
}
