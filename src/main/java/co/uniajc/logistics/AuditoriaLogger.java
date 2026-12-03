package co.uniajc.logistics;

import java.util.ArrayList;
import java.util.List;

public final class AuditoriaLogger implements ObservadorPedido {
    private final List<EventoPedido> eventos = new ArrayList<>();

    public void actualizar(EventoPedido evento) {
        eventos.add(evento);
    }

    public List<EventoPedido> eventos() {
        return List.copyOf(eventos);
    }
}
