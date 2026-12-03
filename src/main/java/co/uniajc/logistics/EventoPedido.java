package co.uniajc.logistics;

public record EventoPedido(String pedidoId, String cliente, String anterior,
                           String nuevo, java.time.Instant momento) { }
