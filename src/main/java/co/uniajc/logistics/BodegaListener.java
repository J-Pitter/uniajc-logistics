package co.uniajc.logistics;

import java.util.ArrayList;
import java.util.List;

public final class BodegaListener implements ObservadorPedido {
    private final List<String> alistamientos = new ArrayList<>();

    public void actualizar(EventoPedido evento) {
        if (evento.nuevo().equals("Pagado")) {
            alistamientos.add(evento.pedidoId());
        }
    }

    public List<String> alistamientos() {
        return List.copyOf(alistamientos);
    }
}
