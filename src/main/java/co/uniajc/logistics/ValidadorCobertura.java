package co.uniajc.logistics;

public final class ValidadorCobertura extends ValidadorPedido {
    private final java.util.Set<Direccion> rutas;

    public ValidadorCobertura(java.util.Set<Direccion> rutas, ValidadorPedido siguiente) {
        super(siguiente);
        this.rutas = java.util.Set.copyOf(rutas);
    }

    public void verificarDireccion(Direccion direccion) {
        if (!rutas.contains(direccion)) {
            throw new ErrorPedido("Sin cobertura para " + direccion.destino());
        }
    }

    protected void verificar(Pedido pedido) {
        verificarDireccion(pedido.direccion());
    }
}
