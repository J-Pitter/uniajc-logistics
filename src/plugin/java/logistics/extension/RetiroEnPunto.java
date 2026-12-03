package logistics.extension;

import logistics.modelo.Pedido;
import logistics.strategy.EstrategiaEnvio;

public final class RetiroEnPunto implements EstrategiaEnvio {
    @Override public String getNombre() { return "Retiro en punto"; }
    @Override public double calcularCosto(Pedido pedido) { return 0; }
}
