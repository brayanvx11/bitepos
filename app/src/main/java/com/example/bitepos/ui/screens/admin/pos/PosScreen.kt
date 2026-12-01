package com.example.bitepos.ui.screens.admin.pos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dining
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TakeoutDining
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.bitepos.data.model.ItemOrden
import com.example.bitepos.data.model.MetodoPago
import com.example.bitepos.data.model.ModificadorSnapshot
import com.example.bitepos.data.model.Orden
import com.example.bitepos.data.model.Producto
import com.example.bitepos.data.model.TipoConsumo
import com.example.bitepos.ui.components.FolioBadge
import com.example.bitepos.ui.theme.BurgerOrange
import com.example.bitepos.ui.theme.BurgerOrangeDark
import com.example.bitepos.ui.theme.KitchenGreen
import com.example.bitepos.ui.theme.TextPrimary
import com.example.bitepos.util.TicketShareHelper
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    viewModel: PosViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val productos by viewModel.productos.collectAsState()
    val modificadores by viewModel.modificadores.collectAsState()
    val proximoFolio by viewModel.proximoFolio.collectAsState()

    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("es", "MX")) }

    var mostrarModalCobro by remember { mutableStateOf(false) }
    var mostrarCarritoSheet by remember { mutableStateOf(false) }

    val categorias = remember(productos) {
        listOf("Todos") + productos.map { it.categoria }.distinct()
    }

    val productosFiltrados = remember(productos, uiState.categoriaSeleccionada) {
        if (uiState.categoriaSeleccionada == "Todos") productos
        else productos.filter { it.categoria == uiState.categoriaSeleccionada }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
    ) {
        val isCompact = maxWidth < 600.dp
        val isLandscapePhone = maxWidth >= 600.dp && maxHeight < 500.dp

        if (isCompact) {
            // --- DISEÑO PARA CELULAR: MENÚ COMPLETO + BARRA INFERIOR DE COMANDA ---
            Column(modifier = Modifier.fillMaxSize()) {
                MenuCatalogoSection(
                    productosFiltrados = productosFiltrados,
                    categorias = categorias,
                    categoriaSeleccionada = uiState.categoriaSeleccionada,
                    tipoConsumo = uiState.tipoConsumo,
                    currencyFormat = currencyFormat,
                    isCompact = true,
                    onSelectTipoConsumo = { viewModel.setTipoConsumo(it) },
                    onSelectCategoria = { viewModel.seleccionarCategoria(it) },
                    onSelectProducto = { viewModel.abrirDialogoProducto(it) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )

                // Barra inferior fija con resumen de orden actual y acceso al carrito
                Surface(
                    color = Color.White,
                    shadowElevation = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val totalArticulos = uiState.carrito.sumOf { it.cantidad }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { mostrarCarritoSheet = true }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Orden actual: #%03d • %s".format(proximoFolio, uiState.tipoConsumo.label),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BurgerOrange,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (totalArticulos == 0) "Comanda vacía"
                                else "$totalArticulos art. • ${currencyFormat.format(viewModel.totalCarrito)}",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { mostrarCarritoSheet = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (uiState.carrito.isNotEmpty()) KitchenGreen else BurgerOrange,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.carrito.isNotEmpty()) "Ver / Cobrar" else "Comanda",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (mostrarCarritoSheet) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { mostrarCarritoSheet = false },
                    sheetState = sheetState,
                    containerColor = Color.White
                ) {
                    ComandaPanel(
                        carrito = uiState.carrito,
                        proximoFolio = proximoFolio,
                        tipoConsumo = uiState.tipoConsumo,
                        totalCarrito = viewModel.totalCarrito,
                        procesandoCobro = uiState.procesandoCobro,
                        currencyFormat = currencyFormat,
                        onLimpiarCarrito = { viewModel.limpiarCarrito() },
                        onRemoverItem = { viewModel.removerItemDelCarrito(it) },
                        onCobrar = {
                            mostrarCarritoSheet = false
                            mostrarModalCobro = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 280.dp, max = 560.dp)
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp)
                    )
                }
            }
        } else {
            // --- DISEÑO PARA TABLET / TELÉFONO HORIZONTAL: DOS COLUMNAS ---
            Row(modifier = Modifier.fillMaxSize()) {
                MenuCatalogoSection(
                    productosFiltrados = productosFiltrados,
                    categorias = categorias,
                    categoriaSeleccionada = uiState.categoriaSeleccionada,
                    tipoConsumo = uiState.tipoConsumo,
                    currencyFormat = currencyFormat,
                    isCompact = isLandscapePhone,
                    isLandscapePhone = isLandscapePhone,
                    onSelectTipoConsumo = { viewModel.setTipoConsumo(it) },
                    onSelectCategoria = { viewModel.seleccionarCategoria(it) },
                    onSelectProducto = { viewModel.abrirDialogoProducto(it) },
                    modifier = Modifier
                        .weight(if (isLandscapePhone) 1.45f else 1.3f)
                        .fillMaxHeight()
                )

                Card(
                    modifier = Modifier
                        .weight(if (isLandscapePhone) 0.85f else 0.9f)
                        .fillMaxHeight()
                        .padding(
                            top = if (isLandscapePhone) 8.dp else 16.dp,
                            end = if (isLandscapePhone) 8.dp else 16.dp,
                            bottom = if (isLandscapePhone) 8.dp else 16.dp
                        ),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    ComandaPanel(
                        carrito = uiState.carrito,
                        proximoFolio = proximoFolio,
                        tipoConsumo = uiState.tipoConsumo,
                        totalCarrito = viewModel.totalCarrito,
                        procesandoCobro = uiState.procesandoCobro,
                        currencyFormat = currencyFormat,
                        isLandscapePhone = isLandscapePhone,
                        onLimpiarCarrito = { viewModel.limpiarCarrito() },
                        onRemoverItem = { viewModel.removerItemDelCarrito(it) },
                        onCobrar = { mostrarModalCobro = true },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (isLandscapePhone) 10.dp else 16.dp)
                    )
                }
            }
        }
    }

    // --- DIÁLOGO DE PERSONALIZACIÓN Y MODIFICADORES POR PRODUCTO (RF05, RF08) ---
    uiState.productoEnEdicion?.let { prod ->
        DialogoPersonalizarProducto(
            producto = prod,
            modificadoresDisponibles = modificadores.filter { it.nombre in prod.modificadoresDisponibles },
            onConfirmar = { cant, mods, notas ->
                viewModel.agregarItemAlCarrito(prod, cant, mods, notas)
            },
            onDescartar = { viewModel.cerrarDialogoProducto() }
        )
    }

    // --- DIÁLOGO DE SELECCIÓN DE MÉTODO DE PAGO (RF13) ---
    if (mostrarModalCobro) {
        DialogoMetodoPago(
            folioActual = proximoFolio,
            tipoConsumo = uiState.tipoConsumo,
            cantidadArticulos = uiState.carrito.sumOf { it.cantidad },
            total = viewModel.totalCarrito,
            onSeleccionarMetodo = { metodo ->
                mostrarModalCobro = false
                viewModel.procesarCobro(metodo)
            },
            onCerrar = { mostrarModalCobro = false }
        )
    }

    // --- DIÁLOGO POST-COBRO: TICKET DIGITAL (RF14) ---
    uiState.ordenRecienCobrada?.let { orden ->
        DialogoTicketDigital(
            orden = orden,
            nombreNegocio = viewModel.nombreNegocio,
            onCompartirWhatsApp = { tel ->
                val txt = TicketShareHelper.generarTextoTicket(orden, viewModel.nombreNegocio)
                TicketShareHelper.compartirPorWhatsApp(context, tel, txt)
            },
            onCompartirEmail = { email ->
                val txt = TicketShareHelper.generarTextoTicket(orden, viewModel.nombreNegocio)
                TicketShareHelper.compartirPorEmail(context, email, orden, txt)
            },
            onCerrar = { viewModel.cerrarDialogoCobroExitoso() }
        )
    }
}

