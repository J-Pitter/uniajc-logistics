package logistics.strategy;


import logistics.modelo.Pedido;

public final class EnvioEstandar implements EstrategiaEnvio {
    private static final double TARIFA_BASE = 10_000;
    private static final double COSTO_POR_KG = 2_000;

    @Override public String getNombre() { return "Estándar"; }

    @Override
    public double calcularCosto(Pedido pedido) {
        return TARIFA_BASE + COSTO_POR_KG * pedido.getPesoKg();
    }
}
