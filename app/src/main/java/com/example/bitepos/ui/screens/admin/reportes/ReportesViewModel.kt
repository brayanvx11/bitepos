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

enum class FiltroFechaTipo {
    HOY,
    ULTIMOS_7_DIAS,
    RANGO_PERSONALIZADO
}

class ReportesViewModel(
    val negocioId: String,
    private val reporteRepository: ReporteRepository = RepositoryProvider.reporteRepository
) : ViewModel() {

    private val _reporte = MutableStateFlow<ReporteVentas?>(null)
    val reporte: StateFlow<ReporteVentas?> = _reporte.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _filtroSeleccionado = MutableStateFlow(FiltroFechaTipo.HOY)
    val filtroSeleccionado: StateFlow<FiltroFechaTipo> = _filtroSeleccionado.asStateFlow()

    init {
        cargarReporteHoy()
    }

    fun cargarReporteHoy() {
        _filtroSeleccionado.value = FiltroFechaTipo.HOY
        val inicio = DateUtils.getInicioDelDia()
        val fin = DateUtils.getFinDelDia()
        ejecutarConsulta(inicio, fin)
    }

    fun cargarUltimos7Dias() {
        _filtroSeleccionado.value = FiltroFechaTipo.ULTIMOS_7_DIAS
        val fin = DateUtils.getFinDelDia()
        val inicio = DateUtils.getInicioDelDia(System.currentTimeMillis() - (6L * 24 * 60 * 60 * 1000))
        ejecutarConsulta(inicio, fin)
    }

    fun cargarRangoPersonalizado(inicio: Long, fin: Long) {
        _filtroSeleccionado.value = FiltroFechaTipo.RANGO_PERSONALIZADO
        ejecutarConsulta(DateUtils.getInicioDelDia(inicio), DateUtils.getFinDelDia(fin))
    }

    private fun ejecutarConsulta(inicio: Long, fin: Long) {
        _cargando.value = true
        viewModelScope.launch {
            val res = reporteRepository.generarReporte(negocioId, inicio, fin)
            res.onSuccess {
                _reporte.value = it
            }
            _cargando.value = false
        }
    }
}
