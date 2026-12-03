package co.uniajc.logistics;

interface EstadoPedido {
    String nombre();
    default void pagar(Pedido pedido) { rechazar("pagar"); }
    default void preparar(Pedido pedido) { rechazar("preparar"); }
    default void enviar(Pedido pedido) { rechazar("enviar"); }
    default void entregar(Pedido pedido) { rechazar("entregar"); }
    default void cancelar(Pedido pedido) { rechazar("cancelar"); }
    default void permitirValidacion() { rechazar("validar"); }
    default void permitirCambioEnvio() { rechazar("cambiar el envío"); }
    default void permitirAdministracion() { rechazar("modificar el pedido"); }

    private void rechazar(String operacion) {
        throw new ErrorPedido("No se puede " + operacion + " desde " + nombre());
    }
}
