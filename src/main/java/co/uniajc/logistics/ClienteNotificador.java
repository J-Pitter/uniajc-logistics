package co.uniajc.logistics;

public record ClienteNotificador(java.io.PrintStream salida) implements ObservadorPedido {
    public void actualizar(EventoPedido evento) {
        salida.printf("Notificación a %s: %s pasó a %s%n",
                evento.cliente(), evento.pedidoId(), evento.nuevo());
    }
}
