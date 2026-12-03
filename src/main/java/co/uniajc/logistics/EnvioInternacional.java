package co.uniajc.logistics;

public final class EnvioInternacional implements EstrategiaEnvio {
    private final java.util.Map<String, Long> tarifas = java.util.Map.of("nacional", 30_000L, "andina", 45_000L);

    public String clave() { return "internacional"; }
    public String nombre() { return "Internacional"; }

    public long calcular(Pedido pedido) {
        return tarifas.getOrDefault(pedido.direccion().zona(), 75_000L) + 12_000;
    }
}
