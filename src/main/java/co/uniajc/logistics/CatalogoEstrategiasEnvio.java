package co.uniajc.logistics;

import java.util.List;
import java.util.ServiceLoader;
import java.util.TreeMap;

public final class CatalogoEstrategiasEnvio {
    private final TreeMap<String, EstrategiaEnvio> estrategias = new TreeMap<>();

    public CatalogoEstrategiasEnvio(ClassLoader cargador) {
        for (EstrategiaEnvio opcion : ServiceLoader.load(EstrategiaEnvio.class, cargador)) {
            if (estrategias.putIfAbsent(opcion.clave(), opcion) != null) {
                throw new IllegalStateException("Estrategia duplicada: " + opcion.clave());
            }
        }
    }

    public List<EstrategiaEnvio> opciones() {
        return List.copyOf(estrategias.values());
    }

    public void seleccionar(Pedido pedido, String clave) {
        EstrategiaEnvio opcion = estrategias.get(clave);
        if (opcion == null) {
            throw new ErrorPedido("Modalidad desconocida: " + clave);
        }
        pedido.cambiarEnvio(opcion);
    }
}
