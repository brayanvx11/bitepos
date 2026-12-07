package com.example.bitepos.data.repository

import com.example.bitepos.data.model.Modificador
import com.example.bitepos.data.model.Orden
import com.example.bitepos.data.model.Producto
import com.example.bitepos.data.model.ReporteVentas
import com.example.bitepos.data.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val currentSession: StateFlow<UserSession?>
    suspend fun registrarNegocio(
        nombreNegocio: String,
        adminEmail: String,
        adminPassword: String,
        cocinaPin: String
    ): Result<UserSession>
    suspend fun loginAdmin(email: String, password: String): Result<UserSession>
    suspend fun loginCocinero(codigoONegocioId: String, pin: String): Result<UserSession>
    suspend fun cerrarSesion()
}

interface MenuRepository {
    fun getProductos(negocioId: String, soloActivos: Boolean = true): Flow<List<Producto>>
    suspend fun guardarProducto(producto: Producto): Result<Unit>
    suspend fun cambiarEstadoActivoProducto(negocioId: String, productoId: String, activo: Boolean): Result<Unit>
    fun getModificadores(negocioId: String): Flow<List<Modificador>>
    suspend fun guardarModificador(modificador: Modificador): Result<Unit>
}

interface OrdenRepository {
    fun getOrdenesActivas(negocioId: String): Flow<List<Orden>>
    fun getOrdenesDelDia(negocioId: String): Flow<List<Orden>>
    fun getProximoFolio(negocioId: String): Flow<Int>
    suspend fun crearOrden(orden: Orden): Result<Orden>
    suspend fun marcarOrdenEntregada(negocioId: String, ordenId: String): Result<Unit>
    suspend fun cancelarOrden(negocioId: String, ordenId: String, motivo: String): Result<Unit>
    suspend fun getOrdenesHistoricas(negocioId: String, fechaInicio: Long, fechaFin: Long): Result<List<Orden>>
}

interface ReporteRepository {
    suspend fun generarReporte(
        negocioId: String,
        fechaInicio: Long,
        fechaFin: Long,
        horaInicio: Int? = null,
        horaFin: Int? = null
    ): Result<ReporteVentas>
}
