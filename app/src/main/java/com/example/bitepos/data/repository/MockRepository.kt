package com.example.bitepos.data.repository

import com.example.bitepos.data.model.EstadoOrden
import com.example.bitepos.data.model.ItemOrden
import com.example.bitepos.data.model.MetodoPago
import com.example.bitepos.data.model.Modificador
import com.example.bitepos.data.model.ModificadorSnapshot
import com.example.bitepos.data.model.Negocio
import com.example.bitepos.data.model.Orden
import com.example.bitepos.data.model.Producto
import com.example.bitepos.data.model.ReporteVentas
import com.example.bitepos.data.model.Rol
import com.example.bitepos.data.model.TipoConsumo
import com.example.bitepos.data.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class MockRepository : AuthRepository, MenuRepository, OrdenRepository, ReporteRepository {

    private val _currentSession = MutableStateFlow<UserSession?>(null)
    override val currentSession: StateFlow<UserSession?> = _currentSession.asStateFlow()

    private val negocios = mutableListOf<Negocio>()
    private val productosFlow = MutableStateFlow<List<Producto>>(emptyList())
    private val modificadoresFlow = MutableStateFlow<List<Modificador>>(emptyList())
    private val ordenesFlow = MutableStateFlow<List<Orden>>(emptyList())

    private var folioCounter = 1
    private val proximoFolioFlow = MutableStateFlow(1)

    init {
        // Datos de demostración iniciales
        val demoNegocioId = "demo-burger-01"
        val demoNegocio = Negocio(
            id = demoNegocioId,
            nombre = "Bite Burgers & Grill",
            adminEmail = "admin@bitepos.com",
            cocinaPin = "1234"
        )
        negocios.add(demoNegocio)

        val mods = listOf(
            Modificador("m1", demoNegocioId, "Sin cebolla", 0.0),
            Modificador("m2", demoNegocioId, "Sin pepinillos", 0.0),
            Modificador("m3", demoNegocioId, "Extra tocino", 25.0),
            Modificador("m4", demoNegocioId, "Extra queso cheddar", 18.0),
            Modificador("m5", demoNegocioId, "Papas grandes", 20.0),
            Modificador("m6", demoNegocioId, "Término bien cocido", 0.0)
        )
        modificadoresFlow.value = mods

        val prods = listOf(
            Producto(
                id = "p1",
                negocioId = demoNegocioId,
                nombre = "Hamburguesa Clásica",
                descripcion = "150g de carne de res, lechuga, jitomate, cebolla morada y aderezo especial",
                precio = 115.0,
                categoria = "Hamburguesas",
                activo = true,
                modificadoresDisponibles = listOf("Sin cebolla", "Sin pepinillos", "Extra tocino", "Extra queso cheddar", "Término bien cocido")
            ),
            Producto(
                id = "p2",
                negocioId = demoNegocioId,
                nombre = "Doble Tocino & Cheddar",
                descripcion = "Doble carne (300g), doble cheddar fundido y tiras de tocino ahumado crujiente",
                precio = 165.0,
                categoria = "Hamburguesas",
                activo = true,
                modificadoresDisponibles = listOf("Sin cebolla", "Sin pepinillos", "Extra tocino", "Extra queso cheddar")
            ),
            Producto(
                id = "p3",
                negocioId = demoNegocioId,
                nombre = "BBQ Crispy Chicken",
                descripcion = "Pechuga de pollo empanizada crujiente, cebolla caramelizada, salsa BBQ y pepinillos",
                precio = 135.0,
                categoria = "Hamburguesas",
                activo = true,
                modificadoresDisponibles = listOf("Sin pepinillos", "Extra queso cheddar")
            ),
            Producto(
                id = "p4",
                negocioId = demoNegocioId,
                nombre = "Papas a la Francesa Clásicas",
                descripcion = "Papas corte recto doradas y sazonadas con sal de mar",
                precio = 45.0,
                categoria = "Complementos",
                activo = true,
                modificadoresDisponibles = listOf("Papas grandes", "Extra queso cheddar")
            ),
            Producto(
                id = "p5",
                negocioId = demoNegocioId,
                nombre = "Aros de Cebolla Crujientes",
                descripcion = "Aros de cebolla rebozados con aderezo ranch",
                precio = 55.0,
                categoria = "Complementos",
                activo = true,
                modificadoresDisponibles = emptyList()
            ),
            Producto(
                id = "p6",
                negocioId = demoNegocioId,
                nombre = "Refresco 600ml",
                descripcion = "Variedad de sabores bien frío",
                precio = 35.0,
                categoria = "Bebidas",
                activo = true,
                modificadoresDisponibles = emptyList()
            ),
            Producto(
                id = "p7",
                negocioId = demoNegocioId,
                nombre = "Malteada de Vainilla / Chocolate",
                descripcion = "Malteada cremosa artesanal con crema batida",
                precio = 65.0,
                categoria = "Bebidas",
                activo = true,
                modificadoresDisponibles = emptyList()
            )
        )
        productosFlow.value = prods

        // Comanda demo activa para visualizar KDS
        val ordenDemo = Orden(
            id = "demo-ord-001",
            folioDiario = folioCounter++,
            negocioId = demoNegocioId,
            tipoConsumo = TipoConsumo.COMER_AQUI,
            items = listOf(
                ItemOrden(
                    productoId = "p2",
                    nombreProductoSnapshot = "Doble Tocino & Cheddar",
                    precioUnitarioSnapshot = 165.0,
                    cantidad = 1,
                    modificadores = listOf(ModificadorSnapshot("Sin cebolla", 0.0), ModificadorSnapshot("Extra tocino", 25.0)),
                    notasEspecificas = "Carne bien sellada por favor"
                ),
                ItemOrden(
                    productoId = "p4",
                    nombreProductoSnapshot = "Papas a la Francesa Clásicas",
                    precioUnitarioSnapshot = 45.0,
                    cantidad = 1,
                    modificadores = listOf(ModificadorSnapshot("Extra queso cheddar", 18.0)),
                    notasEspecificas = "Papas extra crujientes"
                )
            ),
            total = 253.0,
            metodoPago = MetodoPago.TARJETA,
            estado = EstadoOrden.ACTIVA,
            timestampCobro = System.currentTimeMillis() - (4 * 60 * 1000) // Hace 4 minutos
        )
        ordenesFlow.value = listOf(ordenDemo)
        proximoFolioFlow.value = folioCounter

        // Sesión por defecto iniciada para facilitar pruebas directas
        _currentSession.value = UserSession(
            userId = "admin-demo-1",
            negocioId = demoNegocioId,
            nombreNegocio = demoNegocio.nombre,
            email = demoNegocio.adminEmail,
            rol = Rol.ADMIN
        )
    }

    // --- AUTH REPOSITORY ---
    override suspend fun registrarNegocio(
        nombreNegocio: String,
        adminEmail: String,
        adminPassword: String,
        cocinaPin: String
    ): Result<UserSession> {
        val negocioId = "negocio-" + UUID.randomUUID().toString().take(8)
        val nuevoNegocio = Negocio(
            id = negocioId,
            nombre = nombreNegocio.trim(),
            adminEmail = adminEmail.trim().lowercase(),
            cocinaPin = cocinaPin.trim()
        )
        negocios.add(nuevoNegocio)

        val session = UserSession(
            userId = "usr-" + UUID.randomUUID().toString().take(6),
            negocioId = negocioId,
            nombreNegocio = nuevoNegocio.nombre,
            email = nuevoNegocio.adminEmail,
            rol = Rol.ADMIN
        )
        _currentSession.value = session
        return Result.success(session)
    }

    override suspend fun loginAdmin(email: String, password: String): Result<UserSession> {
        val negocio = negocios.find { it.adminEmail.equals(email.trim(), ignoreCase = true) }
        return if (negocio != null) {
            val session = UserSession(
                userId = "usr-" + UUID.randomUUID().toString().take(6),
                negocioId = negocio.id,
                nombreNegocio = negocio.nombre,
                email = negocio.adminEmail,
                rol = Rol.ADMIN
            )
            _currentSession.value = session
            Result.success(session)
        } else {
            Result.failure(Exception("Credenciales no encontradas para este correo."))
        }
    }

    override suspend fun loginCocinero(codigoONegocioId: String, pin: String): Result<UserSession> {
        val query = codigoONegocioId.trim()
        val negocio = negocios.find { 
            (it.id.equals(query, ignoreCase = true) || it.nombre.contains(query, ignoreCase = true)) &&
            it.cocinaPin == pin.trim()
        }
        return if (negocio != null) {
            val session = UserSession(
                userId = "cocina-" + UUID.randomUUID().toString().take(6),
                negocioId = negocio.id,
                nombreNegocio = negocio.nombre,
                email = "cocina@${negocio.id}.local",
                rol = Rol.COCINERO
            )
            _currentSession.value = session
            Result.success(session)
        } else {
            Result.failure(Exception("PIN o Identificador de negocio incorrecto."))
        }
    }

    override suspend fun cerrarSesion() {
        _currentSession.value = null
    }

    // --- MENU REPOSITORY ---
    override fun getProductos(negocioId: String, soloActivos: Boolean): Flow<List<Producto>> {
        return productosFlow.map { list ->
            list.filter { it.negocioId == negocioId && (!soloActivos || it.activo) }
        }
    }

    override suspend fun guardarProducto(producto: Producto): Result<Unit> {
        val current = productosFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == producto.id }
        if (index >= 0) {
            current[index] = producto
        } else {
            val nuevo = if (producto.id.isBlank()) producto.copy(id = UUID.randomUUID().toString()) else producto
            current.add(nuevo)
        }
        productosFlow.value = current
        return Result.success(Unit)
    }

    override suspend fun cambiarEstadoActivoProducto(negocioId: String, productoId: String, activo: Boolean): Result<Unit> {
        val current = productosFlow.value.toMutableList()
        val index = current.indexOfFirst { it.negocioId == negocioId && it.id == productoId }
        if (index >= 0) {
            current[index] = current[index].copy(activo = activo)
            productosFlow.value = current
            return Result.success(Unit)
        }
        return Result.failure(Exception("Producto no encontrado"))
    }

    override fun getModificadores(negocioId: String): Flow<List<Modificador>> {
        return modificadoresFlow.map { list ->
            list.filter { it.negocioId == negocioId }
        }
    }

    override suspend fun guardarModificador(modificador: Modificador): Result<Unit> {
        val current = modificadoresFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == modificador.id }
        if (index >= 0) {
            current[index] = modificador
        } else {
            val nuevo = if (modificador.id.isBlank()) modificador.copy(id = UUID.randomUUID().toString()) else modificador
            current.add(nuevo)
        }
        modificadoresFlow.value = current
        return Result.success(Unit)
    }

    // --- ORDEN REPOSITORY ---
    override fun getOrdenesActivas(negocioId: String): Flow<List<Orden>> {
        return ordenesFlow.map { list ->
            list.filter { it.negocioId == negocioId && it.estado == EstadoOrden.ACTIVA }
                .sortedBy { it.timestampCobro }
        }
    }

    override fun getProximoFolio(negocioId: String): Flow<Int> {
        return proximoFolioFlow.asStateFlow()
    }

    override suspend fun crearOrden(orden: Orden): Result<Orden> {
        val nuevaOrden = orden.copy(
            id = if (orden.id.isBlank()) UUID.randomUUID().toString() else orden.id,
            folioDiario = folioCounter++,
            estado = EstadoOrden.ACTIVA,
            timestampCobro = System.currentTimeMillis()
        )
        proximoFolioFlow.value = folioCounter
        val current = ordenesFlow.value.toMutableList()
        current.add(nuevaOrden)
        ordenesFlow.value = current
        return Result.success(nuevaOrden)
    }

    override suspend fun marcarOrdenEntregada(negocioId: String, ordenId: String): Result<Unit> {
        val current = ordenesFlow.value.toMutableList()
        val index = current.indexOfFirst { it.negocioId == negocioId && it.id == ordenId }
        if (index >= 0) {
            current[index] = current[index].copy(estado = EstadoOrden.ENTREGADA)
            ordenesFlow.value = current
            return Result.success(Unit)
        }
        return Result.failure(Exception("Orden no encontrada"))
    }

    override suspend fun cancelarOrden(negocioId: String, ordenId: String, motivo: String): Result<Unit> {
        val current = ordenesFlow.value.toMutableList()
        val index = current.indexOfFirst { it.negocioId == negocioId && it.id == ordenId }
        if (index >= 0) {
            current[index] = current[index].copy(
                estado = EstadoOrden.CANCELADA,
                motivoCancelacion = motivo
            )
            ordenesFlow.value = current
            return Result.success(Unit)
        }
        return Result.failure(Exception("Orden no encontrada"))
    }

    override suspend fun getOrdenesHistoricas(negocioId: String, fechaInicio: Long, fechaFin: Long): Result<List<Orden>> {
        val ordenes = ordenesFlow.value.filter {
            it.negocioId == negocioId && it.timestampCobro in fechaInicio..fechaFin
        }
        return Result.success(ordenes)
    }

    // --- REPORTE REPOSITORY ---
    override suspend fun generarReporte(negocioId: String, fechaInicio: Long, fechaFin: Long): Result<ReporteVentas> {
        val ordenesPeriodo = ordenesFlow.value.filter {
            it.negocioId == negocioId && it.timestampCobro in fechaInicio..fechaFin
        }

        // RF16, RF17, RF18: Las órdenes canceladas se excluyen totalmente de los totales financieros y conteos de productos
        val validas = ordenesPeriodo.filter { it.estado == EstadoOrden.ENTREGADA || it.estado == EstadoOrden.ACTIVA }
        val canceladas = ordenesPeriodo.filter { it.estado == EstadoOrden.CANCELADA }

        val totalVentas = validas.sumOf { it.total }
        val ventasEfectivo = validas.filter { it.metodoPago == MetodoPago.EFECTIVO }.sumOf { it.total }
        val ventasTransferencia = validas.filter { it.metodoPago == MetodoPago.TRANSFERENCIA }.sumOf { it.total }
        val ventasTarjeta = validas.filter { it.metodoPago == MetodoPago.TARJETA }.sumOf { it.total }

        // Conteo por producto usando el snapshot histórico inmutable
        val conteoProductos = mutableMapOf<String, Int>()
        for (orden in validas) {
            for (item in orden.items) {
                val nombre = item.nombreProductoSnapshot
                conteoProductos[nombre] = (conteoProductos[nombre] ?: 0) + item.cantidad
            }
        }

        val masVendido = conteoProductos.maxByOrNull { it.value }?.toPair()
        val menosVendido = conteoProductos.minByOrNull { it.value }?.toPair()

        return Result.success(
            ReporteVentas(
                fechaInicio = fechaInicio,
                fechaFin = fechaFin,
                totalVentas = totalVentas,
                totalOrdenes = validas.size,
                ventasEfectivo = ventasEfectivo,
                ventasTransferencia = ventasTransferencia,
                ventasTarjeta = ventasTarjeta,
                productoMasVendido = masVendido,
                productoMenosVendido = menosVendido,
                ordenesValidas = validas,
                ordenesCanceladas = canceladas
            )
        )
    }
}
