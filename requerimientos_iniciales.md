# Contexto del Proyecto

Tu tarea es construir un sistema de Punto de Venta (POS) y Pantalla de Cocina (KDS) en tiempo real para un negocio de hamburguesas. El sistema resolverá el extravío de comandas en papel y los errores de comunicación entre caja y cocina (como instrucciones específicas de preparación: sin cebolla, etc.).

El stack tecnológico que puedes elegir será:
a) Kotlin + Jetpack Compose (Android Studio) con Firebase (Auth y Cloud Firestore), mismo proyecto que ya está creado en android studio.

A continuación, los requerimientos estrictos que debes programar. No agregues funcionalidades fuera de esta lista. Si se necesita un requerimiento que dependa de algo que no está explícitamente aquí, agrégalo al final de este documento.

## 1. Usuarios, Roles y Escalabilidad (Multi-Negocio)

- [ ] Implementar una arquitectura escalable (multi-tenant) para que múltiples negocios con la misma dinámica operativa puedan utilizar la aplicación de forma aislada.
- [ ] Implementar exactamente dos roles por negocio: **Administrador** y **Cocinero**.
- [ ] El sistema **no** debe incluir registro ni gestión de clientes finales.
- [ ] El Administrador debe contar con un módulo de gestión (CRUD completo) para administrar su catálogo/menú de productos y sus opciones de personalización/modificadores.

## 2. Toma de Órdenes y Sincronización con Cocina

- [ ] El Administrador es el único encargado de capturar, cobrar y dar salida a las órdenes.
- [ ] Al tomar una orden, se debe poder especificar el tipo de consumo: **Para comer aquí** o **Para llevar**, visible tanto para el Administrador como para el Cocinero.
- [ ] Permitir agregar especificaciones de preparación por producto (ej. "sin cebolla", notas especiales) para evitar errores en cocina.
- [ ] Sincronización en tiempo real: en cuanto el Administrador registra/cobra una orden, esta debe aparecer instantáneamente en la pantalla/tablet del Cocinero.
- [ ] La vista del Cocinero debe ser de **solo lectura** (sin interacción táctil por cuestiones de salubridad), mostrando únicamente las órdenes activas por preparar con su ID, detalles, modificadores, tipo de consumo y el tiempo transcurrido desde su cobro.
- [ ] Flujo de estados simplificado: no utilizar estados intermedios (en preparación, listo, etc.). Cada pedido cuenta con un ID y un temporizador/contador del tiempo transcurrido desde que fue cobrado.
- [ ] Cuando el Administrador marca una orden como entregada, esta debe desaparecer simultáneamente tanto de su pantalla como de la pantalla del Cocinero (manteniendo el registro internamente para reportes).

## 3. Cobro, Tickets y Cancelaciones

- [ ] Soportar tres métodos de pago: **Efectivo**, **Transferencia** y **Pago con tarjeta**. (El sistema no integrará pasarelas ni validará automáticamente transferencias o pagos con tarjeta; la verificación se hace manualmente por fuera, pero el sistema sí contabilizará el monto bajo el método seleccionado).
- [ ] Al finalizar el cobro, si el cliente lo solicita, permitir enviar el ticket digitalmente por **WhatsApp** o **Correo electrónico**.
- [ ] Implementar la regla de negocio para **Cancelaciones**: una orden solo podrá cancelarse si el cocinero aún no ha comenzado a prepararla (requiere definir/implementar un mecanismo de validación o ventana de tolerancia operativa dado que el cocinero no toca la pantalla).

## 4. Reportes y Planeación de Insumos

- [ ] El Administrador debe tener acceso a una sección de reportes filtrable por **día específico** o por **intervalo de fechas**.
- [ ] El reporte debe mostrar el **total de ventas general** y el **desglose de ventas por cada método de pago** (Efectivo, Transferencia, Tarjeta).
- [ ] El reporte debe identificar el **producto más vendido** y el **producto menos vendido** en el periodo seleccionado para apoyar en la planeación y compra de insumos.

---

### Requerimientos Implícitos 