@Composable
private fun MenuCatalogoSection(
    productosFiltrados: List<Producto>,
    categorias: List<String>,
    categoriaSeleccionada: String,
    tipoConsumo: TipoConsumo,
    currencyFormat: NumberFormat,
    isCompact: Boolean,
    isLandscapePhone: Boolean = false,
    onSelectTipoConsumo: (TipoConsumo) -> Unit,
    onSelectCategoria: (String) -> Unit,
    onSelectProducto: (Producto) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(if (isLandscapePhone) 8.dp else if (isCompact) 12.dp else 16.dp)
    ) {
        // Selector Comer aquí / Para llevar (RF07)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .padding(if (isLandscapePhone) 4.dp else 6.dp),
            horizontalArrangement = Arrangement.spacedBy(if (isLandscapePhone) 6.dp else 8.dp)
        ) {
            Button(
                onClick = { onSelectTipoConsumo(TipoConsumo.COMER_AQUI) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (tipoConsumo == TipoConsumo.COMER_AQUI) BurgerOrange else Color(0xFFF0F0F0),
                    contentColor = if (tipoConsumo == TipoConsumo.COMER_AQUI) Color.White else Color.DarkGray
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = if (isLandscapePhone) 6.dp else 10.dp),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Dining, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Para comer aquí",
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompact) 12.sp else 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = { onSelectTipoConsumo(TipoConsumo.PARA_LLEVAR) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (tipoConsumo == TipoConsumo.PARA_LLEVAR) BurgerOrange else Color(0xFFF0F0F0),
                    contentColor = if (tipoConsumo == TipoConsumo.PARA_LLEVAR) Color.White else Color.DarkGray
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = if (isLandscapePhone) 6.dp else 10.dp),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.TakeoutDining, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Para llevar",
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompact) 12.sp else 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(if (isLandscapePhone) 6.dp else 10.dp))

        // Chips de Categorías
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categorias) { cat ->
                val isSelected = cat == categoriaSeleccionada
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectCategoria(cat) },
                    label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BurgerOrange,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(if (isLandscapePhone) 6.dp else 10.dp))

        // Cuadrícula de Productos
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = if (isLandscapePhone) 135.dp else if (isCompact) 145.dp else 160.dp),
            verticalArrangement = Arrangement.spacedBy(if (isLandscapePhone) 8.dp else 10.dp),
            horizontalArrangement = Arrangement.spacedBy(if (isLandscapePhone) 8.dp else 10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(productosFiltrados) { prod ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectProducto(prod) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(if (isLandscapePhone) 10.dp else if (isCompact) 12.dp else 14.dp)
                    ) {
                        Text(
                            text = prod.nombre,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isCompact) 13.sp else 15.sp,
                            maxLines = if (isLandscapePhone) 1 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(if (isLandscapePhone) 2.dp else 4.dp))
                        Text(
                            text = prod.descripcion,
                            fontSize = 11.sp,
                            color = Color.Gray,
                            maxLines = if (isLandscapePhone) 1 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(if (isLandscapePhone) 6.dp else 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currencyFormat.format(prod.precio),
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = BurgerOrange
                            )
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(BurgerOrange.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Agregar",
                                    tint = BurgerOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComandaPanel(
    carrito: List<ItemOrden>,
    proximoFolio: Int,
    tipoConsumo: TipoConsumo,
    totalCarrito: Double,
    procesandoCobro: Boolean,
    currencyFormat: NumberFormat,
    isLandscapePhone: Boolean = false,
    onLimpiarCarrito: () -> Unit,
    onRemoverItem: (Int) -> Unit,
    onCobrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = BurgerOrange)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        "Comanda en Caja",
                        color = TextPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = if (isLandscapePhone) 15.sp else 17.sp
                    )
                    Text(
                        text = "Orden actual: #%03d • %s".format(proximoFolio, tipoConsumo.label),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BurgerOrange
                    )
                }
            }
            if (carrito.isNotEmpty()) {
                TextButton(onClick = onLimpiarCarrito) {
                    Text("Limpiar", color = Color.Red, fontSize = 12.sp)
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

        if (carrito.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Agrega productos desde el menú",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(carrito) { index, item ->
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.cantidad}x ${item.nombreProductoSnapshot}",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                for (mod in item.modificadores) {
                                    Text(
                                        text = "+ ${mod.nombre}" + if (mod.precioExtra > 0) " (${currencyFormat.format(mod.precioExtra)})" else "",
                                        fontSize = 12.sp,
                                        color = Color(0xFF555555)
                                    )
                                }
                                if (item.notasEspecificas.isNotBlank()) {
                                    Text(
                                        text = "Nota: ${item.notasEspecificas}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD32F2F)
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = currencyFormat.format(item.subtotal),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = BurgerOrange
                                )
                                IconButton(
                                    onClick = { onRemoverItem(index) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Eliminar",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = if (isLandscapePhone) 6.dp else 10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Total a Pagar:",
                color = TextPrimary,
                fontSize = if (isLandscapePhone) 14.sp else 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = currencyFormat.format(totalCarrito),
                fontSize = if (isLandscapePhone) 20.sp else 24.sp,
                fontWeight = FontWeight.Black,
                color = BurgerOrange
            )
        }

        Spacer(modifier = Modifier.height(if (isLandscapePhone) 8.dp else 12.dp))

        Button(
            onClick = onCobrar,
            enabled = carrito.isNotEmpty() && !procesandoCobro,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isLandscapePhone) 42.dp else 50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = KitchenGreen,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            if (procesandoCobro) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
            } else {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cobrar Comanda", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun DialogoPersonalizarProducto(
    producto: Producto,
    modificadoresDisponibles: List<com.example.bitepos.data.model.Modificador>,
    onConfirmar: (Int, List<ModificadorSnapshot>, String) -> Unit,
    onDescartar: () -> Unit
) {
    var cantidad by remember { mutableIntStateOf(1) }
    val modificadoresSeleccionados = remember { mutableStateListOf<ModificadorSnapshot>() }
    var notas by remember { mutableStateOf("") }
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("es", "MX")) }

    AlertDialog(
        onDismissRequest = onDescartar,
        title = {
            Column {
                Text(producto.nombre, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(currencyFormat.format(producto.precio), color = BurgerOrange, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp)
            ) {
                // Selector de Cantidad
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Cantidad:", fontWeight = FontWeight.Medium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (cantidad > 1) cantidad-- }) {
                            Icon(Icons.Default.Remove, contentDescription = null)
                        }
                        Text("$cantidad", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { cantidad++ }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                // Opciones y Modificadores (RF05)
                if (modificadoresDisponibles.isNotEmpty()) {
                    Text("Modificadores / Extras:", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyColumn(modifier = Modifier.height(130.dp)) {
                        items(modificadoresDisponibles) { mod ->
                            val estaSeleccionado = modificadoresSeleccionados.any { it.nombre == mod.nombre }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (estaSeleccionado) {
                                            modificadoresSeleccionados.removeAll { it.nombre == mod.nombre }
                                        } else {
                                            modificadoresSeleccionados.add(
                                                ModificadorSnapshot(mod.nombre, mod.precioExtra)
                                            )
                                        }
                                    }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = estaSeleccionado,
                                    onCheckedChange = { chk ->
                                        if (chk) {
                                            modificadoresSeleccionados.add(ModificadorSnapshot(mod.nombre, mod.precioExtra))
                                        } else {
                                            modificadoresSeleccionados.removeAll { it.nombre == mod.nombre }
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = BurgerOrange)
                                )
                                Text(
                                    text = mod.nombre + if (mod.precioExtra > 0) " (+${currencyFormat.format(mod.precioExtra)})" else "",
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Notas específicas de preparación (RF08)
                OutlinedTextField(
                    value = notas,
                    onValueChange = { notas = it },
                    label = { Text("Instrucciones para cocina (ej. Sin cebolla)") },
                    placeholder = { Text("Término, sin condimentos, etc.") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(cantidad, modificadoresSeleccionados.toList(), notas) },
                colors = ButtonDefaults.buttonColors(containerColor = BurgerOrange)
            ) {
                Text("Agregar a Comanda")
            }
        },
        dismissButton = {
            TextButton(onClick = onDescartar) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun DialogoMetodoPago(
    folioActual: Int,
    tipoConsumo: TipoConsumo,
    cantidadArticulos: Int,
    total: Double,
    onSeleccionarMetodo: (MetodoPago) -> Unit,
    onCerrar: () -> Unit
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("es", "MX")) }
    val config = LocalConfiguration.current
    val isLandscapePhone = config.screenWidthDp >= 600 && config.screenHeightDp < 500

    AlertDialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = !isLandscapePhone),
        modifier = if (isLandscapePhone) Modifier.widthIn(max = 520.dp).fillMaxWidth(0.92f) else Modifier,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                if (isLandscapePhone) {
                    Text(
                        text = "Orden #%03d • Total: %s".format(folioActual, currencyFormat.format(total)),
                        color = BurgerOrange,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text("Seleccionar Método de Pago", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(BurgerOrange.copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Orden actual: #%03d • %s (%d art.)".format(
                                folioActual,
                                tipoConsumo.label,
                                cantidadArticulos
                            ),
                            color = BurgerOrange,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Total: ${currencyFormat.format(total)}",
                        color = BurgerOrange,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
                    )
                }
            }
        },
        text = {
            if (isLandscapePhone) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onSeleccionarMetodo(MetodoPago.EFECTIVO) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32), contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.LocalAtm, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Efectivo", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                    }

                    Button(
                        onClick = { onSeleccionarMetodo(MetodoPago.TRANSFERENCIA) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0), contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Transfer.", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                    }

                    Button(
                        onClick = { onSeleccionarMetodo(MetodoPago.TARJETA) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A), contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tarjeta", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Efectivo
                    Button(
                        onClick = { onSeleccionarMetodo(MetodoPago.EFECTIVO) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32), contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.LocalAtm, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Efectivo", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    // Transferencia
                    Button(
                        onClick = { onSeleccionarMetodo(MetodoPago.TRANSFERENCIA) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0), contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.PhoneAndroid, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Transferencia Electrónica", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    // Tarjeta
                    Button(
                        onClick = { onSeleccionarMetodo(MetodoPago.TARJETA) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A), contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.CreditCard, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pago con Tarjeta", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onCerrar) {
                Text("Volver")
            }
        }
    )
}

@Composable
fun DialogoTicketDigital(
    orden: Orden,
    nombreNegocio: String,
    onCompartirWhatsApp: (String) -> Unit,
    onCompartirEmail: (String) -> Unit,
    onCerrar: () -> Unit
) {
    var telefono by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("es", "MX")) }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("¡Orden Cobrada con Éxito!", color = KitchenGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(4.dp))
                FolioBadge(folio = orden.folioDiario, fontSize = 24)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Total: ${currencyFormat.format(orden.total)} (${orden.metodoPago.label})", fontSize = 13.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "La comanda ya está visible en la pantalla de cocina. Si el cliente requiere ticket digital, envíalo a continuación:",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Enviar WhatsApp (RF14)
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono WhatsApp (10 dígitos)") },
                    placeholder = { Text("ej. 5512345678") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { onCompartirWhatsApp(telefono) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Enviar Ticket por WhatsApp", color = Color.White, fontWeight = FontWeight.Bold)
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                // Enviar Correo Electrónico (RF14)
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo Electrónico") },
                    placeholder = { Text("cliente@email.com") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { onCompartirEmail(email) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Enviar Ticket por Correo", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCerrar,
                colors = ButtonDefaults.buttonColors(containerColor = BurgerOrange)
            ) {
                Text("Listo / Siguiente Orden")
            }
        }
    )
}
