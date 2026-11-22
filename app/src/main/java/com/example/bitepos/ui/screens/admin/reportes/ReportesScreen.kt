package com.example.bitepos.ui.screens.admin.reportes

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bitepos.ui.components.FolioBadge
import com.example.bitepos.ui.theme.BurgerOrange
import com.example.bitepos.ui.theme.KitchenGreen
import com.example.bitepos.ui.theme.KitchenRed
import com.example.bitepos.util.DateUtils
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ReportesScreen(
    viewModel: ReportesViewModel,
    modifier: Modifier = Modifier
) {
    val reporte by viewModel.reporte.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val filtro by viewModel.filtroSeleccionado.collectAsState()

    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("es", "MX")) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Título y Filtros de Fecha (RF16)
        Text(
            text = "Reportes de Ventas y Planeación",
            fontWeight = FontWeight.Black,
            fontSize = 20.sp
        )
        Text(
            text = "Métricas financieras y rotación de insumos sin incluir órdenes canceladas",
            color = Color.Gray,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Selector de Periodo
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = filtro == FiltroFechaTipo.HOY,
                onClick = { viewModel.cargarReporteHoy() },
                label = { Text("Hoy", fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BurgerOrange,
                    selectedLabelColor = Color.White
                )
            )

            FilterChip(
                selected = filtro == FiltroFechaTipo.ULTIMOS_7_DIAS,
                onClick = { viewModel.cargarUltimos7Dias() },
                label = { Text("Últimos 7 Días", fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BurgerOrange,
                    selectedLabelColor = Color.White
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (cargando) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BurgerOrange)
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

            Spacer(modifier = Modifier.height(18.dp))

            // --- ANÁLISIS DE ROTACIÓN: PRODUCTO MÁS Y MENOS VENDIDO (RF18) ---
            Text("Planeación de Insumos y Rotación", fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
            Text("Detalle de Órdenes Válidas (${rep.ordenesValidas.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))

            rep.ordenesValidas.forEach { orden ->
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

                        Text(
                            text = currencyFormat.format(orden.total),
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = BurgerOrange
                        )
                    }
                }
            }
        }
    }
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
