# Diagrama de secuencia UML

Este recorrido muestra el alta, la selección de envío y la transición a Pagado. La rama de rechazo representa la salida anticipada que maneja la consola si falla una regla.

```mermaid
sequenceDiagram
    actor Cliente
    participant Main
    participant Pedido
    participant Stock as ValidadorStock
    participant Fraude as ValidadorFraude
    participant Cobertura as ValidadorCobertura
    participant Catalogo as CatalogoEstrategiasEnvio
    participant Tarifa as EstrategiaEnvio
    participant Comandos as HistorialComandos
    participant Descuento as AplicarDescuentoCommand
    participant Direccion as CambiarDireccionCommand
    participant Pendiente
    participant Notificador as ClienteNotificador
    participant Bodega as BodegaListener
    participant Auditoria as AuditoriaLogger

    Main->>Pedido: new Pedido(..., cadena)
    Main->>Pedido: suscribir(notificador, bodega, auditoría) en tres llamadas
    Main->>Pedido: validarPedido()
    Pedido->>Stock: validar(pedido)
    opt Stock suficiente
        Stock->>Fraude: validar(pedido)
        opt Fraude descartado
            Fraude->>Cobertura: validar(pedido)
        end
    end

    alt Algún eslabón rechaza
        Stock-->>Pedido: ErrorPedido propagado
        Note over Pedido: Guarda el motivo en rechazos
        Pedido-->>Main: ErrorPedido
        Main-->>Cliente: Muestra el motivo y termina
    else Validación exitosa
        Stock-->>Pedido: Validación completada
        Pedido-->>Main: Pedido habilitado para pagar
        loop Dos elecciones antes del pago
            Main->>Catalogo: opciones()
            Catalogo-->>Main: Estrategias descubiertas
            Main-->>Cliente: Mostrar claves
            Cliente->>Main: estandar, luego express
            Main->>Catalogo: seleccionar(pedido, clave)
            Catalogo->>Pedido: cambiarEnvio(estrategia)
            Pedido->>Pendiente: permitirCambioEnvio()
            Main->>Pedido: total()
            Pedido->>Tarifa: calcular(pedido)
            Tarifa-->>Pedido: Costo del envío elegido
            Pedido-->>Main: Total actualizado
            Main-->>Cliente: Mostrar total
        end
        Main->>Comandos: ejecutar(descuento)
        Comandos->>Descuento: ejecutar()
        Descuento->>Pedido: aplicarDescuento(monto)
        Descuento-->>Comandos: Operación inversa
        Main->>Comandos: undo()
        Comandos->>Pedido: aplicarDescuento(valor anterior)
        Main->>Comandos: ejecutar(cambio de dirección)
        Comandos->>Direccion: ejecutar()
        Direccion->>Pedido: cambiarDireccion(nueva, cobertura)
        Pedido->>Cobertura: verificarDireccion(nueva)
        Direccion-->>Comandos: Operación inversa
        Main->>Comandos: undo()
        Comandos->>Pedido: cambiarDireccion(anterior, cobertura)
        Pedido->>Cobertura: verificarDireccion(anterior)
        Main->>Pedido: pagar()
        Pedido->>Pendiente: pagar(pedido)
        Pendiente->>Pedido: exigirValidacion() y exigirEnvio()
        Pendiente->>Pedido: transicionar(new Pagado())
        Pedido->>Notificador: actualizar(evento)
        Pedido->>Bodega: actualizar(evento)
        Note over Bodega: Genera la orden de alistamiento
        Pedido->>Auditoria: actualizar(evento)
        Note over Pedido,Auditoria: El evento contiene Pendiente, Pagado y marca de tiempo
    end
```
