package logistics.chain;


import logistics.modelo.Pedido;
import logistics.modelo.ValidacionPedidoException;

public final class ValidadorCobertura extends ValidadorPedido {
    
    @Override
    protected void ejecutarValidacion(Pedido pedido) {
        if (!pedido.getDireccion().coberturaValida()) {
            throw new ValidacionPedidoException("Sin cobertura logística para " + pedido.getDireccion().destino() + "");
        }
    }
}
