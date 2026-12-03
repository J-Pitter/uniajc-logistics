package co.uniajc.logistics;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MotorPedidosTest {
    private final Direccion cali = new Direccion("Cali", "nacional");
    private final Direccion quito = new Direccion("Quito", "andina");
    private final ValidadorCobertura cobertura = new ValidadorCobertura(Set.of(cali, quito), null);
    private final ValidadorPedido cadena = new ValidadorStock(new ValidadorFraude(100_000, cobertura));
    private final CatalogoEstrategiasEnvio catalogo =
            new CatalogoEstrategiasEnvio(getClass().getClassLoader());

    private Pedido crear(int stock, long precio, boolean historial, Direccion direccion, ValidadorPedido validador) {
        return new Pedido("P-1", "Ana", historial, List.of(new Linea("Cuaderno", 2, stock, precio, 1)),
                direccion, validador);
    }

    private Pedido pendiente() {
        return crear(5, 20_000, false, cali, cadena);
    }

    private Pedido listoParaPagar() {
        Pedido pedido = pendiente();
        pedido.validarPedido();
        catalogo.seleccionar(pedido, "estandar");
        return pedido;
    }

    private Pedido enviado() {
        Pedido pedido = listoParaPagar();
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        return pedido;
    }

    @Test void exigeValidacionParaPagar() {
        Pedido pedido = pendiente();
        catalogo.seleccionar(pedido, "estandar");
        assertThrows(ErrorPedido.class, pedido::pagar);
        pedido.validarPedido();
        pedido.pagar();
        assertEquals("Pagado", pedido.estado());
    }

    @Test void rechazoDeStockDetieneCadenaYConservaMotivo() {
        var espia = new ValidadorPedido(null) {
            protected void verificar(Pedido pedido) { fail("La cadena debió detenerse"); }
        };
        Pedido pedido = crear(1, 20_000, false, cali, new ValidadorStock(espia));
        var error = assertThrows(ErrorPedido.class, pedido::validarPedido);
        assertEquals("Stock insuficiente para Cuaderno", error.getMessage());
        assertEquals(List.of(error.getMessage()), pedido.rechazos());
    }

    @Test void rechazaFraudeSinHistorial() {
        Pedido pedido = crear(5, 60_000, false, cali, cadena);
        assertEquals("Monto sospechoso para un cliente sin historial",
                assertThrows(ErrorPedido.class, pedido::validarPedido).getMessage());
    }

    @Test void rechazaDestinoSinCobertura() {
        Pedido pedido = crear(5, 20_000, true, new Direccion("Sin ruta", "global"), cadena);
        assertEquals("Sin cobertura para Sin ruta",
                assertThrows(ErrorPedido.class, pedido::validarPedido).getMessage());
    }

    @Test void pendienteNoPuedePrepararse() {
        Pedido pedido = listoParaPagar();
        assertThrows(ErrorPedido.class, pedido::preparar);
        assertEquals("Pendiente", pedido.estado());
    }

    @Test void cancelaDesdeLosTresEstadosPermitidos() {
        Pedido pendiente = listoParaPagar();
        Pedido pagado = listoParaPagar();
        Pedido enPreparacion = listoParaPagar();
        pagado.pagar();
        enPreparacion.pagar();
        enPreparacion.preparar();
        for (Pedido pedido : List.of(pendiente, pagado, enPreparacion)) {
            pedido.cancelar();
            assertEquals("Cancelado", pedido.estado());
        }
    }

    @Test void enviadoNoPuedeCancelarseYEntregadoEsTerminal() {
        Pedido pedido = enviado();
        assertThrows(ErrorPedido.class, pedido::cancelar);
        assertEquals("Enviado", pedido.estado());
        pedido.entregar();
        assertThrows(ErrorPedido.class, pedido::entregar);
        assertThrows(ErrorPedido.class, pedido::cancelar);
        assertThrows(ErrorPedido.class, () -> pedido.cambiarEnvio(new EnvioExpress()));
        assertEquals("Entregado", pedido.estado());
    }

    @Test void recalculaAlCambiarModalidadAntesDePagar() {
        Pedido pedido = listoParaPagar();
        assertEquals(52_000, pedido.total());
        catalogo.seleccionar(pedido, "express");
        assertEquals(60_400, pedido.total());
        catalogo.seleccionar(pedido, "internacional");
        assertEquals(82_000, pedido.total());
        pedido.pagar();
        assertThrows(ErrorPedido.class, () -> catalogo.seleccionar(pedido, "estandar"));
    }

    @Test void cargaYSeleccionaNuevaEstrategiaSinModificarClasesExistentes() {
        Pedido pedido = listoParaPagar();
        assertTrue(catalogo.opciones().stream().anyMatch(opcion -> opcion.clave().equals("retiro")));
        catalogo.seleccionar(pedido, "retiro");
        assertEquals(pedido.subtotal(), pedido.total());
    }

    @Test void publicaTransicionesExitosasYBodegaActuaSoloAlPagar() {
        Pedido pedido = listoParaPagar();
        var salida = new ByteArrayOutputStream();
        var bodega = new BodegaListener();
        var auditoria = new AuditoriaLogger();
        pedido.suscribir(new ClienteNotificador(new PrintStream(salida)));
        pedido.suscribir(bodega);
        pedido.suscribir(auditoria);
        assertThrows(ErrorPedido.class, pedido::preparar);
        assertTrue(auditoria.eventos().isEmpty());
        pedido.pagar();
        pedido.preparar();
        assertEquals(List.of("P-1"), bodega.alistamientos());
        assertTrue(salida.toString().contains("Ana"));
        assertEquals(List.of("Pagado", "EnPreparacion"),
                auditoria.eventos().stream().map(EventoPedido::nuevo).toList());
        assertEquals("Pendiente", auditoria.eventos().get(0).anterior());
        assertNotNull(auditoria.eventos().get(0).momento());
    }

    @Test void deshaceDireccionYDescuentoEnOrdenInverso() {
        Pedido pedido = listoParaPagar();
        var historial = new HistorialComandos();
        historial.ejecutar(new AplicarDescuentoCommand(pedido, 5_000));
        assertEquals(47_000, pedido.total());
        historial.ejecutar(new CambiarDireccionCommand(pedido, quito, cobertura));
        assertEquals(quito, pedido.direccion());
        historial.undo();
        assertEquals(cali, pedido.direccion());
        historial.undo();
        assertEquals(52_000, pedido.total());
        assertEquals(List.of(false, false, true, true),
                historial.registros().stream().map(HistorialComandos.Registro::reversion).toList());
    }

    @Test void noDeshaceNiRegistraReversionDespuesDelDespacho() {
        Pedido pedido = listoParaPagar();
        var historial = new HistorialComandos();
        historial.ejecutar(new CambiarDireccionCommand(pedido, quito, cobertura));
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        assertThrows(ErrorPedido.class, historial::undo);
        assertEquals(quito, pedido.direccion());
        assertEquals(1, historial.registros().size());
    }
}
