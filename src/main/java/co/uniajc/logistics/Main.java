package co.uniajc.logistics;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;

public final class Main {
    private static final Direccion CALI = new Direccion("Cali", "nacional");
    private static final Direccion QUITO = new Direccion("Quito", "andina");

    private Main() { }

    public static void main(String[] args) {
        var catalogo = new CatalogoEstrategiasEnvio(Main.class.getClassLoader());
        var cobertura = new ValidadorCobertura(Set.of(CALI, QUITO), null);
        var cadena = new ValidadorStock(new ValidadorFraude(500_000, cobertura));
        var pedido = new Pedido("UL-001", "Daniela", true,
                List.of(new Linea("Cuaderno", 2, 10, 25_000, 0.5)), CALI, cadena);
        var bodega = new BodegaListener();
        var auditoria = new AuditoriaLogger();
        var historial = new HistorialComandos();
        pedido.suscribir(new ClienteNotificador(System.out));
        pedido.suscribir(bodega);
        pedido.suscribir(auditoria);

        try (var entrada = new Scanner(System.in)) {
            pedido.validarPedido();
            System.out.println("Pedido UL-001 validado. Seleccione los envíos de la demostración.");
            if (!elegirEnvio(entrada, catalogo, pedido) || !elegirEnvio(entrada, catalogo, pedido)) {
                return;
            }
            historial.ejecutar(new AplicarDescuentoCommand(pedido, 5_000));
            System.out.printf("Total con descuento: %d COP%n", pedido.total());
            historial.undo();
            historial.ejecutar(new CambiarDireccionCommand(pedido, QUITO, cobertura));
            System.out.printf("Dirección modificada: %s, total: %d COP%n",
                    pedido.direccion().destino(), pedido.total());
            historial.undo();
            System.out.printf("Dirección restaurada: %s, total: %d COP%n",
                    pedido.direccion().destino(), pedido.total());
            pedido.pagar();
            System.out.println("Órdenes de alistamiento: " + bodega.alistamientos());
            pedido.preparar();
            pedido.enviar();
            try {
                pedido.cancelar();
            } catch (ErrorPedido error) {
                System.out.println(error.getMessage());
            }
            pedido.entregar();
            for (EventoPedido evento : auditoria.eventos()) {
                System.out.printf("%s | %s -> %s%n", evento.momento(), evento.anterior(), evento.nuevo());
            }
        } catch (ErrorPedido error) {
            System.out.println("Procesamiento detenido: " + error.getMessage());
        }
    }

    private static boolean elegirEnvio(Scanner entrada, CatalogoEstrategiasEnvio catalogo, Pedido pedido) {
        System.out.println("Escriba la clave de envío o salir:");
        for (EstrategiaEnvio opcion : catalogo.opciones()) {
            System.out.printf("  %s - %s%n", opcion.clave(), opcion.nombre());
        }
        while (entrada.hasNextLine()) {
            String clave = entrada.nextLine().strip().toLowerCase(Locale.ROOT);
            if (clave.equals("salir")) {
                return false;
            }
            try {
                catalogo.seleccionar(pedido, clave);
                System.out.printf("Tarifa: %d COP | Total: %d COP%n", pedido.costoEnvio(), pedido.total());
                return true;
            } catch (ErrorPedido error) {
                System.out.println(error.getMessage() + ". Intente otra vez.");
            }
        }
        return false;
    }
}
