package co.uniajc.logistics;

interface EstadoCancelable extends EstadoPedido {
    default void cancelar(Pedido pedido) {
        pedido.transicionar(new Cancelado());
    }
    default void permitirAdministracion() { }

}
