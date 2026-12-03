package co.uniajc.logistics;

final class Pendiente implements EstadoCancelable {
    public String nombre() { return "Pendiente"; }
    public void permitirValidacion() { }
    public void permitirCambioEnvio() { }

    public void pagar(Pedido pedido) {
        pedido.exigirValidacion();
        pedido.exigirEnvio();
        pedido.transicionar(new Pagado());
    }
}
