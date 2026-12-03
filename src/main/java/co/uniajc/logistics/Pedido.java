package co.uniajc.logistics;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Pedido {
    private final String id;
    private final String cliente;
    private final boolean clienteConHistorial;
    private final List<Linea> lineas;
    private final ValidadorPedido validadorPedido;
    private final List<String> rechazos = new ArrayList<>();
    private Direccion direccion;
    private boolean validado;
    private EstadoPedido estado = new Pendiente();
    private EstrategiaEnvio estrategia;
    private final List<ObservadorPedido> observadores = new ArrayList<>();
    private long descuento;

    public Pedido(String id, String cliente, boolean clienteConHistorial, List<Linea> lineas,
                  Direccion direccion, ValidadorPedido validadorPedido) {
        this.id = Objects.requireNonNull(id);
        this.cliente = Objects.requireNonNull(cliente);
        this.clienteConHistorial = clienteConHistorial;
        this.lineas = List.copyOf(lineas);
        if (this.lineas.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener productos");
        }
        this.direccion = Objects.requireNonNull(direccion);
        this.validadorPedido = Objects.requireNonNull(validadorPedido);
    }

    public String id() { return id; }
    public String cliente() { return cliente; }
    public boolean clienteConHistorial() { return clienteConHistorial; }
    public List<Linea> lineas() { return lineas; }
    public Direccion direccion() { return direccion; }
    public List<String> rechazos() { return List.copyOf(rechazos); }

    public long subtotal() {
        return lineas.stream().mapToLong(linea -> linea.precio() * linea.cantidad()).sum();
    }

    public double pesoTotal() {
        return lineas.stream().mapToDouble(linea -> linea.peso() * linea.cantidad()).sum();
    }

    public void validarPedido() {
        estado.permitirValidacion();
        validado = false;
        try {
            validadorPedido.validar(this);
            validado = true;
        } catch (ErrorPedido error) {
            rechazos.add(error.getMessage());
            throw error;
        }
    }
    public String estado() { return estado.nombre(); }
    public void pagar() { estado.pagar(this); }
    public void preparar() { estado.preparar(this); }
    public void enviar() { estado.enviar(this); }
    public void entregar() { estado.entregar(this); }
    public void cancelar() { estado.cancelar(this); }

    void exigirValidacion() {
        if (!validado) {
            throw new ErrorPedido("Valide el pedido antes de pagar");
        }
    }

    void transicionar(EstadoPedido nuevo) {
        String anterior = estado.nombre();
        estado = nuevo;
        var evento = new EventoPedido(id, cliente, anterior, nuevo.nombre(), java.time.Instant.now());
        for (ObservadorPedido observador : List.copyOf(observadores)) {
            observador.actualizar(evento);
        }
    }

    void exigirEnvio() {
        if (estrategia == null) {
            throw new ErrorPedido("Seleccione una modalidad de envío");
        }
    }

    public void cambiarEnvio(EstrategiaEnvio nueva) {
        estado.permitirCambioEnvio();
        estrategia = Objects.requireNonNull(nueva);
    }

    public long costoEnvio() {
        exigirEnvio();
        return estrategia.calcular(this);
    }

    public long total() {
        return subtotal() - descuento + costoEnvio();
    }

    public void suscribir(ObservadorPedido observador) {
        observadores.add(Objects.requireNonNull(observador));
    }

    public long descuento() { return descuento; }

    void aplicarDescuento(long nuevo) {
        estado.permitirAdministracion();
        if (nuevo < 0 || nuevo > subtotal()) {
            throw new ErrorPedido("Descuento fuera del rango permitido");
        }
        descuento = nuevo;
    }

    void cambiarDireccion(Direccion nueva, ValidadorCobertura cobertura) {
        estado.permitirAdministracion();
        cobertura.verificarDireccion(nueva);
        direccion = nueva;
    }
}
