package logistics.strategy;


import java.util.List;
import java.util.ServiceLoader;
import logistics.modelo.Pedido;

public final class CatalogoEnvios {
    private final List<EstrategiaEnvio> opciones;

    public CatalogoEnvios(ClassLoader cargador) {
        opciones = ServiceLoader.load(EstrategiaEnvio.class, cargador)
                .stream().map(ServiceLoader.Provider::get).toList();
        if (opciones.isEmpty()) throw new IllegalStateException("No se encontraron estrategias de envío");
    }

    public CatalogoEnvios() {
        this(Thread.currentThread().getContextClassLoader());
    }

    public List<String> listar() {
        return opciones.stream().map(EstrategiaEnvio::getNombre).toList();
    }

    public void seleccionar(Pedido pedido, int numero) {
        if (numero < 1 || numero > opciones.size()) {
            throw new IllegalArgumentException("Opción de envío fuera del menú: " + numero);
        }
        pedido.setEstrategiaEnvio(opciones.get(numero - 1));
    }
}
