package com.example.bitepos.ui.screens.admin.ordenes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bitepos.data.model.Orden
import com.example.bitepos.data.repository.OrdenRepository
import com.example.bitepos.data.repository.RepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminOrdenesViewModel(
    val negocioId: String,
    private val ordenRepository: OrdenRepository = RepositoryProvider.ordenRepository
) : ViewModel() {

    val ordenesActivas: StateFlow<List<Orden>> = ordenRepository.getOrdenesActivas(negocioId)
        .catch { e ->
            android.util.Log.e("AdminOrdenesVM", "Error en órdenes activas: ${e.message}", e)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ordenesDelDia: StateFlow<List<Orden>> = ordenRepository.getOrdenesDelDia(negocioId)
        .catch { e ->
            android.util.Log.e("AdminOrdenesVM", "Error en órdenes del día: ${e.message}", e)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _ordenPorCancelar = MutableStateFlow<Orden?>(null)
    val ordenPorCancelar: StateFlow<Orden?> = _ordenPorCancelar.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun marcarEntregada(ordenId: String) {
        viewModelScope.launch {
            val res = ordenRepository.marcarOrdenEntregada(negocioId, ordenId)
            res.onSuccess {
                _mensaje.value = "Orden entregada con éxito."
            }.onFailure {
                _mensaje.value = "Error al marcar la orden: ${it.localizedMessage}"
            }
        }
    }

    fun prepararCancelacion(orden: Orden) {
        _ordenPorCancelar.value = orden
    }

    fun descartarCancelacion() {
        _ordenPorCancelar.value = null
    }

    fun confirmarCancelacion(motivo: String) {
        val orden = _ordenPorCancelar.value ?: return
        viewModelScope.launch {
            val res = ordenRepository.cancelarOrden(negocioId, orden.id, motivo)
            res.onSuccess {
                _ordenPorCancelar.value = null
                _mensaje.value = "Orden #${orden.folioDiario} cancelada correctamente."
            }.onFailure {
                _mensaje.value = "Error al cancelar: ${it.localizedMessage}"
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
