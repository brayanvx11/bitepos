package com.example.bitepos.ui.screens.admin.pos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("es", "MX")) }

    var mostrarModalCobro by remember { mutableStateOf(false) }

    val categorias = remember(productos) {
        listOf("Todos") + productos.map { it.categoria }.distinct()
    }

    val productosFiltrados = remember(productos, uiState.categoriaSeleccionada) {
        if (uiState.categoriaSeleccionada == "Todos") productos
        else productos.filter { it.categoria == uiState.categoriaSeleccionada }
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
    ) {
        // --- COLUMNA IZQUIERDA: MENÚ Y CATÁLOGO ---
        Column(
            modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight()
                .padding(16.dp)
        ) {
            // Selector Comer aquí / Para llevar (RF07)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.setTipoConsumo(TipoConsumo.COMER_AQUI) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.tipoConsumo == TipoConsumo.COMER_AQUI) BurgerOrange else Color(0xFFF0F0F0),
                        contentColor = if (uiState.tipoConsumo == TipoConsumo.COMER_AQUI) Color.White else Color.DarkGray
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Dining, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Para comer aquí", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.setTipoConsumo(TipoConsumo.PARA_LLEVAR) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.tipoConsumo == TipoConsumo.PARA_LLEVAR) BurgerOrange else Color(0xFFF0F0F0),
                        contentColor = if (uiState.tipoConsumo == TipoConsumo.PARA_LLEVAR) Color.White else Color.DarkGray
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.TakeoutDining, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Para llevar", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Chips de Categorías
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categorias) { cat ->
                    val isSelected = cat == uiState.categoriaSeleccionada
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.seleccionarCategoria(cat) },
                        label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BurgerOrange,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Cuadrícula de Productos
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(productosFiltrados) { prod ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.abrirDialogoProducto(prod) },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = prod.nombre,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = prod.descripcion,
                                fontSize = 11.sp,
                                color = Color.Gray,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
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

        // --- COLUMNA DERECHA: CARRITO / COMANDA ACTUAL ---
        Card(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight()
                .padding(top = 16.dp, end = 16.dp, bottom = 16.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = BurgerOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Comanda en Caja", fontWeight = FontWeight.Black, fontSize = 17.sp)
                    }
                    if (uiState.carrito.isNotEmpty()) {
                        TextButton(onClick = { viewModel.limpiarCarrito() }) {
                            Text("Limpiar", color = Color.Red, fontSize = 12.sp)
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                // Lista de Items en el Carrito
                if (uiState.carrito.isEmpty()) {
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
                        itemsIndexed(uiState.carrito) { index, item ->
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
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        // Modificadores seleccionados
                                        for (mod in item.modificadores) {
                                            Text(
                                                text = "+ ${mod.nombre}" + if (mod.precioExtra > 0) " (${currencyFormat.format(mod.precioExtra)})" else "",
                                                fontSize = 12.sp,
                                                color = Color(0xFF555555)
                                            )
                                        }
                                        // Notas de preparación (RF08)
                                        if (item.notasEspecificas.isNotBlank()) {
                                            Text(
                                                text = "Nota: ${item.notasEspecificas}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFD32F2F)
                                            )
                                        }
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            text = currencyFormat.format(item.subtotal),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = BurgerOrange
                                        )
                                        IconButton(
                                            onClick = { viewModel.removerItemDelCarrito(index) },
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

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                // Resumen Total y Botón de Cobro
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total a Pagar:", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Text(
                        text = currencyFormat.format(viewModel.totalCarrito),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = BurgerOrange
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { mostrarModalCobro = true },
                    enabled = uiState.carrito.isNotEmpty() && !uiState.procesandoCobro,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KitchenGreen),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (uiState.procesandoCobro) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                    } else {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cobrar Comanda", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }

    // --- DIÁLOGO DE PERSONALIZACIÓN Y MODIFICADORES POR PRODUCTO (RF05, RF08) ---
    uiState.productoEnEdicion?.let { prod ->
        DialogoPersonalizarProducto(
            producto = prod,
            modificadoresDisponibles = modificadores.filter { it.nombre in prod.modificadoresDisponibles || prod.modificadoresDisponibles.isEmpty() },
            onConfirmar = { cant, mods, notas ->
                viewModel.agregarItemAlCarrito(prod, cant, mods, notas)
            },
            onDescartar = { viewModel.cerrarDialogoProducto() }
        )
    }

    // --- DIÁLOGO DE SELECCIÓN DE MÉTODO DE PAGO (RF13) ---
    if (mostrarModalCobro) {
        DialogoMetodoPago(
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
    total: Double,
    onSeleccionarMetodo: (MetodoPago) -> Unit,
    onCerrar: () -> Unit
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("es", "MX")) }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Seleccionar Método de Pago", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    text = "Total: ${currencyFormat.format(total)}",
                    color = BurgerOrange,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Efectivo
                Button(
                    onClick = { onSeleccionarMetodo(MetodoPago.EFECTIVO) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A)),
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
