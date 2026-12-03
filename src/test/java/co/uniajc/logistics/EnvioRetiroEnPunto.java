package co.uniajc.logistics;

public final class EnvioRetiroEnPunto implements EstrategiaEnvio {
    public String clave() { return "retiro"; }
    public String nombre() { return "Retiro en punto"; }
    public long calcular(Pedido pedido) { return 0; }
}
