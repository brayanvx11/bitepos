package com.example.bitepos.ui.screens.admin.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bitepos.data.model.ItemOrden
import com.example.bitepos.data.model.MetodoPago
import com.example.bitepos.data.model.Modificador
import com.example.bitepos.data.model.ModificadorSnapshot
import com.example.bitepos.data.model.Orden
import com.example.bitepos.data.model.Producto
import com.example.bitepos.data.model.TipoConsumo
import com.example.bitepos.data.repository.MenuRepository
import com.example.bitepos.data.repository.OrdenRepository
import com.example.bitepos.data.repository.RepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PosUiState(
    val carrito: List<ItemOrden> = emptyList(),
    val tipoConsumo: TipoConsumo = TipoConsumo.COMER_AQUI,
    val categoriaSeleccionada: String = "Todos",
    val productoEnEdicion: Producto? = null,
    val ordenRecienCobrada: Orden? = null,
    val procesandoCobro: Boolean = false,
    val mensajeError: String? = null
)

class PosViewModel(
    val negocioId: String,
    val nombreNegocio: String,
    private val menuRepository: MenuRepository = RepositoryProvider.menuRepository,
    private val ordenRepository: OrdenRepository = RepositoryProvider.ordenRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PosUiState())
    val uiState: StateFlow<PosUiState> = _uiState.asStateFlow()

    // Solo productos activos (RF04)
    val productos: StateFlow<List<Producto>> = menuRepository.getProductos(negocioId, soloActivos = true)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val modificadores: StateFlow<List<Modificador>> = menuRepository.getModificadores(negocioId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val proximoFolio: StateFlow<Int> = ordenRepository.getProximoFolio(negocioId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val totalCarrito: Double
        get() = _uiState.value.carrito.sumOf { it.subtotal }

    fun seleccionarCategoria(cat: String) {
        _uiState.value = _uiState.value.copy(categoriaSeleccionada = cat)
    }

    fun setTipoConsumo(tipo: TipoConsumo) {
        _uiState.value = _uiState.value.copy(tipoConsumo = tipo)
    }

    fun abrirDialogoProducto(prod: Producto) {
        _uiState.value = _uiState.value.copy(productoEnEdicion = prod)
    }

    fun cerrarDialogoProducto() {
        _uiState.value = _uiState.value.copy(productoEnEdicion = null)
    }

    fun agregarItemAlCarrito(
        producto: Producto,
        cantidad: Int,
        modificadoresSeleccionados: List<ModificadorSnapshot>,
        notas: String
    ) {
        // Snapshot inmutable del nombre y precio del producto al momento de agregar (RF04)
        val item = ItemOrden(
            productoId = producto.id,
            nombreProductoSnapshot = producto.nombre,
            precioUnitarioSnapshot = producto.precio,
            cantidad = cantidad,
            modificadores = modificadoresSeleccionados,
            notasEspecificas = notas.trim()
        )
        val nuevoCarrito = _uiState.value.carrito + item
        _uiState.value = _uiState.value.copy(
            carrito = nuevoCarrito,
            productoEnEdicion = null
        )
    }

    fun removerItemDelCarrito(index: Int) {
        val nuevo = _uiState.value.carrito.toMutableList()
        if (index in nuevo.indices) {
            nuevo.removeAt(index)
            _uiState.value = _uiState.value.copy(carrito = nuevo)
        }
    }

    fun limpiarCarrito() {
        _uiState.value = _uiState.value.copy(carrito = emptyList())
    }

    fun procesarCobro(metodoPago: MetodoPago) {
        val carrito = _uiState.value.carrito
        if (carrito.isEmpty()) {
            _uiState.value = _uiState.value.copy(mensajeError = "El carrito está vacío.")
            return
        }

        _uiState.value = _uiState.value.copy(procesandoCobro = true, mensajeError = null)

        viewModelScope.launch {
            val orden = Orden(
                negocioId = negocioId,
                tipoConsumo = _uiState.value.tipoConsumo,
                items = carrito,
                total = totalCarrito,
                metodoPago = metodoPago
            )

            val result = ordenRepository.crearOrden(orden)
            result.onSuccess { ordenCreada ->
                _uiState.value = _uiState.value.copy(
                    carrito = emptyList(),
                    procesandoCobro = false,
                    ordenRecienCobrada = ordenCreada
                )
            }.onFailure { ex ->
                _uiState.value = _uiState.value.copy(
                    procesandoCobro = false,
                    mensajeError = ex.localizedMessage ?: "Error al registrar la orden."
                )
            }
        }
    }

    fun cerrarDialogoCobroExitoso() {
        _uiState.value = _uiState.value.copy(ordenRecienCobrada = null)
    }
}