1. **Autenticación y Vinculación de Dispositivos:** Aunque no hay registro de clientes, se requiere un inicio de sesión (correo/contraseña o PIN de acceso) para identificar a qué negocio pertenece cada dispositivo y asignar automáticamente la interfaz correspondiente al rol (`Admin` o `Cocinero`).
2. **Borrado Lógico (*Soft Delete*):** Para cumplir con que la orden "desaparezca" de ambas pantallas al entregarse o cancelarse sin perder la información financiera y estadística, la base de datos debe manejar un estado interno (`activa`, `entregada`, `cancelada`) en lugar de eliminar físicamente el registro.
3. **Control de Suspensión de Pantalla (Modo Kiosco / *Keep Screen On*):** Dado que el Cocinero no puede tocar la tablet por higiene, la aplicación en modo Cocinero debe impedir que la pantalla se bloquee o apague automáticamente mientras esté en uso.
4. **Mecanismo de Validación de Cancelación sin Contacto:** Como el Cocinero no interactúa con el sistema para marcar "iniciado", se debe incorporar una regla operativa en la app del Administrador (por ejemplo, permitir cancelación directa solo dentro de los primeros *X* minutos del temporizador y exigir confirmación manual tras confirmar verbalmente con cocina pasado ese tiempo).
5. **Alta de Negocio y Aislamiento Inicial:** Pantalla/flujo de "Registrar negocio" que crea el `negocioId`, la cuenta de Administrador y genera las credenciales/PIN para la vista de Cocinero.
6. **Folio Legible Consecutivo Diario:** Manejo de un folio o número consecutivo (ej. `#001`, `#002`) por negocio y día en la orden para garantizar lectura clara a 1.5 metros en la comanda de cocina.
7. **Snapshot Inmutable y Exclusión de Canceladas en Reportes:** Productos desactivados lógicamente (`activo = false`); órdenes históricas guardan snapshot de nombre/precio. Las órdenes `cancelada` se excluyen de todas las métricas de ventas.
8. **Umbral de Latencia (< 2s) e Indicador Visual Offline:** Latencia menor a 2 segundos en condiciones normales y banner visual que alerte al Administrador/Cocinero cuando no haya conexión a Internet para evitar desfases operativos.


### Consideraciones
- Adicionalmente crea un documento llamado requerimientos_del_sistema.md donde redactarás todos los requerimientos mencionados aquí y todos aquellos nuevos que inevitablemente podrían existir para que algún requerimiento listado aquí funcione, o si en el futuro te pido modificar algo, asegúrate de editar/eliminar/crear es requerimieto. Usa este formato, adaptado a este proyecto:
# Especificación Formal de Requerimientos del Sistema (SRS) - E-Commerce TechStore

Este documento consolida y desglosa de manera exhaustiva todos los requerimientos funcionales y no funcionales que componen la plataforma de comercio electrónico **TechStore México**. Incluye tanto los requisitos base derivados de [`requermientos_iniciales.md`](file:///c:/Users/Brayan/Documents/upiicsa/Modelos%20de%20prueba/ecommerce/requermientos_iniciales.md) como los requisitos derivados e implementados para dar soporte integral a la arquitectura cliente-servidor con React, Firebase Auth, Cloud Firestore y Firebase Hosting.

---

## 1. Requerimientos Funcionales (RF)

| ID | Nombre | Descripción Detallada | Prioridad |
| :--- | :--- | :--- | :--- |
| **RF01** | Control de Acceso Basado en Roles (RBAC) | El sistema debe diferenciar explícitamente entre dos tipos de roles de usuario: `Administrador` y `Cliente`, otorgando permisos de interfaz y acciones según el rol asignado. | **Alta** |
| **RF02** | Registro de Clientes | Permitir a los nuevos clientes registrarse con nombre completo, correo electrónico y contraseña, persistiendo su perfil en la base de datos para habilitar compras. | **Alta** |

## 2. Requerimientos No Funcionales (RFN)

| ID | Nombre | Descripción Detallada | Prioridad |
| :--- | :--- | :--- | :--- |
| **RFN01** | Reactividad y Tiempo Real | El sistema debe actualizar el estado del carrito, alertas de inventario y cambios de catálogo en tiempo real utilizando la arquitectura reactiva de React y listeners de Firestore (`onSnapshot`). | **Alta** |
| **RFN02** | Resiliencia de Datos (Offline Fallback) | En ausencia de conexión activa a Firebase o mientras se configuran las credenciales, el sistema debe operar de forma transparente mediante almacenamiento local persistente (`localStorage`). | **Alta** |