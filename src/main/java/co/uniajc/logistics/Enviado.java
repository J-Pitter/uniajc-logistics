package co.uniajc.logistics;

final class Enviado implements EstadoPedido {
    public String nombre() { return "Enviado"; }
    public void entregar(Pedido pedido) {
        pedido.transicionar(new Entregado());
    }
}
