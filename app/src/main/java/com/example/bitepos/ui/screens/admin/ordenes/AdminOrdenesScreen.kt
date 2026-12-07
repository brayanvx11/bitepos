package com.example.bitepos.ui.screens.admin.ordenes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bitepos.data.model.Orden
import com.example.bitepos.ui.components.FolioBadge
import com.example.bitepos.ui.components.TiempoPromedioMetaBox
import com.example.bitepos.ui.components.TimerBadge
import com.example.bitepos.ui.components.TipoConsumoBadge
import com.example.bitepos.ui.theme.KitchenGreen
import com.example.bitepos.ui.theme.KitchenRed
import com.example.bitepos.ui.theme.TextPrimary
import com.example.bitepos.util.DateUtils
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AdminOrdenesScreen(
    viewModel: AdminOrdenesViewModel,
    modifier: Modifier = Modifier
) {
    val ordenesActivas by viewModel.ordenesActivas.collectAsState()
    val ordenesDelDia by viewModel.ordenesDelDia.collectAsState()
    val ordenPorCancelar by viewModel.ordenPorCancelar.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("es", "MX")) }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
    ) {
        val isCompact = maxWidth < 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (isCompact) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column {
                        Text(
                            text = "Monitoreo y Entrega de Órdenes",
                            color = TextPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "${ordenesActivas.size} órdenes activas en preparación",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                    TiempoPromedioMetaBox(
                        ordenesDelDia = ordenesDelDia,
                        darkBackground = false,
                        compact = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Monitoreo y Entrega de Órdenes",
                            color = TextPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "${ordenesActivas.size} órdenes activas en preparación",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    TiempoPromedioMetaBox(
                        ordenesDelDia = ordenesDelDia,
                        darkBackground = false,
                        compact = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (ordenesActivas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay órdenes pendientes en este momento.",
                        color = Color.Gray,
                        fontSize = 15.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(ordenesActivas, key = { it.id }) { orden ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                // Header de la tarjeta: Folio, Tipo de Consumo, Temporizador
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        FolioBadge(folio = orden.folioDiario, fontSize = 18)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        TipoConsumoBadge(tipo = orden.tipoConsumo)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    TimerBadge(timestampCobro = orden.timestampCobro)
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                                // Lista de Ítems
                                for (item in orden.items) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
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
                                                    text = "  + ${mod.nombre}",
                                                    fontSize = 12.sp,
                                                    color = Color(0xFF666666)
                                                )
                                            }
                                            if (item.notasEspecificas.isNotBlank()) {
                                                Text(
                                                    text = "  Nota: ${item.notasEspecificas}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFD32F2F)
                                                )
                                            }
                                        }
                                        Text(
                                            text = currencyFormat.format(item.subtotal),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.DarkGray
                                        )
                                    }
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                                // Footer: Total, Método de pago, Botón Entregar (RF12) y Botón Cancelar (RF15)
                                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                    val isCompactCard = maxWidth < 460.dp
                                    if (isCompactCard) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Total: ${currencyFormat.format(orden.total)}", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                                Text("Pago: ${orden.metodoPago.label}", fontSize = 12.sp, color = Color.Gray)
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = { viewModel.prepararCancelacion(orden) },
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = KitchenRed),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Cancelar", fontSize = 13.sp, maxLines = 1)
                                                }

                                                Button(
                                                    onClick = { viewModel.marcarEntregada(orden.id) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = KitchenGreen, contentColor = Color.White),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.weight(1.3f)
                                                ) {
                                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Marcar Entregada", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                                }
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("Total: ${currencyFormat.format(orden.total)}", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                                Text("Pago: ${orden.metodoPago.label}", fontSize = 12.sp, color = Color.Gray)
                                            }

                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(
                                                    onClick = { viewModel.prepararCancelacion(orden) },
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = KitchenRed),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Cancelar", fontSize = 13.sp)
                                                }

                                                Button(
                                                    onClick = { viewModel.marcarEntregada(orden.id) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = KitchenGreen, contentColor = Color.White),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Marcar Entregada", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // Modal de confirmación de Cancelación con advertencia de tiempo (RF15)
    ordenPorCancelar?.let { orden ->
        DialogoCancelacionOrden(
            orden = orden,
            onConfirmar = { motivo -> viewModel.confirmarCancelacion(motivo) },
            onDescartar = { viewModel.descartarCancelacion() }
        )
    }
}

@Composable
fun DialogoCancelacionOrden(
    orden: Orden,
    onConfirmar: (String) -> Unit,
    onDescartar: () -> Unit
) {
    var motivo by remember { mutableStateOf("Cancelado por solicitud del cliente") }
    val minutosTranscurridos = remember(orden.timestampCobro) {
        DateUtils.minutosTranscurridos(orden.timestampCobro)
    }
    val riesgoCocina = minutosTranscurridos >= 3

    AlertDialog(
        onDismissRequest = onDescartar,
        icon = {
            Icon(Icons.Default.Warning, contentDescription = null, tint = KitchenRed, modifier = Modifier.size(36.dp))
        },
        title = {
            Text("¿Cancelar Orden #${orden.folioDiario}?", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (riesgoCocina) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "⚠️ ATENCIÓN OPERATIVA:",
                                fontWeight = FontWeight.Black,
                                color = KitchenRed,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Han transcurrido más de $minutosTranscurridos minutos. Por protocolo de salubridad e insumos, confirma verbalmente con cocina que aún NO han puesto la carne en la plancha antes de confirmar la cancelación.",
                                fontSize = 12.sp,
                                color = Color(0xFFB71C1C)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                } else {
                    Text(
                        text = "La orden se encuentra dentro de la ventana inicial ($minutosTranscurridos min transcurridos). Al cancelar, desaparecerá de la pantalla de cocina y no sumará a las ventas.",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = motivo,
                    onValueChange = { motivo = it },
                    label = { Text("Motivo de cancelación") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(motivo) },
                colors = ButtonDefaults.buttonColors(containerColor = KitchenRed)
            ) {
                Text("Confirmar Cancelación", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDescartar) {
                Text("Volver")
            }
        }
    )
}
