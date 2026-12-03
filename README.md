# UNIAJC Logistics Core

Prototipo de consola para Ingeniería de Software II. Valida pedidos, calcula el envío, controla las transiciones y comunica sus cambios dentro de un mismo flujo.

## Ejecutar

Requisitos de compilación: JDK 17 o posterior y Maven 3.9. Las pruebas se ejecutan con JUnit 5.

```sh
mvn clean verify
java -cp target/logistics-1.0.0.jar co.uniajc.logistics.Main
```

Escribe `estandar` y luego `express` cuando aparezca el catálogo. El pedido de ejemplo tiene un subtotal de 50 000 COP y pesa 1 kg. El total esperado cambia de **60 000 COP** a **70 400 COP**. La consola demuestra el descuento y su reversión, hace un cambio de dirección reversible, paga, prepara y envía el pedido, muestra el rechazo de la cancelación y termina con la entrega y la auditoría.

Las tarifas y el umbral de fraude son datos del prototipo. Estándar usa 8 000 COP más 2 000 por kg. Express aplica el multiplicador 1,8 a la base y suma 6 000 por prioridad. Internacional usa 30 000 para la zona nacional, 45 000 para la andina o 75 000 para las demás y suma 12 000 de recargo. La cobertura de la demostración admite Cali y Quito. El inventario y las notificaciones se simulan en memoria.

## Diagramas

- [Diagrama de clases UML](docs/clases.md)
- [Diagrama de secuencia UML](docs/secuencia.md)

## Sustentación

| Patrón | Problema y solución en el código | Cómo demostrarlo |
| --- | --- | --- |
| Chain of Responsibility | Las reglas de aceptación cambian por separado. `Pedido.validarPedido()` inicia la cadena inyectada y guarda el motivo de cualquier rechazo. | Cambiar el stock a un valor insuficiente o ejecutar la prueba que verifica que el siguiente validador queda sin ejecutar. |
| State | Las operaciones permitidas dependen del estado del pedido. Cada estado define las que admite y el destino de sus transiciones. | Enviar y luego intentar cancelar. `Enviado` hereda el rechazo de `EstadoPedido`. |
| Strategy | El cliente debe poder cambiar cómo se calcula el envío. `Main.elegirEnvio()` muestra las opciones de `CatalogoEstrategiasEnvio`, que asigna al pedido la implementación elegida. `Pedido.costoEnvio()` delega en ella. | Elegir Estándar y luego Express. La prueba de extensión añade Retiro en punto como proveedor de prueba. |
| Observer | Cliente, bodega y auditoría deben reaccionar de manera independiente. `Pedido.transicionar()` les envía el mismo evento. | Pagar genera el alistamiento. Preparar, enviar y entregar generan eventos sin repetir el alistamiento. |
| Command | Las acciones administrativas deben admitir reversión antes del despacho. Cada comando devuelve su operación inversa con el valor anterior capturado. `HistorialComandos.undo()` ejecuta la inversa más reciente y registra el resultado. | Aplicar un descuento, cambiar la dirección y deshacer ambos en orden inverso. La suite verifica el bloqueo después del despacho. |

## Añadir una estrategia

Implementa la interfaz pública `EstrategiaEnvio` en una clase con constructor público sin argumentos y una clave única. Distribuye la clase y un archivo `META-INF/services/co.uniajc.logistics.EstrategiaEnvio` que contenga su nombre calificado. Puede viajar en un JAR independiente dentro del classpath. Al iniciar, `ServiceLoader` descubre el proveedor y la misma opción aparece en el menú. La prueba `cargaYSeleccionaNuevaEstrategiaSinModificarClasesExistentes` recorre la carga y la selección con un proveedor separado en `src/test`.

El flujo de estados es Pendiente → Pagado → EnPreparacion → Enviado → Entregado. Los primeros tres pueden pasar a Cancelado. Validar habilita el pago y mantiene el estado Pendiente. La cadena usa reglas de stock, fraude y cobertura. La interfaz de envío se cambia únicamente en Pendiente.
