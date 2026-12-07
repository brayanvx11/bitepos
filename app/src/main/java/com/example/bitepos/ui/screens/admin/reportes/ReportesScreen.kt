package com.example.bitepos.ui.screens.admin.reportes

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bitepos.data.model.TipoConsumo
import com.example.bitepos.ui.components.FolioBadge
import com.example.bitepos.ui.theme.BurgerOrange
import com.example.bitepos.ui.theme.KitchenGreen
import com.example.bitepos.ui.theme.KitchenGreenLight
import com.example.bitepos.ui.theme.KitchenRed
import com.example.bitepos.ui.theme.KitchenRedLight
import com.example.bitepos.ui.theme.TextPrimary
import com.example.bitepos.util.DateUtils
import com.example.bitepos.util.OrderMetricsHelper
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportesScreen(
    viewModel: ReportesViewModel,
    modifier: Modifier = Modifier
) {
    val reporte by viewModel.reporte.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val error by viewModel.error.collectAsState()
    val filtro by viewModel.filtroSeleccionado.collectAsState()
    val rangoFechas by viewModel.rangoFechas.collectAsState()
    val busquedaOrden by viewModel.busquedaOrden.collectAsState()
    val filtroHoraTipo by viewModel.filtroHoraTipo.collectAsState()
    val horaInicio by viewModel.horaInicio.collectAsState()
    val horaFin by viewModel.horaFin.collectAsState()

    var mostrarDatePicker by remember { mutableStateOf(false) }
    var mostrarHoraDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.recargar()
    }

    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("es", "MX")) }

    if (mostrarDatePicker) {
        val dateRangePickerState = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val startUtc = dateRangePickerState.selectedStartDateMillis
                        val endUtc = dateRangePickerState.selectedEndDateMillis ?: startUtc
                        if (startUtc != null && endUtc != null) {
                            viewModel.cargarRangoPersonalizado(
                                utcMillisToLocalMillis(startUtc),
                                utcMillisToLocalMillis(endUtc)
                            )
                        }
                        mostrarDatePicker = false
                    },
                    enabled = dateRangePickerState.selectedStartDateMillis != null
                ) {
                    Text("Aplicar", color = BurgerOrange, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePicker = false }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                title = {
                    Text(
                        text = "Seleccionar rango de fechas",
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp),
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier.height(450.dp)
            )
        }
    }

    if (mostrarHoraDialog) {
        var tempHoraInicio by remember(horaInicio) { mutableIntStateOf(horaInicio ?: 9) }
        var tempHoraFin by remember(horaFin) { mutableIntStateOf(horaFin ?: 21) }
        AlertDialog(
            onDismissRequest = { mostrarHoraDialog = false },
            title = { Text("Filtrar por Rango de Horas", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Aplica este horario sobre el periodo de fechas seleccionado.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Hora inicio:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = { tempHoraInicio = (tempHoraInicio + 23) % 24 }) {
                                Text("-")
                            }
                            Text(
                                text = "%02d:00".format(tempHoraInicio),
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                            OutlinedButton(onClick = { tempHoraInicio = (tempHoraInicio + 1) % 24 }) {
                                Text("+")
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Hora fin:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = { tempHoraFin = (tempHoraFin + 23) % 24 }) {
                                Text("-")
                            }
                            Text(
                                text = "%02d:59".format(tempHoraFin),
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                            OutlinedButton(onClick = { tempHoraFin = (tempHoraFin + 1) % 24 }) {
                                Text("+")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.aplicarRangoHoraPersonalizado(tempHoraInicio, tempHoraFin)
                        mostrarHoraDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BurgerOrange)
                ) {
                    Text("Aplicar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarHoraDialog = false }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Título y Filtros de Fecha (RF21)
        Text(
            text = "Reportes de Ventas y Planeación",
            color = TextPrimary,
            fontWeight = FontWeight.Black,
            fontSize = 20.sp
        )
        Text(
            text = "Métricas financieras y rotación de insumos sin incluir órdenes canceladas",
            color = Color.Gray,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Selector de Periodo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val chipColors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = BurgerOrange,
                selectedLabelColor = Color.White,
                selectedLeadingIconColor = Color.White
            )

            FilterChip(
                selected = filtro == FiltroFechaTipo.HOY,
                onClick = { viewModel.cargarReporteHoy() },
                label = { Text("Hoy", fontWeight = FontWeight.Bold) },
                colors = chipColors
            )

            FilterChip(
                selected = filtro == FiltroFechaTipo.AYER,
                onClick = { viewModel.cargarAyer() },
                label = { Text("Ayer", fontWeight = FontWeight.Bold) },
                colors = chipColors
            )

            FilterChip(
                selected = filtro == FiltroFechaTipo.ULTIMOS_7_DIAS,
                onClick = { viewModel.cargarUltimos7Dias() },
                label = { Text("Últimos 7 Días", fontWeight = FontWeight.Bold) },
                colors = chipColors
            )

            FilterChip(
                selected = filtro == FiltroFechaTipo.ESTE_MES,
                onClick = { viewModel.cargarEsteMes() },
                label = { Text("Este Mes", fontWeight = FontWeight.Bold) },
                colors = chipColors
            )

            FilterChip(
                selected = filtro == FiltroFechaTipo.RANGO_PERSONALIZADO,
                onClick = { mostrarDatePicker = true },
                leadingIcon = {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = "Seleccionar fechas",
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text("Personalizado", fontWeight = FontWeight.Bold) },
                colors = chipColors
            )
        }

        // Selector de Horario (aplicable a todos los reportes)
        val chipHoraColors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF37474F),
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FiltroHoraTipo.entries.forEach { tipoHora ->
                val labelChip = if (tipoHora == FiltroHoraTipo.PERSONALIZADO &&
                    filtroHoraTipo == FiltroHoraTipo.PERSONALIZADO &&
                    horaInicio != null && horaFin != null
                ) {
                    "%02d:00 - %02d:59".format(horaInicio, horaFin)
                } else {
                    tipoHora.label
                }
                FilterChip(
                    selected = filtroHoraTipo == tipoHora,
                    onClick = {
                        if (tipoHora == FiltroHoraTipo.PERSONALIZADO) {
                            mostrarHoraDialog = true
                        } else {
                            viewModel.seleccionarFiltroHora(tipoHora)
                        }
                    },
                    leadingIcon = if (tipoHora == FiltroHoraTipo.PERSONALIZADO) {
                        {
                            Icon(
                                Icons.Default.Schedule,
                                contentDescription = "Filtrar por hora",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    label = { Text(labelChip, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    colors = chipHoraColors
                )
            }
        }

        // Indicador del rango de fechas y horario activo
        val inicioStr = DateUtils.formatFechaCorta(rangoFechas.first)
        val finStr = DateUtils.formatFechaCorta(rangoFechas.second)
        val textoPeriodo = if (inicioStr == finStr) "Periodo: $inicioStr" else "Periodo: $inicioStr - $finStr"
        val textoHorario = if (horaInicio != null && horaFin != null) {
            " • Horario: %02d:00 - %02d:59".format(horaInicio, horaFin)
        } else {
            " • Todo el día"
        }
        Text(
            text = textoPeriodo + textoHorario,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF555555),
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (cargando) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BurgerOrange)
            }
        } else if (error != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Error al cargar el reporte", fontWeight = FontWeight.Bold, color = KitchenRed)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(error ?: "", fontSize = 12.sp, color = Color(0xFFB71C1C))
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { viewModel.recargar() }) {
                        Text("Reintentar", color = BurgerOrange, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else if (reporte != null) {
            val rep = reporte!!

            // --- TARJETAS FINANCIERAS (RF17) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TarjetaMetrica(
                    titulo = "Ventas Totales",
                    valor = currencyFormat.format(rep.totalVentas),
                    subtitulo = "${rep.totalOrdenes} órdenes cobradas",
                    icono = Icons.Default.AttachMoney,
                    colorFondo = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f)
                )

                TarjetaMetrica(
                    titulo = "Efectivo",
                    valor = currencyFormat.format(rep.ventasEfectivo),
                    subtitulo = "Cobros en caja",
                    icono = Icons.Default.LocalAtm,
                    colorFondo = Color(0xFF1565C0),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TarjetaMetrica(
                    titulo = "Transferencia",
                    valor = currencyFormat.format(rep.ventasTransferencia),
                    subtitulo = "Pagos electrónicos",
                    icono = Icons.Default.PhoneAndroid,
                    colorFondo = Color(0xFF00838F),
                    modifier = Modifier.weight(1f)
                )

                TarjetaMetrica(
                    titulo = "Tarjeta",
                    valor = currencyFormat.format(rep.ventasTarjeta),
                    subtitulo = "Terminal / POS",
                    icono = Icons.Default.CreditCard,
                    colorFondo = Color(0xFF6A1B9A),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- TICKET PROMEDIO Y MODALIDAD DE CONSUMO ---
            val ticketPromedio = if (rep.totalOrdenes > 0) rep.totalVentas / rep.totalOrdenes else 0.0
            val ordenesComerAqui = rep.ordenesValidas.count { it.tipoConsumo == TipoConsumo.COMER_AQUI }
            val ordenesParaLlevar = rep.ordenesValidas.count { it.tipoConsumo == TipoConsumo.PARA_LLEVAR }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TarjetaMetrica(
                    titulo = "Ticket Promedio",
                    valor = currencyFormat.format(ticketPromedio),
                    subtitulo = "Por orden cobrada",
                    icono = Icons.Default.TrendingUp,
                    colorFondo = Color(0xFF455A64),
                    modifier = Modifier.weight(1f)
                )

                TarjetaMetrica(
                    titulo = "Modalidad",
                    valor = "$ordenesComerAqui / $ordenesParaLlevar",
                    subtitulo = "Aquí / Para llevar",
                    icono = Icons.Default.Restaurant,
                    colorFondo = Color(0xFFE65100),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- MÉTRICA DE TIEMPO PROMEDIO VS META (5 MINUTOS) ---
            val tiempoPromMs = rep.tiempoPromedioMs
            val enMeta = tiempoPromMs == null || tiempoPromMs <= OrderMetricsHelper.META_TIEMPO_ORDEN_MS
            val colorTiempoCard = when {
                tiempoPromMs == null -> Color(0xFF546E7A)
                enMeta -> KitchenGreen
                else -> KitchenRed
            }
            val subtituloTiempo = when {
                tiempoPromMs == null -> "Sin órdenes entregadas con registro de tiempo"
                else -> {
                    val pct = if (rep.ordenesConTiempoCount > 0) {
                        (rep.ordenesEnMetaCount * 100) / rep.ordenesConTiempoCount
                    } else 0
                    "Meta: 05:00 • ${rep.ordenesEnMetaCount}/${rep.ordenesConTiempoCount} en meta ($pct%)"
                }
            }
            TarjetaMetrica(
                titulo = "Tiempo Promedio de Órdenes vs Meta (05:00)",
                valor = tiempoPromMs?.let { DateUtils.formatDuracion(it) } ?: "--:--",
                subtitulo = subtituloTiempo,
                icono = Icons.Default.Schedule,
                colorFondo = colorTiempoCard,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            // --- ANÁLISIS DE ROTACIÓN: PRODUCTO MÁS Y MENOS VENDIDO (RF18) ---
            Text("Planeación de Insumos y Rotación", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Producto más vendido
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ThumbUp, contentDescription = null, tint = KitchenGreen)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Más Vendido", fontWeight = FontWeight.Bold, color = KitchenGreen, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        if (rep.productoMasVendido != null) {
                            Text(
                                text = rep.productoMasVendido.first,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color(0xFF1B5E20)
                            )
                            Text(
                                text = "${rep.productoMasVendido.second} unidades vendidas",
                                fontSize = 12.sp,
                                color = Color(0xFF2E7D32)
                            )
                        } else {
                            Text("Sin ventas en el periodo", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }

                // Producto menos vendido
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ThumbDown, contentDescription = null, tint = BurgerOrange)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Menos Vendido", fontWeight = FontWeight.Bold, color = BurgerOrange, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        if (rep.productoMenosVendido != null) {
                            Text(
                                text = rep.productoMenosVendido.first,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color(0xFFBF360C)
                            )
                            Text(
                                text = "${rep.productoMenosVendido.second} unidades vendidas",
                                fontSize = 12.sp,
                                color = Color(0xFFE65100)
                            )
                        } else {
                            Text("Sin ventas en el periodo", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // --- PROTECCIÓN ANTE CANCELACIONES Y AUDITORÍA (RF15, RF16) ---
            if (rep.ordenesCanceladas.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = KitchenRed)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${rep.ordenesCanceladas.size} orden(es) cancelada(s) en este periodo",
                                fontWeight = FontWeight.Bold,
                                color = KitchenRed,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Excluidas de las sumatorias de ventas y de los conteos de insumos para no alterar las finanzas.",
                                fontSize = 11.sp,
                                color = Color(0xFFB71C1C)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Lista de Órdenes Válidas del Periodo
            val ordenesFiltradas = remember(rep.ordenesValidas, busquedaOrden) {
                val query = busquedaOrden.trim().lowercase()
                if (query.isEmpty()) {
                    rep.ordenesValidas
                } else {
                    rep.ordenesValidas.filter { orden ->
                        orden.folioFormateado.lowercase().contains(query) ||
                            orden.metodoPago.label.lowercase().contains(query) ||
                            orden.tipoConsumo.label.lowercase().contains(query) ||
                            orden.items.any { it.nombreProductoSnapshot.lowercase().contains(query) }
                    }
                }
            }

            Text(
                text = "Detalle de Órdenes Válidas (${ordenesFiltradas.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (rep.ordenesValidas.isNotEmpty()) {
                OutlinedTextField(
                    value = busquedaOrden,
                    onValueChange = { viewModel.actualizarBusqueda(it) },
                    placeholder = { Text("Buscar por folio, producto o método de pago...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (busquedaOrden.isNotEmpty()) {
                            IconButton(onClick = { viewModel.actualizarBusqueda("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (ordenesFiltradas.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Text(
                        text = if (rep.ordenesValidas.isEmpty()) {
                            "No hay órdenes cobradas en este periodo."
                        } else {
                            "No se encontraron órdenes que coincidan con \"$busquedaOrden\"."
                        },
                        color = Color.Gray,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                ordenesFiltradas.forEach { orden ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FolioBadge(folio = orden.folioDiario, fontSize = 14)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = DateUtils.formatHora(orden.timestampCobro) + " - ${orden.tipoConsumo.label}",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "${orden.items.sumOf { it.cantidad }} productos (${orden.metodoPago.label})",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = currencyFormat.format(orden.total),
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = BurgerOrange
                            )
                            orden.duracionPreparacionMs?.let { durMs ->
                                val enMetaOrden = durMs <= OrderMetricsHelper.META_TIEMPO_ORDEN_MS
                                Text(
                                    text = "⏱ ${DateUtils.formatDuracion(durMs)}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (enMetaOrden) KitchenGreen else KitchenRed,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (enMetaOrden) KitchenGreenLight else KitchenRedLight)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

private fun utcMillisToLocalMillis(utcMillis: Long): Long {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = utcMillis
    }
    val localCal = Calendar.getInstance().apply {
        set(
            utcCal.get(Calendar.YEAR),
            utcCal.get(Calendar.MONTH),
            utcCal.get(Calendar.DAY_OF_MONTH),
            12, 0, 0
        )
        set(Calendar.MILLISECOND, 0)
    }
    return localCal.timeInMillis
}

@Composable
fun TarjetaMetrica(
    titulo: String,
    valor: String,
    subtitulo: String,
    icono: ImageVector,
    colorFondo: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colorFondo),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(titulo, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Icon(icono, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(valor, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitulo, color = Color.White.copy(alpha = 0.75f), fontSize = 10.sp)
        }
    }
}
