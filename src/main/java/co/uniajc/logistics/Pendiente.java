package co.uniajc.logistics;

final class Pendiente implements EstadoCancelable {
    public String nombre() { return "Pendiente"; }

    public void pagar(Pedido pedido) {
        pedido.exigirValidacion();
        pedido.transicionar(new Pagado());
    }
}
