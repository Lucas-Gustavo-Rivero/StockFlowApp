# StockFlow · Control de inventario para Android

App Android para que un comerciante gestione el stock de su negocio desde el celular: administra productos y categorías, identifica artículos escaneando su código de barras y registra cada entrada, salida o ajuste con su historial.

Está desarrollada en **Kotlin y Jetpack Compose**, organizada con **Clean Architecture + MVVM** y conectada a una **API REST propia en ASP.NET Core** (se ejecuta por separado).

## Capturas

<p align="center">
  <img src="docs/productos.jpg" alt="Listado de productos" width="23%">
  <img src="docs/detalle-producto.jpg" alt="Detalle de producto" width="23%">
  <img src="docs/nuevo-producto.jpg" alt="Alta de producto" width="23%">
  <img src="docs/categorias.jpg" alt="Categorías" width="23%">
</p>

<p align="center">
  <img src="docs/historial.jpg" alt="Historial de movimientos" width="23%">
  <img src="docs/registrar-entrada.jpg" alt="Registro de una entrada" width="23%">
  <img src="docs/stock-insuficiente.jpg" alt="Bloqueo por stock insuficiente" width="23%">
  <img src="docs/ajuste.jpg" alt="Ajuste de stock" width="23%">
</p>

## Funcionalidades

**Productos**
- Alta, edición, detalle y activación o desactivación.
- Listado con paginación por scroll, búsqueda y filtros por categoría, estado y stock bajo.
- Vistas dedicadas para productos con stock bajo y agotados.
- Indicador visual de estado: en stock, stock bajo o sin stock.
- Carga del código de barras con la cámara o a mano.

**Categorías**
- Alta, edición, detalle y activación o desactivación.
- Filtro por activas, inactivas o todas.
- Caché local con Room y actualización reactiva de la pantalla.

**Movimientos de stock**
- Entradas, salidas y ajustes positivos o negativos.
- Identificación del producto por código de barras.
- Motivos según el tipo de operación (venta, reposición, devolución, vencimiento, entre otros).
- Vista previa del stock resultante, con bloqueo si quedaría negativo.
- Historial paginado con filtros por tipo, producto (escaneándolo) y rango de fechas.

## Stack

| Área | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Arquitectura | Clean Architecture, MVVM, flujo de datos unidireccional |
| Asincronía | Coroutines, Flow, StateFlow, Channel |
| Navegación | Navigation 3 |
| Inyección de dependencias | Koin |
| Red | Retrofit, Gson |
| Persistencia | Room (KSP) |
| Cámara y escaneo | CameraX, ML Kit Barcode Scanning |

## Arquitectura

```
com.example.stockflow
├── presentacion/   Pantallas Compose, ViewModels, estados, eventos y navegación
├── domain/         Modelos, casos de uso e interfaces de repositorio
├── data/           Retrofit, DTOs, Room, mappers y repositorios
└── di/             Módulos de Koin
```

```
Compose ──evento──▶ ViewModel ──▶ UseCase ──▶ Repository ──▶ API REST
   ▲                    │                          │
   └──────estado────────┘                          └──▶ Room (categorías)
```

## Decisiones de diseño

- **La API es la fuente de verdad.** La app muestra una estimación del stock, pero no lo modifica por su cuenta: cada cambio se envía al servidor.
- **El stock no se edita desde el producto.** Solo cambia mediante movimientos, así queda registro de cada operación.
- **Estado de UI explícito.** Las pantallas observan un `StateFlow` y envían eventos al ViewModel. Las acciones de una sola vez, como volver atrás al guardar, viajan por un `Channel`.
- **Validaciones en el dominio.** Los casos de uso controlan los datos antes de llamar a la red.
- **Alcance acotado.** Es una herramienta interna de inventario, no un punto de venta: no incluye login, carrito, pagos ni facturación.

## Cómo ejecutarlo

**Requisitos**
- Android Studio compatible con Android Gradle Plugin 9.4.
- Dispositivo o emulador con Android 8.0 (API 26) o superior. Para escanear se recomienda un dispositivo físico.
- La API de StockFlow en ejecución.

**Pasos**

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/Lucas-Gustavo-Rivero/StockFlowApp.git
   ```
2. Abrir el proyecto en Android Studio y sincronizar Gradle.
3. Configurar la dirección de la API en `app/src/main/java/com/example/stockflow/di/NetworkModule.kt`:
   ```kotlin
   private const val BASE_URL = "http://TU_IP:5211/api/"
   ```
   Desde el emulador, `10.0.2.2` apunta a la computadora anfitriona. En un dispositivo físico, usar la IP local de la computadora, con ambos en la misma red.
4. Ejecutar la configuración `app`.

## Próximos pasos

- Extender la caché de Room a productos y movimientos.
- Dashboard con el resumen del inventario.
- Notificaciones locales de stock bajo.
- Preferencias con DataStore.
- Pruebas unitarias de casos de uso y ViewModels.

## Autor

**Lucas Gustavo Rivero** · [GitHub](https://github.com/Lucas-Gustavo-Rivero)
