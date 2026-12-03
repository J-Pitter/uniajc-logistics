package co.uniajc.logistics;

public class ErrorPedido extends RuntimeException {
    public ErrorPedido(String mensaje) {
        super(mensaje);
    }
}
