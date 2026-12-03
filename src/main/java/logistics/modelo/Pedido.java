package logistics.modelo;


import java.util.Objects;
import logistics.chain.ValidadorPedido;
import logistics.state.EstadoPedido;
import logistics.state.EstadoPendiente;

public final class Pedido {
    private final String id;
    private final String cliente;
    private final double subtotal;
    private final double pesoKg;
    private final int cantidadSolicitada;
    private final int stockDisponible;
    private final boolean historialValido;
    private Direccion direccion;
    private EstadoPedido estadoActual = new EstadoPendiente();
    private final ValidadorPedido validadorPedido;

    public Pedido(String id, String cliente, double subtotal, double pesoKg,
                  int cantidadSolicitada, int stockDisponible, boolean historialValido,
                  Direccion direccion, ValidadorPedido validadorPedido) {
        this.id = Objects.requireNonNull(id);
        this.cliente = Objects.requireNonNull(cliente);
        if (id.isBlank() || cliente.isBlank() || !Double.isFinite(subtotal) || subtotal < 0
                || !Double.isFinite(pesoKg) || pesoKg < 0 || cantidadSolicitada <= 0
                || stockDisponible < 0) {
            throw new IllegalArgumentException("Datos de pedido inválidos");
        }
        this.subtotal = subtotal;
        this.pesoKg = pesoKg;
        this.cantidadSolicitada = cantidadSolicitada;
        this.stockDisponible = stockDisponible;
        this.historialValido = historialValido;
        this.direccion = Objects.requireNonNull(direccion);
        this.validadorPedido = Objects.requireNonNull(validadorPedido);
    }

    public void validarPedido() { validadorPedido.validar(this); }

    public String getEstado() { return estadoActual.getNombre(); }

    public void pagar() {
        estadoActual.pagar(nuevoEstado -> {
            validarPedido();
            setEstadoActual(nuevoEstado);
        });
    }

    public void preparar() { estadoActual.preparar(this::setEstadoActual); }
    public void enviar() { estadoActual.enviar(this::setEstadoActual); }
    public void entregar() { estadoActual.entregar(this::setEstadoActual); }
    public void cancelar() { estadoActual.cancelar(this::setEstadoActual); }

    private void setEstadoActual(EstadoPedido nuevoEstado) {
        estadoActual = nuevoEstado;
    }

    public String getId() { return id; }
    public String getCliente() { return cliente; }
    public double getSubtotal() { return subtotal; }
    public double getPesoKg() { return pesoKg; }
    public int getCantidadSolicitada() { return cantidadSolicitada; }
    public int getStockDisponible() { return stockDisponible; }
    public boolean tieneHistorialValido() { return historialValido; }
    public Direccion getDireccion() { return direccion; }
}
