package com.example.bitepos.ui.screens.cocinero

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bitepos.data.model.Orden
import com.example.bitepos.data.model.TipoConsumo
import com.example.bitepos.ui.components.TiempoPromedioMetaBox
import com.example.bitepos.ui.components.TimerBadge
import com.example.bitepos.ui.theme.BurgerOrange
import com.example.bitepos.ui.theme.CharcoalDark

@Composable
fun KdsScreen(
    viewModel: KdsViewModel,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ordenes by viewModel.ordenesCocina.collectAsState()
    val ordenesDelDia by viewModel.ordenesDelDia.collectAsState()

    // RFN02: Modo Kiosco / Keep Screen On vía View nativa de Compose (100% seguro)
    val currentView = LocalView.current
    DisposableEffect(Unit) {
        currentView.keepScreenOn = true
        onDispose {
            currentView.keepScreenOn = false
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalDark)
    ) {
        val isCompact = maxWidth < 600.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Barra Superior de Cocina (Alto contraste)
            if (isCompact) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF121214))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BurgerOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "COCINA (KDS)",
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = viewModel.nombreNegocio,
                                    color = Color.LightGray,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(onClick = onCerrarSesion) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Salir", tint = Color.LightGray)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (ordenes.isNotEmpty()) BurgerOrange else Color(0xFF2E7D32))
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${ordenes.size} ACTIVAS",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TiempoPromedioMetaBox(
                            ordenesDelDia = ordenesDelDia,
                            darkBackground = true,
                            compact = true,
                            modifier = Modifier.weight(1.25f)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF121214))
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(BurgerOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "PANTALLA DE COCINA (KDS)",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "${viewModel.nombreNegocio} • Vista de Solo Lectura (Higiene)",
                                color = Color.LightGray,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TiempoPromedioMetaBox(
                            ordenesDelDia = ordenesDelDia,
                            darkBackground = true,
                            compact = false
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (ordenes.isNotEmpty()) BurgerOrange else Color(0xFF2E7D32))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${ordenes.size} ÓRDENES ACTIVAS",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        IconButton(onClick = onCerrarSesion) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Salir", tint = Color.LightGray)
                        }
                    }
                }
            }

            // Área de contenido con restricción de peso dentro de la Columna
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (ordenes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "¡COCINA AL DÍA!",
                                color = Color(0xFF81C784),
                                fontSize = if (isCompact) 26.sp else 32.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No hay órdenes pendientes por preparar.",
                                color = Color.Gray,
                                fontSize = if (isCompact) 15.sp else 18.sp
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (isCompact) 12.dp else 16.dp)
                    ) {
                        items(
                            items = ordenes,
                            key = { if (it.id.isNotBlank()) it.id else "${it.folioDiario}_${it.timestampCobro}" }
                        ) { orden ->
                            TarjetaKdsOrden(orden = orden)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaKdsOrden(orden: Orden) {
    val isParaLlevar = orden.tipoConsumo == TipoConsumo.PARA_LLEVAR

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 2.dp,
            color = if (isParaLlevar) Color(0xFFFFB74D) else Color(0xFF64B5F6)
        ),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF232328)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Encabezado de la Tarjeta de Cocina: Folio Consecutivo Legible (#001) y Temporizador
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Folio Grande legible a > 1.5m (RF10)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF33333D))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = orden.folioFormateado,
                        color = Color(0xFFFFD54F),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Temporizador dinámico en tiempo real (RF11)
                TimerBadge(
                    timestampCobro = orden.timestampCobro,
                    largeFormat = true
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Modalidad de Consumo destacada (RF07)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isParaLlevar) Color(0xFFE65100) else Color(0xFF0D47A1))
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = orden.tipoConsumo.label.uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp
                )
            }

            HorizontalDivider(
                color = Color(0xFF3A3A42),
                modifier = Modifier.padding(vertical = 10.dp)
            )

            // Lista de Productos y Notas de Preparación (RF08)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (item in orden.items) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF2C2C33))
                            .padding(10.dp)
                    ) {
                        // Cantidad y Nombre en texto grande
                        Text(
                            text = "${item.cantidad}x ${item.nombreProductoSnapshot.uppercase()}",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )

                        // Modificadores
                        for (mod in item.modificadores) {
                            Text(
                                text = "  • ${mod.nombre}",
                                color = Color(0xFFFFCC80),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Notas de preparación destacadas (ej. "sin cebolla") (RF08)
                        if (item.notasEspecificas.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFD32F2F))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "⚠️ NOTA: ${item.notasEspecificas.uppercase()}",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
