# Especificación Formal de Requerimientos del Sistema (SRS) - bitePOS

Este documento consolida y desglosa de manera exhaustiva todos los requerimientos funcionales y no funcionales que componen la plataforma de Punto de Venta (POS) y Pantalla de Cocina (KDS) en tiempo real **bitePOS**. Incluye los requisitos base derivados de [`requerimientos_iniciales.md`](file:///c:/Users/Brayan/Documents/upiicsa/Modelosdeprueba/bitePOS/requerimientos_iniciales.md) y las especificaciones detalladas para la gestión del catálogo, operación en cocina, reportería financiera y arquitectura cliente-servidor con Android Jetpack Compose, Firebase Authentication y Cloud Firestore.

---

## 1. Requerimientos Funcionales (RF)

### A. Multi-tenant, Usuarios y Autenticación

| ID | Nombre | Descripción Detallada | Prioridad |
| :--- | :--- | :--- | :--- |
| **RF01** | Arquitectura Multi-tenant (Aislamiento por Negocio) | El sistema debe aislar por completo los datos de cada establecimiento (catálogos, productos, órdenes, reportes y usuarios) mediante particionamiento (`negocioId`), garantizando que múltiples negocios operen de forma independiente y segura. | **Alta** |
| **RF02** | Control de Acceso Basado en Roles (RBAC) | El sistema implementará exactamente dos roles operativos: `Administrador` (Caja/Gestión) y `Cocinero` (KDS). El sistema no contempla registro ni gestión de clientes finales. | **Alta** |
| **RF03** | Alta de Negocio y Autenticación con Credenciales/PIN | Flujo de registro de nuevo establecimiento ("Registrar negocio") que genera el identificador único (`negocioId`), la cuenta maestra de `Administrador` (correo y contraseña) y las credenciales o PIN de acceso de 4 dígitos para `Cocinero`. La pantalla de login valida el rol y redirige automáticamente a la interfaz correspondiente. | **Alta** |

### B. Gestión Integral del Catálogo y Menú (Productos y Modificadores)

| ID | Nombre | Descripción Detallada | Prioridad |
| :--- | :--- | :--- | :--- |
| **RF04** | Estructura del Catálogo y Atributos de Producto | Cada producto del catálogo debe contener obligatoriamente: identificador único, nombre comercial, descripción detallada (ingredientes y características), precio unitario base ($), categoría de menú asignada y la lista de modificadores aplicables permitidos para personalización. | **Alta** |
| **RF05** | Categorización Estructurada del Menú | El catálogo debe organizar los productos en categorías predefinidas o personalizadas (ej. *Hamburguesas*, *Complementos*, *Bebidas*, *Postres*), las cuales se reflejan en la interfaz de caja en forma de pestañas o filtros rápidos para agilizar la navegación durante la venta. | **Alta** |
| **RF06** | Ciclo de Vida del Catálogo y Desactivación Lógica | El Administrador cuenta con un módulo CRUD completo para crear, consultar y editar productos. Los productos que dejen de venderse o se descontinúen no se eliminarán físicamente de la base de datos; se marcarán como inactivos (`activo = false`). La interfaz de caja filtrará y mostrará únicamente productos activos (`activo = true`). | **Alta** |
| **RF07** | Gestión de Opciones y Modificadores de Personalización | El Administrador debe poder configurar modificadores independientes que pueden vincularse a uno o varios productos. Los modificadores soportan dos naturalezas de cobro: <br>1. **Con costo extra:** Incrementan el subtotal del ítem (ej. *"Extra tocino" (+$25)*, *"Extra queso cheddar" (+$18)*, *"Papas grandes" (+$20)*). <br>2. **Sin costo extra / Exclusiones:** Instrucciones de preferencia sin impacto en precio (ej. *"Sin cebolla" ($0)*, *"Sin pepinillos" ($0)*, *"Término bien cocido" ($0)*). | **Alta** |
| **RF08** | Aprovisionamiento Automático del Menú Semilla (Seed Onboarding) | Al momento de registrar exitosamente un nuevo negocio en la plataforma, el sistema debe poblar automáticamente un menú inicial de hamburguesería estándar (productos clave, categorías y modificadores frecuentes) para que el negocio pueda cobrar y operar de inmediato sin partir de un catálogo vacío. | **Media** |

### C. Toma de Comandas, Caja (POS) y Sincronización en Tiempo Real

| ID | Nombre | Descripción Detallada | Prioridad |
| :--- | :--- | :--- | :--- |
| **RF09** | Captura y Creación de Órdenes (POS) | Módulo exclusivo de Administrador para agregar productos del menú al carrito, seleccionar cantidades, elegir modificadores aplicables, ingresar notas de cocina y calcular automáticamente el subtotal y total de la comanda. | **Alta** |
| **RF10** | Especificación de Modalidad de Consumo | Toda orden debe especificar obligatoriamente si el consumo es **Para comer aquí** o **Para llevar**, haciéndose visible de forma destacada tanto en la caja como en la pantalla de cocina. | **Alta** |
| **RF11** | Notas e Instrucciones Específicas de Preparación | Permitir añadir instrucciones de preparación personalizadas por ítem (ej. *"sin aderezo"*, *"carne bien dorada"*) para evitar errores entre caja y cocina. | **Alta** |
| **RF12** | Snapshot Inmutable de Ítems en la Orden | Al cobrar y generar la orden, el sistema debe guardar una copia instantánea e inmutable del nombre del producto, el precio unitario y los modificadores seleccionados al momento de la venta. Si el producto se edita, cambia de precio o se desactiva en el catálogo posteriormente, las órdenes históricas y reportes pasados no sufrirán alteración alguna. | **Alta** |
| **RF13** | Sincronización en Tiempo Real POS-KDS | Al momento en que el Administrador cobra una orden, esta debe publicarse y aparecer instantáneamente en la pantalla/tablet del Cocinero vía listeners en tiempo real de Firestore, sin necesidad de recargas manuales. | **Alta** |

### D. Pantalla de Cocina (KDS) y Flujo de Salida

| ID | Nombre | Descripción Detallada | Prioridad |
| :--- | :--- | :--- | :--- |
| **RF14** | Pantalla de Cocina (KDS) de Solo Lectura | La vista del Cocinero debe ser estrictamente de visualización y no requerir ninguna interacción táctil por motivos de higiene alimentaria, mostrando las órdenes activas ordenadas cronológicamente con diseño de alto contraste legible a más de 1.5 metros. | **Alta** |
| **RF15** | Folio Legible Diario Consecutivo | Cada orden activa en cocina y ticket debe exhibir de forma prominente un folio consecutivo diario fácil de leer (ej. `#001`, `#002`), en sustitución del ID alfanumérico largo generado internamente por la base de datos. | **Alta** |
| **RF16** | Flujo de Estados Simplificado y Temporizador Dinámico | El KDS no manejará estados intermedios manuales (*en preparación*, *listo*). Cada tarjeta de comanda contará con un cronómetro dinámico en tiempo real que mide minutos y segundos transcurridos desde el cobro, con código de colores por antigüedad (Verde < 8m, Amarillo 8-14m, Rojo ≥ 15m). | **Alta** |
| **RF17** | Entrega y Cierre de Órdenes | El Administrador es el único facultado para marcar una comanda como entregada. Al marcarla, la orden se retira simultáneamente de su pantalla y del KDS de cocina, cambiando su estado interno a `entregada`. | **Alta** |

### E. Cobro, Tickets y Cancelaciones

| ID | Nombre | Descripción Detallada | Prioridad |
| :--- | :--- | :--- | :--- |
| **RF18** | Registro y Desglose de Métodos de Pago | Soportar tres opciones de cobro manual: **Efectivo**, **Transferencia** y **Tarjeta**. El sistema no procesa pasarelas bancarias; el cobro se confirma en caja y el monto se clasifica contablemente bajo el método elegido. | **Alta** |
| **RF19** | Emisión de Ticket Digital (WhatsApp / Email) | Al finalizar el cobro, el Administrador puede enviar el comprobante digital al cliente mediante WhatsApp (enlace/intent directo) o correo electrónico si el cliente lo solicita. | **Media** |
| **RF20** | Cancelación de Órdenes y Validación Operativa | Las órdenes solo pueden cancelarse si la cocina no ha comenzado la preparación. Si han transcurrido más de 3 minutos desde el cobro, el sistema exige confirmación operativa tras verificar verbalmente con cocina. Al cancelarse, la orden pasa a estado `cancelada` (soft delete) y desaparece de las pantallas activas. | **Media** |

### F. Reportes y Planeación Financiera

| ID | Nombre | Descripción Detallada | Prioridad |
| :--- | :--- | :--- | :--- |
| **RF21** | Reportes de Ventas Filtrables por Fecha, Hora y Búsqueda de Órdenes | El Administrador puede consultar métricas de ventas filtrando por periodos predefinidos (**Hoy**, **Ayer**, **Últimos 7 días**, **Este mes**) o mediante un **rango de fechas personalizado** con selector de calendario, así como filtrar por **rango de horas** (*Todo el día*, *Mañana*, *Tarde*, *Noche* o *Por hora* personalizado) en todos los reportes. Además, puede buscar y filtrar el detalle de órdenes válidas por folio, producto, método de pago o modalidad de consumo. | **Alta** |
| **RF22** | Balance Financiero Excluyendo Canceladas | El reporte calcula el total de ingresos brutos, el **ticket promedio**, el desglose por modalidad de consumo (**Para comer aquí** / **Para llevar**) y el desglose recaudado por Efectivo, Transferencia y Tarjeta. Las órdenes con estado `cancelada` se excluyen estrictamente de todas las sumatorias financieras. | **Alta** |
| **RF23** | Rotación de Insumos (Producto Más y Menos Vendido) | El reporte calcula el producto con mayor volumen y el de menor volumen de unidades vendidas en el periodo seleccionado (usando los snapshots históricos y excluyendo canceladas) para asistir en la planeación y compra de insumos. | **Media** |
| **RF24** | Métrica en Tiempo Real de Tiempo Promedio vs Meta (5 min) | Tanto la pantalla de Cocina (KDS) como la pestaña de **Órdenes** del Administrador muestran un recuadro responsivo (adaptado a teléfonos y tablets sin saturar el espacio) con el tiempo promedio actual de las órdenes del día frente a la meta operativa de 5 minutos (`05:00`) y su indicador visual de cumplimiento. | **Alta** |
| **RF25** | Registro y Consulta Histórica de Tiempos Promedio en Reportes | Al marcar una orden como entregada se registra su marca de tiempo (`timestampEntrega`). La pantalla de Reportes calcula y muestra el tiempo promedio de preparación frente a la meta de 5 minutos, el porcentaje de órdenes dentro de meta y el tiempo individual de cada orden entregada según el filtro de fecha y hora activo. | **Alta** |

---

## 2. Requerimientos No Funcionales (RFN)

| ID | Nombre | Descripción Detallada | Prioridad |
| :--- | :--- | :--- | :--- |
| **RFN01** | Reactividad y Latencia en Tiempo Real | La sincronización de pedidos entre POS y KDS se efectúa mediante listeners de Cloud Firestore (`snapshots`), reflejando actualizaciones con una latencia menor a 2 segundos en condiciones normales de red. | **Alta** |
| **RFN02** | Pantalla Siempre Activa en KDS (Keep Screen On) | La interfaz de cocina impide que la pantalla del dispositivo se suspenda, atenúe o apague (`keepScreenOn = true`), garantizando visibilidad ininterrumpida sin manipulación física. | **Alta** |
| **RFN03** | Ergonomía Visual y Salubridad (No Touch KDS) | La pantalla de Cocina está diseñada bajo estándares de alto contraste sobre fondo oscuro, tarjetas amplias y tipografía de gran escala legible a más de 1.5 metros de distancia sin requerir interacción táctil. | **Alta** |
| **RFN04** | Persistencia y Borrado Lógico (Soft Delete) | Las órdenes entregadas o canceladas nunca se eliminan físicamente; se actualiza su campo de estado (`activa`, `entregada`, `cancelada`) garantizando trazabilidad y auditoría. | **Alta** |
| **RFN05** | Seguridad y Aislamiento de Datos Multi-Negocio | Las reglas de seguridad de Cloud Firestore validan que cada operación pertenezca estrictamente al `negocioId` del usuario autenticado, impidiendo accesos cruzados entre restaurantes. | **Alta** |
| **RFN06** | Rendimiento y Eficiencia Nativa en Android | Aplicación desarrollada en Kotlin y Jetpack Compose, garantizando un rendimiento fluido (60 FPS estables) y compatibilidad para tablets y smartphones Android (mínimo Android 8.0 Oreo, API 26+). | **Alta** |
| **RFN07** | Resiliencia Offline y Aviso Visual de Desconexión | La aplicación cuenta con persistencia local de Firestore (`PersistentCacheSettings`). Ante pérdidas de conectividad a Internet, la interfaz muestra un banner discreto (*"Sin conexión — sincronización pausada"*) para prevenir desfases operativos en caja. | **Alta** |
| **RFN08** | Diseño Responsivo y Adaptabilidad Multi-Pantalla | La interfaz se adapta dinámicamente al tamaño y orientación del dispositivo mediante layouts responsivos (`BoxWithConstraints`): vista de dos columnas y barra inferior en **tablets**; barra inferior de comanda con `ModalBottomSheet` y encabezados/tarjetas apilables en **teléfonos en modo vertical**; y navegación lateral compacta (`NavigationRail`), cuadrícula densa y paneles reducidos en **teléfonos en modo horizontal**, garantizando legibilidad tanto en tema claro como en modo oscuro. | **Alta** |
