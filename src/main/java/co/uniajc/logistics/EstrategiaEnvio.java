package co.uniajc.logistics;

public interface EstrategiaEnvio {
    String clave();
    String nombre();
    long calcular(Pedido pedido);
}
