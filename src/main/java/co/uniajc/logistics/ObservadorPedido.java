package co.uniajc.logistics;

@FunctionalInterface
public interface ObservadorPedido {
    void actualizar(EventoPedido evento);
}
