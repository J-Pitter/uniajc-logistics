package co.uniajc.logistics;

final class Pagado implements EstadoCancelable {
    public String nombre() { return "Pagado"; }
    public void preparar(Pedido pedido) {
        pedido.transicionar(new EnPreparacion());
    }
}
