package co.uniajc.logistics;

public final class EnvioEstandar implements EstrategiaEnvio {
    public String clave() { return "estandar"; }
    public String nombre() { return "Estándar"; }

    public long calcular(Pedido pedido) {
        return 8_000 + Math.round(pedido.pesoTotal() * 2_000);
    }
}
