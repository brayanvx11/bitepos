package com.example.bitepos.ui.screens.cocinero

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bitepos.data.model.Orden
import com.example.bitepos.data.repository.OrdenRepository
import com.example.bitepos.data.repository.RepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn

class KdsViewModel(
    val negocioId: String,
    val nombreNegocio: String,
    private val ordenRepository: OrdenRepository = RepositoryProvider.ordenRepository
) : ViewModel() {

    // Flujo en tiempo real de órdenes activas (RF09, RF10) protegido contra excepciones no controladas
    val ordenesCocina: StateFlow<List<Orden>> = if (negocioId.isBlank()) {
        MutableStateFlow(emptyList())
    } else {
        ordenRepository.getOrdenesActivas(negocioId)
            .catch { e ->
                android.util.Log.e("KdsViewModel", "Error en flujo de cocina: ${e.message}", e)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    val ordenesDelDia: StateFlow<List<Orden>> = if (negocioId.isBlank()) {
        MutableStateFlow(emptyList())
    } else {
        ordenRepository.getOrdenesDelDia(negocioId)
            .catch { e ->
                android.util.Log.e("KdsViewModel", "Error en flujo del día: ${e.message}", e)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }
}
