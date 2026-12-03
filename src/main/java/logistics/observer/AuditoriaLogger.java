package logistics.observer;


import java.util.ArrayList;
import java.util.List;

public final class AuditoriaLogger implements ObservadorPedido {
    private final List<EventoPedido> historial = new ArrayList<>();

    @Override
    public void actualizar(EventoPedido evento) {
        historial.add(evento);
    }

    public List<EventoPedido> getHistorial() { return List.copyOf(historial); }
}
