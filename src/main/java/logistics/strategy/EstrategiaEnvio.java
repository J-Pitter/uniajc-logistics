package logistics.strategy;


import logistics.modelo.Pedido;

public interface EstrategiaEnvio {
    String getNombre();
    double calcularCosto(Pedido pedido);
}
