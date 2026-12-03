# UNIAJC Logistics Core

Prototipo Java del motor de pedidos para Ingeniería de Software II. Un solo pedido pasa por una cadena de validación, cotiza envíos, admite operaciones administrativas reversibles y publica eventos al avanzar hasta Entregado.

## Ejecutar con JDK 17 o superior

Desde la raíz del repositorio, con `java`, `javac` y `jar` en PATH:

```powershell
./verificar.ps1
java -cp build/app logistics.Main
```

El script PowerShell funciona con PowerShell 7 y Windows PowerShell. La suite no requiere dependencias externas. Cada fallo produce un código de salida distinto de cero. Para la demostración, elija `1`, `2`, `3` y `0` en líneas separadas. El pedido muestra los totales y continúa con descuento, cambio de dirección, deshacer, pago, preparación, despacho y entrega.

En PowerShell, este comando añade el proveedor externo generado por la prueba:

```powershell
$cp = 'build/app' + [IO.Path]::PathSeparator + 'build/retiro-en-punto.jar'
java -cp $cp logistics.Main
```

Aparece Retiro en punto. Para añadir otra opción cree una clase pública con constructor público sin argumentos que implemente `EstrategiaEnvio`, y registre el nombre calificado en `META-INF/services/logistics.strategy.EstrategiaEnvio` dentro del JAR del proveedor. Incluya el JAR en el classpath al arrancar. Main, CatalogoEnvios y Pedido se conservan sin cambios.

## Diseño y evidencia

- `Pedido.validarPedido()` invoca la cadena inyectada. Cada fallo lleva el motivo de dominio y corta el recorrido. Se valida nuevamente antes del pago.
- `EstadoPedido` ofrece comportamientos por defecto que rechazan transiciones. Los estados concretos sobrescriben las operaciones permitidas.
- `CatalogoEnvios` descubre estrategias con `ServiceLoader`. Main genera el menú a partir del catálogo y entrega el número de opción al catálogo.
- `Pedido` emite un `EventoPedido` al confirmar cada transición. `ClienteNotificador`, `BodegaListener` y `AuditoriaLogger` consumen el evento.
- `HistorialComandos` revierte operaciones en orden LIFO. El pedido decide cuándo puede editarse y valida una dirección propuesta antes de mantenerla.
- [Diagramas UML de clases y secuencia](docs/Diagramas-UML.pdf).
- `src/test/java/logistics/PruebasPedidos.java` contiene 15 casos. La prueba del JAR externo recorre el menú y completa la entrega.
- `.github/workflows/verificar.yml` ejecuta la compilación y las pruebas con Java 17 en los eventos push y pull_request.

## Reglas de la demostración

Stock, cobertura e historial son datos en memoria del prototipo. Monto sospechoso por encima de 500.000 COP si el cliente carece de historial válido. Mínimo de 10.000 COP. Las tarifas se expresan en COP. Estándar cobra 10.000 + 2.000 por kg, Express cobra 10.000 × 1,8 + 5.000, e Internacional suma 12.000 a la tarifa de zona (30.000 nacional, 60.000 América, 100.000 resto del mundo). El descuento es un importe fijo limitado al subtotal. Los observadores de cliente y bodega simulan la salida y la auditoría se conserva en memoria.

## Historial y entrega

```sh
git log --oneline --reverse
git remote -v
```

Para comprobar la entrega en GitHub, abra el historial de commits y la pestaña Actions. Compare el commit de la ejecución con el último commit entregado. El archivo bundle de la distribución permite recuperar todos los commits con `git clone Proyecto-UNIAJC.bundle uniajc-logistics`.
