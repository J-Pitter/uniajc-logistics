package logistics;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;
import logistics.chain.*;
import logistics.command.*;
import logistics.modelo.*;
import logistics.observer.*;
import logistics.strategy.*;

public final class PruebasPedidos {
    private static final Direccion CALI = new Direccion("Cali", Direccion.Zona.NACIONAL, true);
    private static final Direccion QUITO = new Direccion("Quito", Direccion.Zona.AMERICA, true);
    private static final Direccion SIN_RUTA = new Direccion("Remoto", Direccion.Zona.AMERICA, false);
    private static int aprobadas;

    public static void main(String[] args) throws Exception {
        prueba("Stock corta la cadena y no genera evento", () -> {
            var stock = new ValidadorStock();
            stock.enlazarCon(new ValidadorPedido() {
                @Override protected void ejecutarValidacion(Pedido p) { throw new AssertionError("La cadena continuó"); }
            });
            var p = new Pedido("P", "Ana", 150_000, 3, 2, 1, true, CALI, stock, new EnvioEstandar());
            var aud = new AuditoriaLogger();
            p.agregarObservador(aud);
            falla(ValidacionPedidoException.class, "Stock insuficiente: solicitadas 2, disponibles 1", p::pagar);
            igual("Pendiente", p.getEstado());
            igual(List.of(), aud.getHistorial());
        });
        prueba("Fraude aplica umbral e historial", () -> {
            falla(ValidacionPedidoException.class, "Monto sospechoso", () -> Main.crear(2, 500_001, false, CALI).pagar());
            Main.crear(2, 500_001, true, CALI).pagar();
            Main.crear(2, 500_000, false, CALI).pagar();
        });
        prueba("Cobertura informa el destino rechazado", () ->
            falla(ValidacionPedidoException.class, "Sin cobertura logística para Remoto",
                    () -> Main.crear(2, 150_000, true, SIN_RUTA).validarPedido()));
        prueba("Monto mínimo rechaza y acepta el límite", () -> {
            falla(ValidacionPedidoException.class, "Subtotal inferior", () -> Main.crear(2, 9_999, true, CALI).pagar());
            Main.crear(2, 10_000, true, CALI).pagar();
        });
        prueba("Pendiente no puede pasar a preparación", () -> {
            var p = pedido();
            falla(TransicionInvalidaException.class, "preparar en estado Pendiente", p::preparar);
            igual("Pendiente", p.getEstado());
        });
        prueba("Cancelación permitida desde tres estados", () -> {
            var pendiente = pedido();
            pendiente.cancelar();
            igual("Cancelado", pendiente.getEstado());
            falla(TransicionInvalidaException.class, "Cancelado", pendiente::pagar);
            var pagado = pedido();
            pagado.pagar();
            pagado.cancelar();
            igual("Cancelado", pagado.getEstado());
            var preparando = pedido();
            preparando.pagar();
            preparando.preparar();
            preparando.cancelar();
            igual("Cancelado", preparando.getEstado());
        });
        prueba("Enviado no se puede cancelar", () -> {
            var p = pedido();
            despachar(p);
            falla(TransicionInvalidaException.class, "cancelar en estado Enviado", p::cancelar);
            igual("Enviado", p.getEstado());
        });
        prueba("Entregado bloquea transiciones y ediciones", () -> {
            var p = pedido();
            despachar(p);
            p.entregar();
            for (Runnable accion : List.<Runnable>of(p::pagar, p::preparar, p::enviar, p::entregar,
                    p::cancelar, () -> p.cambiarDireccion(QUITO), () -> p.aplicarDescuento(100),
                    () -> p.setEstrategiaEnvio(new EnvioExpress()))) {
                falla(TransicionInvalidaException.class, "Entregado", accion);
            }
            igual("Entregado", p.getEstado());
        });
        prueba("Strategy recalcula tres tarifas sobre el mismo pedido", () -> {
            var p = Main.crear(2, 150_000, true, QUITO);
            var c = new CatalogoEnvios();
            igual(166_000.0, p.calcularTotal());
            c.seleccionar(p, 1);
            igual(222_000.0, p.calcularTotal());
            c.seleccionar(p, 3);
            igual(173_000.0, p.calcularTotal());
            c.seleccionar(p, 2);
            igual(166_000.0, p.calcularTotal());
        });
        prueba("Pago fija la modalidad de envío", () -> {
            var p = pedido();
            p.pagar();
            falla(TransicionInvalidaException.class, "cambiar la modalidad", () -> new CatalogoEnvios().seleccionar(p, 3));
            igual("Estándar", p.getNombreEnvio());
        });
        prueba("JAR externo aparece en el menú real y aplica su tarifa", () -> comprobarPlugin(args[0]));
        prueba("Observer notifica cuatro transiciones y bodega solo procesa Pagado", () -> {
            var p = pedido();
            var cliente = new ArrayList<String>();
            var bodega = new ArrayList<String>();
            var aud = new AuditoriaLogger();
            p.agregarObservador(new ClienteNotificador(cliente::add));
            p.agregarObservador(new BodegaListener(bodega::add));
            p.agregarObservador(aud);
            despachar(p);
            p.entregar();
            igual(4, cliente.size());
            igual(1, bodega.size());
            igual(List.of("Pagado", "EnPreparacion", "Enviado", "Entregado"),
                    aud.getHistorial().stream().map(EventoPedido::estadoNuevo).toList());
            igual("Pendiente", aud.getHistorial().get(0).estadoAnterior());
            Objects.requireNonNull(aud.getHistorial().get(0).instante());
        });
        prueba("Command deshace dirección y descuento en orden LIFO", () -> {
            var p = pedido();
            var h = new HistorialComandos();
            h.ejecutar(new AplicarDescuentoCommand(p, 5_000.0));
            h.ejecutar(new CambiarDireccionCommand(p, QUITO));
            igual(161_000.0, p.calcularTotal());
            igual(QUITO, p.getDireccion());
            igual(true, h.deshacerUltimo());
            igual(CALI, p.getDireccion());
            igual(true, h.deshacerUltimo());
            igual(166_000.0, p.calcularTotal());
            igual(false, h.deshacerUltimo());
        });
        prueba("Despacho bloquea cambios y deshacer", () -> {
            var p = pedido();
            var h = new HistorialComandos();
            h.ejecutar(new AplicarDescuentoCommand(p, 5_000.0));
            despachar(p);
            falla(TransicionInvalidaException.class, "Enviado", h::deshacerUltimo);
            falla(TransicionInvalidaException.class, "Enviado", () -> h.ejecutar(new CambiarDireccionCommand(p, QUITO)));
            igual(5_000.0, p.getDescuento());
        });
        prueba("Cambio a dirección inválida revierte y no se registra", () -> {
            var p = pedido();
            var h = new HistorialComandos();
            falla(ValidacionPedidoException.class, "Sin cobertura", () -> h.ejecutar(new CambiarDireccionCommand(p, SIN_RUTA)));
            igual(CALI, p.getDireccion());
            igual(false, h.deshacerUltimo());
        });
        System.out.println("Resultado: " + aprobadas + " pruebas aprobadas.");
    }

