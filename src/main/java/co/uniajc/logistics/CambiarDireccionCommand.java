package co.uniajc.logistics;

public record CambiarDireccionCommand(Pedido pedido, Direccion nueva,
                                      ValidadorCobertura cobertura) implements ComandoPedido {
    public Runnable ejecutar() {
        Direccion anterior = pedido.direccion();
        pedido.cambiarDireccion(nueva, cobertura);
        return () -> pedido.cambiarDireccion(anterior, cobertura);
    }
}
