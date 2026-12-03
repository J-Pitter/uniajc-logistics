package logistics;

import java.util.Locale;
import java.util.Scanner;
import logistics.chain.*;
import logistics.command.*;
import logistics.modelo.*;
import logistics.observer.*;
import logistics.strategy.*;

public final class Main {
    static Pedido crear(int stock, double subtotal, boolean historial, Direccion direccion) {
        var cadena = new ValidadorStock();
        cadena.enlazarCon(new ValidadorFraude(500_000)).enlazarCon(new ValidadorCobertura())
                .enlazarCon(new ValidadorMontoMinimo(10_000));
        return new Pedido("P-001", "Ana", subtotal, 3, 2, stock, historial,
                direccion, cadena, new EnvioEstandar());
    }

    public static void main(String[] args) {
        try (var entrada = new Scanner(System.in)) {
            ejecutar(entrada, crear(20, 150_000, true, new Direccion("Cali", Direccion.Zona.NACIONAL, true)));
        } catch (ValidacionPedidoException | TransicionInvalidaException e) {
            System.err.println("[Rechazo] " + e.getMessage());
        }
    }

    static void ejecutar(Scanner entrada, Pedido pedido) {
        var auditoria = new AuditoriaLogger();
        pedido.agregarObservador(new ClienteNotificador(System.out::println));
        pedido.agregarObservador(new BodegaListener(System.out::println));
        pedido.agregarObservador(auditoria);
        pedido.validarPedido();
        System.out.println("Pedido " + pedido.getId() + " validado.");
        mostrarTotal(pedido);
        if (!elegir(entrada, new CatalogoEnvios(), pedido)) return;
        var operaciones = new HistorialComandos();
        operaciones.ejecutar(new AplicarDescuentoCommand(pedido, 5_000.0));
        System.out.print("[Operador] Descuento aplicado. ");
        mostrarTotal(pedido);
        operaciones.ejecutar(new CambiarDireccionCommand(pedido, new Direccion("Quito", Direccion.Zona.AMERICA, true)));
        System.out.println("[Operador] Dirección temporal: " + pedido.getDireccion().destino());
        mostrarTotal(pedido);
        operaciones.deshacerUltimo();
        operaciones.deshacerUltimo();
        System.out.print("[Operador] Cambios deshechos. ");
        mostrarTotal(pedido);

        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();
        for (EventoPedido e : auditoria.getHistorial()) {
            System.out.printf("[Auditoría] %s %s %s -> %s%n",
                    e.instante(), e.pedidoId(), e.estadoAnterior(), e.estadoNuevo());
        }
    }

    private static boolean elegir(Scanner entrada, CatalogoEnvios catalogo, Pedido pedido) {
        var nombres = catalogo.listar();
        while (true) {
            System.out.println("¿Qué envío desea? Puede cambiarlo antes de pagar.");
            for (int i = 0; i < nombres.size(); i++) {
                System.out.printf("%d. %s%n", i + 1, nombres.get(i));
            }
            System.out.println("0. Confirmar y continuar al pago");
            if (!entrada.hasNextLine()) return false;
            try {
                int numero = Integer.parseInt(entrada.nextLine().trim());
                if (numero == 0) return true;
                catalogo.seleccionar(pedido, numero);
                mostrarTotal(pedido);
            } catch (IllegalArgumentException e) {
                System.out.println("Seleccione un número válido del menú.");
            }
        }
    }

    private static void mostrarTotal(Pedido pedido) {
        System.out.printf(Locale.ROOT, "%s | envío %.2f COP | total %.2f COP%n",
                pedido.getNombreEnvio(), pedido.calcularCostoEnvio(), pedido.calcularTotal());
    }
}