    private static void comprobarPlugin(String jar) throws Exception {
        Thread hilo = Thread.currentThread();
        var original = hilo.getContextClassLoader();
        var salidaOriginal = System.out;
        var bytes = new ByteArrayOutputStream();
        URL url = Path.of(jar).toUri().toURL();
        try (var extendido = new URLClassLoader(new URL[]{url}, original);
             var salida = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            hilo.setContextClassLoader(extendido);
            int opcion = new CatalogoEnvios().listar().indexOf("Retiro en punto") + 1;
            if (opcion < 1) throw new AssertionError("Proveedor externo ausente");
            System.setOut(salida);
            Main.ejecutar(new Scanner(opcion + "\n0\n"), pedido());
            contiene(bytes.toString(StandardCharsets.UTF_8), opcion + ". Retiro en punto");
            contiene(bytes.toString(StandardCharsets.UTF_8), "Retiro en punto | envío 0.00 COP | total 150000.00 COP");
            contiene(bytes.toString(StandardCharsets.UTF_8), "Enviado -> Entregado");
        } finally {
            hilo.setContextClassLoader(original);
            System.setOut(salidaOriginal);
        }
    }

    private static Pedido pedido() { return Main.crear(2, 150_000, true, CALI); }
    private static void despachar(Pedido p) { p.pagar(); p.preparar(); p.enviar(); }

    private static void igual(Object esperado, Object actual) {
        if (!Objects.equals(esperado, actual)) throw new AssertionError("Esperado " + esperado + ", obtenido " + actual);
    }

    private static void contiene(String texto, String fragmento) {
        if (!texto.contains(fragmento)) throw new AssertionError("Falta " + fragmento + " en " + texto);
    }

    private static void falla(Class<? extends RuntimeException> tipo, String mensaje, Runnable accion) {
        try {
            accion.run();
        } catch (RuntimeException e) {
            if (!tipo.isInstance(e)) throw new AssertionError("Excepción inesperada", e);
            contiene(e.getMessage(), mensaje);
            return;
        }
        throw new AssertionError("Se esperaba " + tipo.getSimpleName());
    }

    private static void prueba(String nombre, Caso caso) throws Exception {
        caso.ejecutar();
        aprobadas++;
        System.out.println("OK " + nombre);
    }

    @FunctionalInterface
    private interface Caso { void ejecutar() throws Exception; }
}
