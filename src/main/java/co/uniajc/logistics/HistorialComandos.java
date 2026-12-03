package co.uniajc.logistics;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class HistorialComandos {
    public record Registro(Instant momento, String comando, boolean reversion) { }
    private record Operacion(String nombre, Runnable undo) { }

    private final Deque<Operacion> pendientes = new ArrayDeque<>();
    private final List<Registro> registros = new ArrayList<>();

    public void ejecutar(ComandoPedido comando) {
        String nombre = comando.getClass().getSimpleName();
        pendientes.push(new Operacion(nombre, comando.ejecutar()));
        registros.add(new Registro(Instant.now(), nombre, false));
    }

    public void undo() {
        Operacion ultima = pendientes.peek();
        if (ultima == null) {
            throw new ErrorPedido("No hay operaciones para deshacer");
        }
        ultima.undo().run();
        pendientes.pop();
        registros.add(new Registro(Instant.now(), ultima.nombre(), true));
    }

    public List<Registro> registros() {
        return List.copyOf(registros);
    }
}
