# Especificación Formal de Requerimientos del Sistema (SRS) - bitePOS

Este documento consolida y desglosa de manera exhaustiva todos los requerimientos funcionales y no funcionales que componen la plataforma de Punto de Venta (POS) y Pantalla de Cocina (KDS) en tiempo real **bitePOS**. Incluye los requisitos base derivados de [`requerimientos_iniciales.md`](file:///c:/Users/Brayan/Documents/upiicsa/Modelosdeprueba/bitePOS/requerimientos_iniciales.md) y los refinamientos operacionales para dar soporte a la arquitectura nativa en Android con Kotlin, Jetpack Compose, Firebase Authentication y Cloud Firestore.

---

## 1. Requerimientos Funcionales (RF)

| ID | Nombre | Descripción Detallada | Prioridad |
| :--- | :--- | :--- | :--- |
| **RF01** | Arquitectura Multi-tenant (Aislamiento por Negocio) | El sistema debe aislar por completo los datos de cada negocio (menús, productos, órdenes, reportes y usuarios) mediante particionamiento (`negocioId`), asegurando que múltiples establecimientos operen de forma independiente y segura. | **Alta** |
| **RF02** | Control de Acceso Basado en Roles (RBAC) | El sistema debe implementar exactamente dos roles: `Administrador` y `Cocinero`. El sistema no debe contemplar registro ni gestión de clientes finales. | **Alta** |
| **RF03** | Alta de Negocio y Autenticación de Roles | El sistema debe contar con un flujo de registro de nuevo establecimiento ("Registrar negocio") que cree el identificador único del negocio (`negocioId`), la cuenta maestra del `Administrador` (correo y contraseña) y las credenciales o PIN de acceso para el perfil de `Cocinero`. Asimismo, la pantalla de login permitirá autenticarse y dirigirá automáticamente a la interfaz correspondiente (Admin -> POS/Gestión, Cocinero -> KDS). | **Alta** |
| **RF04** | Gestión de Catálogo y Menú con Desactivación Lógica | El Administrador debe poder dar de alta, consultar y editar productos. Para no alterar el histórico, los productos eliminados o descontinuados solo se marcarán como inactivos (`activo = false`). Adicionalmente, cada orden guardará una copia instantánea (*snapshot*) del nombre y precio del producto al momento de la venta. | **Alta** |
| **RF05** | Gestión de Opciones y Modificadores de Producto | El Administrador debe poder configurar modificadores y opciones de personalización vinculados a los productos (ej. ingredientes adicionales o exclusiones comunes). | **Media** |
| **RF06** | Captura y Creación de Órdenes (POS) | Módulo exclusivo del Administrador para seleccionar ítems del menú, asignar cantidades, seleccionar modificadores y calcular el subtotal y total de la comanda. | **Alta** |
| **RF07** | Especificación de Modalidad de Consumo | Al generar una orden, se debe seleccionar obligatoriamente si es **Para comer aquí** o **Para llevar**, visible de forma destacada en caja y cocina. | **Alta** |
| **RF08** | Especificaciones y Notas de Preparación | Permitir añadir instrucciones de preparación personalizadas por producto (ej. "sin cebolla", "término bien cocido") para evitar errores de cocina. | **Alta** |
| **RF09** | Sincronización en Tiempo Real POS-KDS | Al momento en que el Administrador cobra una comanda, esta debe publicarse y aparecer instantáneamente en la pantalla/tablet del Cocinero sin necesidad de recarga. | **Alta** |
| **RF10** | Pantalla de Cocina (KDS) de Solo Lectura y Folio Legible | La vista del Cocinero debe ser exclusivamente de visualización (sin interacción táctil requerida), mostrando órdenes activas con un **folio diario consecutivo y legible** (ej. `#001`, `#002`), lista de productos con notas/modificadores, tipo de consumo y temporizador transcurrido, legible a más de 1.5 metros. | **Alta** |
| **RF11** | Flujo de Estados Simplificado y Temporizador | El sistema no manejará estados intermedios en cocina. Cada pedido activo contará con un contador dinámico visible en tiempo real que indica los minutos y segundos transcurridos desde su cobro. | **Alta** |
| **RF12** | Entrega y Cierre de Órdenes | El Administrador es el único facultado para marcar una comanda como entregada. Al marcarla, la orden se retira en tiempo real de la vista del Administrador y de la pantalla del Cocinero (marcada internamente como `entregada`). | **Alta** |
| **RF13** | Registro y Desglose de Métodos de Pago | Soportar tres opciones de cobro: **Efectivo**, **Transferencia** y **Tarjeta**. El sistema no procesa pasarelas externas; el cobro se confirma manualmente y el monto se clasifica contablemente bajo el método elegido. | **Alta** |
| **RF14** | Emisión de Ticket Digital (WhatsApp / Email) | Al concluir el cobro, el Administrador puede enviar un ticket o comprobante de compra digital al cliente vía WhatsApp (enlace/intent directo) o correo electrónico si el cliente lo solicita. | **Media** |
| **RF15** | Cancelación de Órdenes y Regla de Validación Operativa | Una orden solo puede cancelarse si aún no se inicia su preparación (ventana de tolerancia y confirmación en caja). Al cancelarse, la orden pasa a estado `cancelada` (soft delete), desaparece de ambas pantallas y queda excluida de las sumatorias de ventas e inventario. | **Media** |
| **RF16** | Reporte de Ventas por Fechas Excluyendo Canceladas | El Administrador puede generar reportes filtrando por día específico o rango de fechas. Las órdenes con estado `cancelada` no sumarán al total general ni a ningún cálculo estadístico. | **Alta** |
| **RF17** | Desglose Financiero por Método de Pago | El reporte debe exhibir el total de ventas válidas y el desglose de ingresos por Efectivo, Transferencia y Tarjeta. Las cancelaciones se excluyen del balance. | **Alta** |
| **RF18** | Rotación de Productos (Más y Menos Vendidos) | El reporte calculará el producto con mayor y menor volumen de unidades vendidas en el periodo seleccionado (excluyendo órdenes canceladas), usando los snapshots históricos para no verse afectado si los productos fueron desactivados o modificados. | **Media** |

---

## 2. Requerimientos No Funcionales (RFN)

| ID | Nombre | Descripción Detallada | Prioridad |
| :--- | :--- | :--- | :--- |
| **RFN01** | Reactividad y Latencia en Tiempo Real | La sincronización de pedidos entre el POS (Administrador) y el KDS (Cocinero) debe efectuarse mediante listeners de Cloud Firestore (`snapshots`), reflejando actualizaciones con una latencia menor a 2 segundos en condiciones normales de red. | **Alta** |
| **RFN02** | Pantalla Siempre Activa en KDS (Keep Screen On) | La interfaz de cocina debe impedir automáticamente que la pantalla del dispositivo se suspenda, atenúe o apague (`FLAG_KEEP_SCREEN_ON`), permitiendo visibilidad ininterrumpida sin manipulación física. | **Alta** |
| **RFN03** | Ergonomía Visual y Salubridad (No Touch KDS) | La pantalla de Cocina debe diseñarse bajo estándares de alto contraste, tipografía de gran tamaño y tarjetas legibles a más de 1.5 metros de distancia sin requerir interacción táctil. | **Alta** |
| **RFN04** | Persistencia y Borrado Lógico (Soft Delete) | Las órdenes entregadas o canceladas nunca se eliminan físicamente; se actualiza su campo de estado (`activa`, `entregada`, `cancelada`) garantizando trazabilidad y auditoría. | **Alta** |
| **RFN05** | Seguridad y Aislamiento de Datos Multi-Negocio | Las reglas de seguridad de Cloud Firestore deben validar que cada operación pertenezca estrictamente al `negocioId` del usuario autenticado, impidiendo accesos cruzados. | **Alta** |
| **RFN06** | Rendimiento y Eficiencia Nativa en Android | La aplicación debe desarrollarse en Kotlin y Jetpack Compose, garantizando un rendimiento fluido (60 FPS estables) y compatibilidad para tablets y smartphones Android (mínimo Android 8.0 Oreo, API 26+). | **Alta** |
| **RFN07** | Resiliencia Offline y Aviso Visual de Desconexión | La aplicación utilizará la persistencia local de Firestore. Para prevenir riesgos operativos (como cobrar una orden creyendo que ya llegó a cocina cuando no hay red), la interfaz de Administrador y Cocina incluirá un indicador visual discreto (ej. banner "Sin conexión — sincronización pausada") mientras no haya conectividad activa. | **Alta** |
