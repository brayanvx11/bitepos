package com.example.bitepos.ui.screens.admin.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bitepos.data.model.Modificador
import com.example.bitepos.data.model.Producto
import com.example.bitepos.data.repository.MenuRepository
import com.example.bitepos.data.repository.RepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminMenuViewModel(
    val negocioId: String,
    private val menuRepository: MenuRepository = RepositoryProvider.menuRepository
) : ViewModel() {

    // Todos los productos incluyendo inactivos (RF04)
    val productos: StateFlow<List<Producto>> = menuRepository.getProductos(negocioId, soloActivos = false)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val modificadores: StateFlow<List<Modificador>> = menuRepository.getModificadores(negocioId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _productoEnEdicion = MutableStateFlow<Producto?>(null)
    val productoEnEdicion: StateFlow<Producto?> = _productoEnEdicion.asStateFlow()

    private val _mostrarDialogoNuevoMod = MutableStateFlow(false)
    val mostrarDialogoNuevoMod: StateFlow<Boolean> = _mostrarDialogoNuevoMod.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun nuevoProducto() {
        _productoEnEdicion.value = Producto(
            id = "",
            negocioId = negocioId,
            nombre = "",
            descripcion = "",
            precio = 0.0,
            categoria = "Hamburguesas",
            activo = true,
            modificadoresDisponibles = emptyList()
        )
    }

    fun editarProducto(producto: Producto) {
        _productoEnEdicion.value = producto
    }

    fun cerrarDialogoProducto() {
        _productoEnEdicion.value = null
    }

    fun guardarProducto(producto: Producto) {
        viewModelScope.launch {
            val res = menuRepository.guardarProducto(producto)
            res.onSuccess {
                _productoEnEdicion.value = null
                _mensaje.value = "Producto guardado con éxito."
            }.onFailure {
                _mensaje.value = "Error al guardar: ${it.localizedMessage}"
            }
        }
    }

    // Desactivación lógica (RF04): no elimina el registro para preservar los reportes
    fun toggleActivoProducto(producto: Producto) {
        viewModelScope.launch {
            val nuevoEstado = !producto.activo
            val res = menuRepository.cambiarEstadoActivoProducto(negocioId, producto.id, nuevoEstado)
            res.onSuccess {
                val texto = if (nuevoEstado) "activado" else "desactivado (oculto de caja)"
                _mensaje.value = "Producto $texto."
            }.onFailure {
                _mensaje.value = "Error: ${it.localizedMessage}"
            }
        }
    }

    fun abrirDialogoModificador() {
        _mostrarDialogoNuevoMod.value = true
    }

    fun cerrarDialogoModificador() {
        _mostrarDialogoNuevoMod.value = false
    }

    fun guardarModificador(nombre: String, precioExtra: Double) {
        if (nombre.isBlank()) return
        viewModelScope.launch {
            val mod = Modificador(
                negocioId = negocioId,
                nombre = nombre.trim(),
                precioExtra = precioExtra
            )
            val res = menuRepository.guardarModificador(mod)
            res.onSuccess {
                _mostrarDialogoNuevoMod.value = false
                _mensaje.value = "Modificador agregado."
            }.onFailure {
                _mensaje.value = "Error: ${it.localizedMessage}"
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
