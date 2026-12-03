package logistics.strategy;


import logistics.modelo.Pedido;

public final class EnvioExpress implements EstrategiaEnvio {
    private static final double TARIFA_BASE = 10_000;
    private static final double PRIORIDAD = 5_000;

    @Override public String getNombre() { return "Express"; }

    @Override
    public double calcularCosto(Pedido pedido) {
        return TARIFA_BASE * 1.8 + PRIORIDAD;
    }
}
