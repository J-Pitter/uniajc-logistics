package co.uniajc.logistics;

public final class EnvioExpress implements EstrategiaEnvio {
    public String clave() { return "express"; }
    public String nombre() { return "Express"; }

    public long calcular(Pedido pedido) {
        return 8_000 * 18 / 10 + 6_000;
    }
}
