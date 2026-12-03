package logistics.command;


import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

public final class HistorialComandos {
    private final Deque<ComandoPedido> historial = new ArrayDeque<>();

    public void ejecutar(ComandoPedido comando) {
        Objects.requireNonNull(comando).ejecutar();
        historial.push(comando);
    }

    public boolean deshacerUltimo() {
        if (historial.isEmpty()) return false;
        historial.element().undo();
        historial.pop();
        return true;
    }
}
