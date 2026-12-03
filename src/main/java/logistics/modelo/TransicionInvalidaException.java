package logistics.modelo;


public final class TransicionInvalidaException extends RuntimeException {
    public TransicionInvalidaException(String estado, String accion) {
        super("No se permite " + accion + " en estado " + estado);
    }
}
