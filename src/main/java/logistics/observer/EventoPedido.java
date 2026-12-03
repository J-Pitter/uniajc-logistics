package logistics.observer;


import java.time.Instant;

public record EventoPedido(String pedidoId, String cliente, Instant instante,
                           String estadoAnterior, String estadoNuevo) {}
