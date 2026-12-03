package logistics.modelo;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.time.Instant;
import logistics.observer.EventoPedido;
import logistics.observer.ObservadorPedido;
import logistics.chain.ValidadorPedido;
import logistics.state.EstadoPedido;
import logistics.state.EstadoPendiente;
import logistics.strategy.EstrategiaEnvio;

public final class Pedido {
    private final String id;
    private final String cliente;
    private final double subtotal;
    private final double pesoKg;
    private final int cantidadSolicitada;
    private final int stockDisponible;
    private final boolean historialValido;
    private Direccion direccion;
    private double descuento;
    private final List<ObservadorPedido> observadores = new ArrayList<>();
    private EstrategiaEnvio estrategiaEnvio;
    private EstadoPedido estadoActual = new EstadoPendiente();
    private final ValidadorPedido validadorPedido;

    public Pedido(String id, String cliente, double subtotal, double pesoKg,
                  int cantidadSolicitada, int stockDisponible, boolean historialValido,
                  Direccion direccion, ValidadorPedido validadorPedido,
                  EstrategiaEnvio estrategiaEnvio) {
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
        this.estrategiaEnvio = Objects.requireNonNull(estrategiaEnvio);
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
        String anterior = estadoActual.getNombre();
        estadoActual = nuevoEstado;
        notificarObservadores(new EventoPedido(id, cliente, Instant.now(), anterior, nuevoEstado.getNombre()));
    }

    public void setEstrategiaEnvio(EstrategiaEnvio estrategia) {
        estadoActual.verificarCambioEnvio();
        estrategiaEnvio = Objects.requireNonNull(estrategia);
    }

    public String getNombreEnvio() { return estrategiaEnvio.getNombre(); }
    public double calcularCostoEnvio() { return estrategiaEnvio.calcularCosto(this); }
    public double calcularTotal() { return subtotal - descuento + calcularCostoEnvio(); }

    public void agregarObservador(ObservadorPedido observador) {
        observadores.add(Objects.requireNonNull(observador));
    }

    private void notificarObservadores(EventoPedido evento) {
        for (ObservadorPedido observador : List.copyOf(observadores)) {
            try {
                observador.actualizar(evento);
            } catch (RuntimeException error) {
                System.getLogger(Pedido.class.getName()).log(
                        System.Logger.Level.WARNING, "Falló un observador del pedido " + id, error);
            }
        }
    }

    public double getDescuento() { return descuento; }

    public void aplicarDescuento(double importe) {
        estadoActual.verificarEdicion();
        if (!Double.isFinite(importe) || importe < 0 || importe > subtotal) {
            throw new IllegalArgumentException("Descuento fuera del rango permitido");
        }
        descuento = importe;
    }

    public void cambiarDireccion(Direccion nuevaDireccion) {
        estadoActual.verificarEdicion();
        Direccion anterior = direccion;
        direccion = Objects.requireNonNull(nuevaDireccion);
        try {
            validarPedido();
        } catch (RuntimeException error) {
            direccion = anterior;
            throw error;
        }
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
