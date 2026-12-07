package com.example.bitepos.ui.screens.admin.reportes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bitepos.data.model.ReporteVentas
import com.example.bitepos.data.repository.ReporteRepository
import com.example.bitepos.data.repository.RepositoryProvider
import com.example.bitepos.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import java.util.Calendar

enum class FiltroFechaTipo {
    HOY,
    AYER,
    ULTIMOS_7_DIAS,
    ESTE_MES,
    RANGO_PERSONALIZADO
}

enum class FiltroHoraTipo(val label: String, val horaInicio: Int?, val horaFin: Int?) {
    TODO_EL_DIA("Todo el día", null, null),
    MANANA("Mañana (06-11h)", 6, 11),
    TARDE("Tarde (12-17h)", 12, 17),
    NOCHE("Noche (18-23h)", 18, 23),
    PERSONALIZADO("Por hora", null, null)
}

class ReportesViewModel(
    val negocioId: String,
    private val reporteRepository: ReporteRepository = RepositoryProvider.reporteRepository
) : ViewModel() {

    private val _reporte = MutableStateFlow<ReporteVentas?>(null)
    val reporte: StateFlow<ReporteVentas?> = _reporte.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _filtroSeleccionado = MutableStateFlow(FiltroFechaTipo.HOY)
    val filtroSeleccionado: StateFlow<FiltroFechaTipo> = _filtroSeleccionado.asStateFlow()

    private val _rangoFechas = MutableStateFlow(Pair(DateUtils.getInicioDelDia(), DateUtils.getFinDelDia()))
    val rangoFechas: StateFlow<Pair<Long, Long>> = _rangoFechas.asStateFlow()

    private val _busquedaOrden = MutableStateFlow("")
    val busquedaOrden: StateFlow<String> = _busquedaOrden.asStateFlow()

    private val _filtroHoraTipo = MutableStateFlow(FiltroHoraTipo.TODO_EL_DIA)
    val filtroHoraTipo: StateFlow<FiltroHoraTipo> = _filtroHoraTipo.asStateFlow()

    private val _horaInicio = MutableStateFlow<Int?>(null)
    val horaInicio: StateFlow<Int?> = _horaInicio.asStateFlow()

    private val _horaFin = MutableStateFlow<Int?>(null)
    val horaFin: StateFlow<Int?> = _horaFin.asStateFlow()

    init {
        cargarReporteHoy()
    }

    fun actualizarBusqueda(query: String) {
        _busquedaOrden.value = query
    }

    fun seleccionarFiltroHora(tipo: FiltroHoraTipo) {
        _filtroHoraTipo.value = tipo
        if (tipo != FiltroHoraTipo.PERSONALIZADO) {
            _horaInicio.value = tipo.horaInicio
            _horaFin.value = tipo.horaFin
            recargar()
        }
    }

    fun aplicarRangoHoraPersonalizado(inicio: Int, fin: Int) {
        _filtroHoraTipo.value = FiltroHoraTipo.PERSONALIZADO
        _horaInicio.value = inicio.coerceIn(0, 23)
        _horaFin.value = fin.coerceIn(0, 23)
        recargar()
    }

    fun cargarReporteHoy() {
        _filtroSeleccionado.value = FiltroFechaTipo.HOY
        val inicio = DateUtils.getInicioDelDia()
        val fin = DateUtils.getFinDelDia()
        ejecutarConsulta(inicio, fin)
    }

    fun cargarAyer() {
        _filtroSeleccionado.value = FiltroFechaTipo.AYER
        val ayer = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }.timeInMillis
        val inicio = DateUtils.getInicioDelDia(ayer)
        val fin = DateUtils.getFinDelDia(ayer)
        ejecutarConsulta(inicio, fin)
    }

    fun cargarUltimos7Dias() {
        _filtroSeleccionado.value = FiltroFechaTipo.ULTIMOS_7_DIAS
        val fin = DateUtils.getFinDelDia()
        val inicio = DateUtils.getInicioDelDia(System.currentTimeMillis() - (6L * 24 * 60 * 60 * 1000))
        ejecutarConsulta(inicio, fin)
    }

    fun cargarEsteMes() {
        _filtroSeleccionado.value = FiltroFechaTipo.ESTE_MES
        val calInicio = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val inicio = DateUtils.getInicioDelDia(calInicio.timeInMillis)
        val fin = DateUtils.getFinDelDia()
        ejecutarConsulta(inicio, fin)
    }

    fun cargarRangoPersonalizado(inicio: Long, fin: Long) {
        _filtroSeleccionado.value = FiltroFechaTipo.RANGO_PERSONALIZADO
        val inicioNormalizado = DateUtils.getInicioDelDia(minOf(inicio, fin))
        val finNormalizado = DateUtils.getFinDelDia(maxOf(inicio, fin))
        ejecutarConsulta(inicioNormalizado, finNormalizado)
    }

    fun recargar() {
        if (_filtroSeleccionado.value == FiltroFechaTipo.HOY) {
            cargarReporteHoy()
        } else {
            val (inicio, fin) = _rangoFechas.value
            ejecutarConsulta(inicio, fin)
        }
    }

    private fun ejecutarConsulta(inicio: Long, fin: Long) {
        _rangoFechas.value = Pair(inicio, fin)
        _cargando.value = true
        _error.value = null
        val hInicio = _horaInicio.value
        val hFin = _horaFin.value
        viewModelScope.launch {
            val res = reporteRepository.generarReporte(negocioId, inicio, fin, hInicio, hFin)
            res.onSuccess {
                _reporte.value = it
            }.onFailure { e ->
                _error.value = e.message ?: "Error al generar el reporte"
            }
            _cargando.value = false
        }
    }
}
