package com.example.bitepos.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.bitepos.data.model.Orden
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {

    fun formatHora(timestamp: Long): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
    }

    fun formatFechaCorta(timestamp: Long): String {
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(timestamp))
    }

    fun formatFechaCompleta(timestamp: Long): String {
        return SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
    }

    fun getInicioDelDia(timestamp: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getFinDelDia(timestamp: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    fun formatTiempoTranscurrido(timestampInicio: Long, timestampActual: Long = System.currentTimeMillis()): String {
        val diffMs = (timestampActual - timestampInicio).coerceAtLeast(0)
        val segundos = (diffMs / 1000) % 60
        val minutos = diffMs / (1000 * 60)
        return String.format(Locale.US, "%02d:%02d", minutos, segundos)
    }

    fun minutosTranscurridos(timestampInicio: Long, timestampActual: Long = System.currentTimeMillis()): Long {
        val diffMs = (timestampActual - timestampInicio).coerceAtLeast(0)
        return diffMs / (1000 * 60)
    }
}

object TicketShareHelper {

    fun generarTextoTicket(orden: Orden, nombreNegocio: String): String {
        val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
        val sb = StringBuilder()

        sb.appendLine("================================")
        sb.appendLine("       ${nombreNegocio.uppercase()}")
        sb.appendLine("      TICKET DE VENTA DIGITAL   ")
        sb.appendLine("================================")
        sb.appendLine("Orden: ${orden.folioFormateado}")
        sb.appendLine("Modalidad: ${orden.tipoConsumo.label}")
        sb.appendLine("Fecha: ${DateUtils.formatFechaCompleta(orden.timestampCobro)}")
        sb.appendLine("Método de Pago: ${orden.metodoPago.label}")
        sb.appendLine("--------------------------------")
        sb.appendLine("PRODUCTOS:")

        for (item in orden.items) {
            val subtotalStr = currencyFormat.format(item.subtotal)
            sb.appendLine("${item.cantidad}x ${item.nombreProductoSnapshot} - $subtotalStr")
            for (mod in item.modificadores) {
                val modPrecio = if (mod.precioExtra > 0) " (+${currencyFormat.format(mod.precioExtra)})" else ""
                sb.appendLine("   + ${mod.nombre}$modPrecio")
            }
            if (item.notasEspecificas.isNotBlank()) {
                sb.appendLine("   * Nota: ${item.notasEspecificas}")
            }
        }

        sb.appendLine("--------------------------------")
        sb.appendLine("TOTAL: ${currencyFormat.format(orden.total)}")
        sb.appendLine("================================")
        sb.appendLine("¡Gracias por su preferencia!")
        sb.appendLine("bitePOS - Sistema Punto de Venta")

        return sb.toString()
    }

    fun compartirPorWhatsApp(context: Context, telefono: String, mensaje: String): Boolean {
        return try {
            val cleanPhone = telefono.replace(Regex("[^0-9]"), "")
            val url = if (cleanPhone.isNotBlank()) {
                "https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(mensaje)}"
            } else {
                "https://api.whatsapp.com/send?text=${Uri.encode(mensaje)}"
            }
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            // Intent genérico de compartir texto si WhatsApp directo falla
            compartirTextoGenerico(context, mensaje, "Compartir ticket vía WhatsApp")
        }
    }

    fun compartirPorEmail(context: Context, emailDestino: String, orden: Orden, mensaje: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(emailDestino))
                putExtra(Intent.EXTRA_SUBJECT, "Ticket de compra - Orden ${orden.folioFormateado}")
                putExtra(Intent.EXTRA_TEXT, mensaje)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            compartirTextoGenerico(context, mensaje, "Enviar ticket por Correo")
        }
    }

    private fun compartirTextoGenerico(context: Context, texto: String, titulo: String): Boolean {
        return try {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, texto)
                type = "text/plain"
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val shareIntent = Intent.createChooser(sendIntent, titulo).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(shareIntent)
            true
        } catch (e: Exception) {
            false
        }
    }
}
