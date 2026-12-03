package logistics.strategy;

import java.util.Map;
import logistics.modelo.Direccion.Zona;

import logistics.modelo.Pedido;

public final class EnvioInternacional implements EstrategiaEnvio {
    private static final Map<Zona, Double> TARIFA_ZONA = Map.of(
            Zona.NACIONAL, 30_000.0, Zona.AMERICA, 60_000.0, Zona.RESTO_DEL_MUNDO, 100_000.0);
    private static final double RECARGO_ARANCELARIO = 12_000;

    @Override public String getNombre() { return "Internacional"; }

    @Override
    public double calcularCosto(Pedido pedido) {
        return TARIFA_ZONA.get(pedido.getDireccion().zona()) + RECARGO_ARANCELARIO;
    }
}
