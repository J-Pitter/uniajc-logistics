# Diagrama de clases UML

```mermaid
classDiagram
    direction LR
    class Pedido {
      -ValidadorPedido validadorPedido
      -EstadoPedido estado
      -EstrategiaEnvio estrategia
      -List~ObservadorPedido~ observadores
      +validarPedido()
      +cambiarEnvio(nueva)
      +costoEnvio() long
      +total() long
      +pagar()
      +preparar()
      +enviar()
      +entregar()
      +cancelar()
      +suscribir(observador)
      ~transicionar(nuevo)
    }
    class ValidadorPedido {
      <<abstract>>
      +validar(pedido)
      #verificar(pedido)
    }
    class EstadoPedido {
      <<interface>>
      +nombre() String
      +pagar(pedido)
      +preparar(pedido)
      +enviar(pedido)
      +entregar(pedido)
      +cancelar(pedido)
      +permitirValidacion()
      +permitirCambioEnvio()
      +permitirAdministracion()
    }
    class EstadoCancelable {
      <<interface>>
      +cancelar(pedido)
      +permitirAdministracion()
    }
    class EstrategiaEnvio {
      <<interface>>
      +clave() String
      +nombre() String
      +calcular(pedido) long
    }
    class CatalogoEstrategiasEnvio {
      +opciones() List
      +seleccionar(pedido, clave)
    }
    class ObservadorPedido {
      <<interface>>
      +actualizar(evento)
    }
    class EventoPedido {
      +pedidoId() String
      +cliente() String
      +anterior() String
      +nuevo() String
      +momento() Instant
    }
    class ComandoPedido {
      <<interface>>
      +ejecutar() Runnable
    }
    class HistorialComandos {
      +ejecutar(comando)
      +undo()
      +registros() List
    }
    Pedido --> "1" ValidadorPedido : inicia
    Pedido --> "1" EstadoPedido : estado actual
    Pedido --> "0..1" EstrategiaEnvio : usa
    Pedido --> "0..*" ObservadorPedido : suscriptores
    Pedido ..> EventoPedido : publica
    Pedido --> "1" Direccion : destino
    Pedido --> "1..*" Linea : líneas del pedido
    ValidadorPedido --> "0..1" ValidadorPedido : siguiente
    ValidadorStock --|> ValidadorPedido
    ValidadorFraude --|> ValidadorPedido
    ValidadorCobertura --|> ValidadorPedido
    EstadoCancelable --|> EstadoPedido
    Pendiente ..|> EstadoCancelable
    Pagado ..|> EstadoCancelable
    EnPreparacion ..|> EstadoCancelable
    Enviado ..|> EstadoPedido
    Entregado ..|> EstadoPedido
    Cancelado ..|> EstadoPedido
    EnvioEstandar ..|> EstrategiaEnvio
    EnvioExpress ..|> EstrategiaEnvio
    EnvioInternacional ..|> EstrategiaEnvio
    CatalogoEstrategiasEnvio --> "0..*" EstrategiaEnvio : descubre
    CatalogoEstrategiasEnvio ..> Pedido : asigna
    ClienteNotificador ..|> ObservadorPedido
    BodegaListener ..|> ObservadorPedido
    AuditoriaLogger ..|> ObservadorPedido
    ObservadorPedido ..> EventoPedido : recibe
    AplicarDescuentoCommand ..|> ComandoPedido
    CambiarDireccionCommand ..|> ComandoPedido
    AplicarDescuentoCommand --> Pedido : modifica
    CambiarDireccionCommand --> Pedido : modifica
    CambiarDireccionCommand --> ValidadorCobertura : verifica
    HistorialComandos ..> ComandoPedido : ejecuta
    Main ..> Pedido : crea y opera
    Main ..> CatalogoEstrategiasEnvio : ofrece opciones
    Main ..> HistorialComandos : demuestra undo
```
