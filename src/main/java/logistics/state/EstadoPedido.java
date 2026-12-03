package logistics.state;


import logistics.modelo.TransicionInvalidaException;
import java.util.function.Consumer;

public interface EstadoPedido {
    String getNombre();

    // El contexto proporciona la operación que confirma una transición.
    default void pagar(Consumer<EstadoPedido> cambiarEstado) {
        throw new TransicionInvalidaException(getNombre(), "pagar");
    }

    default void preparar(Consumer<EstadoPedido> cambiarEstado) {
        throw new TransicionInvalidaException(getNombre(), "preparar");
    }

    default void enviar(Consumer<EstadoPedido> cambiarEstado) {
        throw new TransicionInvalidaException(getNombre(), "enviar");
    }

    default void entregar(Consumer<EstadoPedido> cambiarEstado) {
        throw new TransicionInvalidaException(getNombre(), "entregar");
    }

    default void cancelar(Consumer<EstadoPedido> cambiarEstado) {
        throw new TransicionInvalidaException(getNombre(), "cancelar");
    }

    default void verificarCambioEnvio() {
        throw new TransicionInvalidaException(getNombre(), "cambiar la modalidad de envío");
    }

    default void verificarEdicion() {
        throw new TransicionInvalidaException(getNombre(), "editar o deshacer una edición");
    }
}
