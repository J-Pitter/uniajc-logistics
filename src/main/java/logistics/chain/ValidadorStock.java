package logistics.chain;


import logistics.modelo.Pedido;
import logistics.modelo.ValidacionPedidoException;

public final class ValidadorStock extends ValidadorPedido {
    
    @Override
    protected void ejecutarValidacion(Pedido pedido) {
        if (pedido.getCantidadSolicitada() > pedido.getStockDisponible()) {
            throw new ValidacionPedidoException("Stock insuficiente: solicitadas " + pedido.getCantidadSolicitada()
                    + ", disponibles " + pedido.getStockDisponible() + "");
        }
    }
}
