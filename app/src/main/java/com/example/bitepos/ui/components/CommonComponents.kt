package com.example.bitepos.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Dining
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TakeoutDining
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bitepos.data.model.EstadoOrden
import com.example.bitepos.data.model.Orden
import com.example.bitepos.data.model.TipoConsumo
import com.example.bitepos.ui.theme.BurgerOrange
import com.example.bitepos.ui.theme.KitchenGreen
import com.example.bitepos.ui.theme.KitchenGreenLight
import com.example.bitepos.ui.theme.KitchenRed
import com.example.bitepos.ui.theme.KitchenRedLight
import com.example.bitepos.ui.theme.KitchenYellow
import com.example.bitepos.ui.theme.KitchenYellowLight
import com.example.bitepos.util.DateUtils
import com.example.bitepos.util.OrderMetricsHelper
import kotlinx.coroutines.delay

@Composable
fun OfflineBanner(
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !isOnline,
        enter = expandVertically(),
        exit = shrinkVertically(),
        modifier = modifier
    ) {
        Surface(
            color = Color(0xFFD32F2F),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CloudOff,
                    contentDescription = "Sin conexión",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sin conexión — sincronización pausada",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun FolioBadge(
    folio: Int,
    fontSize: Int = 18,
    modifier: Modifier = Modifier
) {
    val text = "#%03d".format(folio)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(BurgerOrange.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = BurgerOrange,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun TipoConsumoBadge(
    tipo: TipoConsumo,
    modifier: Modifier = Modifier
) {
    val isComerAqui = tipo == TipoConsumo.COMER_AQUI
    val bgColor = if (isComerAqui) Color(0xFFE3F2FD) else Color(0xFFFFF3E0)
    val contentColor = if (isComerAqui) Color(0xFF1565C0) else Color(0xFFE65100)
    val icon = if (isComerAqui) Icons.Default.Dining else Icons.Default.TakeoutDining

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = tipo.label,
            color = contentColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TimerBadge(
    timestampCobro: Long,
    largeFormat: Boolean = false,
    modifier: Modifier = Modifier
) {
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L) // Actualización en tiempo real segundo a segundo
            currentTime = System.currentTimeMillis()
        }
    }

    val minutos = remember(currentTime, timestampCobro) {
        DateUtils.minutosTranscurridos(timestampCobro, currentTime)
    }
    val tiempoTexto = remember(currentTime, timestampCobro) {
        DateUtils.formatTiempoTranscurrido(timestampCobro, currentTime)
    }

    // Código de colores por tiempo transcurrido (Verde < 8m, Amarillo 8-14m, Rojo >= 15m)
    val (bgColor, contentColor) = when {
        minutos < 8 -> KitchenGreenLight to KitchenGreen
        minutos < 15 -> KitchenYellowLight to KitchenYellow
        else -> KitchenRedLight to KitchenRed
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(
                horizontal = if (largeFormat) 12.dp else 8.dp,
                vertical = if (largeFormat) 6.dp else 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(if (largeFormat) 20.dp else 14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = tiempoTexto,
            color = contentColor,
            fontSize = if (largeFormat) 20.sp else 13.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun TiempoPromedioMetaBox(
    ordenesDelDia: List<Orden>,
    darkBackground: Boolean = false,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val hayActivas = remember(ordenesDelDia) {
        ordenesDelDia.any { it.estado == EstadoOrden.ACTIVA }
    }
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(hayActivas) {
        currentTime = System.currentTimeMillis()
        while (hayActivas) {
            delay(1000L)
            currentTime = System.currentTimeMillis()
        }
    }

    val promedioMs = remember(ordenesDelDia, currentTime) {
        OrderMetricsHelper.calcularTiempoPromedioActualMs(ordenesDelDia, currentTime)
    }

    val enMeta = promedioMs == null || promedioMs <= OrderMetricsHelper.META_TIEMPO_ORDEN_MS
    val promedioTexto = promedioMs?.let { DateUtils.formatDuracion(it) } ?: "--:--"

    val (bgColor, borderColor, accentColor, labelColor) = when {
        darkBackground && promedioMs == null -> listOf(
            Color(0xFF232328),
            Color(0xFF3A3A42),
            Color.LightGray,
            Color(0xFFB0B0B8)
        )
        darkBackground && enMeta -> listOf(
            Color(0xFF1B3B24),
            KitchenGreen,
            Color(0xFF81C784),
            Color(0xFFC8E6C9)
        )
        darkBackground -> listOf(
            Color(0xFF421C1C),
            KitchenRed,
            Color(0xFFEF9A9A),
            Color(0xFFFFCDD2)
        )
        promedioMs == null -> listOf(
            Color(0xFFF3F4F6),
            Color(0xFFE0E0E0),
            Color(0xFF616161),
            Color(0xFF757575)
        )
        enMeta -> listOf(
            KitchenGreenLight,
            KitchenGreen.copy(alpha = 0.5f),
            KitchenGreen,
            Color(0xFF2E7D32)
        )
        else -> listOf(
            KitchenRedLight,
            KitchenRed.copy(alpha = 0.5f),
            KitchenRed,
            Color(0xFFC62828)
        )
    }

    val estadoTexto = when {
        promedioMs == null -> "Sin datos"
        enMeta -> "En meta"
        else -> "Sobre meta"
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(8.dp))
            .padding(
                horizontal = if (compact) 10.dp else 12.dp,
                vertical = if (compact) 6.dp else 7.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(if (compact) 15.dp else 17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "Prom: $promedioTexto",
                    color = accentColor,
                    fontSize = if (compact) 12.sp else 13.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Meta: 05:00 • $estadoTexto",
                    color = labelColor,
                    fontSize = if (compact) 10.sp else 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
