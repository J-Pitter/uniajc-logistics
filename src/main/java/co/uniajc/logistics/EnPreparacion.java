package co.uniajc.logistics;

final class EnPreparacion implements EstadoCancelable {
    public String nombre() { return "EnPreparacion"; }
    public void enviar(Pedido pedido) {
        pedido.transicionar(new Enviado());
    }
}
