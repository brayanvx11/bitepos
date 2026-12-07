package com.example.bitepos.data.model

data class Modificador(
    val id: String = "",
    val negocioId: String = "",
    val nombre: String = "",
    val precioExtra: Double = 0.0
)

data class ModificadorSnapshot(
    val nombre: String = "",
    val precioExtra: Double = 0.0
)

data class Producto(
    val id: String = "",
    val negocioId: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val precio: Double = 0.0,
    val categoria: String = "Hamburguesas",
    val activo: Boolean = true,
    val modificadoresDisponibles: List<String> = emptyList()
)

data class ItemOrden(
    val productoId: String = "",
    val nombreProductoSnapshot: String = "",
    val precioUnitarioSnapshot: Double = 0.0,
    val cantidad: Int = 1,
    val modificadores: List<ModificadorSnapshot> = emptyList(),
    val notasEspecificas: String = ""
) {
    val totalModificadores: Double
        get() = modificadores.sumOf { it.precioExtra }

    val subtotal: Double
        get() = (precioUnitarioSnapshot + totalModificadores) * cantidad
}

data class Orden(
    val id: String = "",
    val folioDiario: Int = 1,
    val negocioId: String = "",
    val tipoConsumo: TipoConsumo = TipoConsumo.COMER_AQUI,
    val items: List<ItemOrden> = emptyList(),
    val total: Double = 0.0,
    val metodoPago: MetodoPago = MetodoPago.EFECTIVO,
    val estado: EstadoOrden = EstadoOrden.ACTIVA,
    val timestampCobro: Long = System.currentTimeMillis(),
    val timestampEntrega: Long? = null,
    val motivoCancelacion: String? = null
) {
    val folioFormateado: String
        get() = "#%03d".format(folioDiario)

    val duracionPreparacionMs: Long?
        get() = timestampEntrega?.let { (it - timestampCobro).coerceAtLeast(0L) }
}

data class ReporteVentas(
    val fechaInicio: Long = 0L,
    val fechaFin: Long = 0L,
    val horaInicio: Int? = null,
    val horaFin: Int? = null,
    val totalVentas: Double = 0.0,
    val totalOrdenes: Int = 0,
    val ventasEfectivo: Double = 0.0,
    val ventasTransferencia: Double = 0.0,
    val ventasTarjeta: Double = 0.0,
    val tiempoPromedioMs: Long? = null,
    val ordenesConTiempoCount: Int = 0,
    val ordenesEnMetaCount: Int = 0,
    val productoMasVendido: Pair<String, Int>? = null,
    val productoMenosVendido: Pair<String, Int>? = null,
    val ordenesValidas: List<Orden> = emptyList(),
    val ordenesCanceladas: List<Orden> = emptyList()
)
