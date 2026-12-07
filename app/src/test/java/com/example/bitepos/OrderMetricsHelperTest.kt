package com.example.bitepos

import com.example.bitepos.data.model.EstadoOrden
import com.example.bitepos.data.model.MetodoPago
import com.example.bitepos.data.model.Orden
import com.example.bitepos.util.DateUtils
import com.example.bitepos.util.OrderMetricsHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class OrderMetricsHelperTest {

    private fun timestampAtHour(hour: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 15)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun formatDuracion_formatsMinutesAndSeconds() {
        assertEquals("00:00", DateUtils.formatDuracion(0L))
        assertEquals("04:30", DateUtils.formatDuracion(270_000L))
        assertEquals("05:00", DateUtils.formatDuracion(300_000L))
        assertEquals("12:05", DateUtils.formatDuracion(725_000L))
    }

    @Test
    fun calcularTiempoPromedioActualMs_combinesDeliveredAndActiveAndIgnoresCanceled() {
        val now = 1_000_000L
        val ordenes = listOf(
            // Entregada en 4 min (240_000 ms)
            Orden(
                id = "1",
                estado = EstadoOrden.ENTREGADA,
                timestampCobro = now - 500_000L,
                timestampEntrega = now - 260_000L
            ),
            // Activa desde hace 6 min (360_000 ms)
            Orden(
                id = "2",
                estado = EstadoOrden.ACTIVA,
                timestampCobro = now - 360_000L
            ),
            // Cancelada: debe ignorarse
            Orden(
                id = "3",
                estado = EstadoOrden.CANCELADA,
                timestampCobro = now - 900_000L
            ),
            // Entregada sin timestampEntrega (histórica antigua): debe ignorarse
            Orden(
                id = "4",
                estado = EstadoOrden.ENTREGADA,
                timestampCobro = now - 800_000L,
                timestampEntrega = null
            )
        )

        val promedio = OrderMetricsHelper.calcularTiempoPromedioActualMs(ordenes, now)
        assertEquals(300_000L, promedio)
    }

    @Test
    fun calcularTiempoPromedioActualMs_returnsNullWhenNoMeasurableOrders() {
        val ordenes = listOf(
            Orden(id = "1", estado = EstadoOrden.CANCELADA, timestampCobro = 1000L)
        )
        assertNull(OrderMetricsHelper.calcularTiempoPromedioActualMs(ordenes, 5000L))
    }

    @Test
    fun filtrarPorHora_filtersStandardAndWrapAroundRanges() {
        val ord9 = Orden(id = "9", timestampCobro = timestampAtHour(9))
        val ord14 = Orden(id = "14", timestampCobro = timestampAtHour(14))
        val ord22 = Orden(id = "22", timestampCobro = timestampAtHour(22))
        val ord1 = Orden(id = "1", timestampCobro = timestampAtHour(1))
        val todas = listOf(ord9, ord14, ord22, ord1)

        val sinFiltro = OrderMetricsHelper.filtrarPorHora(todas, null, null)
        assertEquals(4, sinFiltro.size)

        val tarde = OrderMetricsHelper.filtrarPorHora(todas, 12, 17)
        assertEquals(listOf("14"), tarde.map { it.id })

        val nocturno = OrderMetricsHelper.filtrarPorHora(todas, 22, 2)
        assertEquals(listOf("22", "1"), nocturno.map { it.id })
    }

    @Test
    fun construirReporte_computesAverageTimeAndMetaComplianceWithHourFilter() {
        val t13 = timestampAtHour(13)
        val t15 = timestampAtHour(15)
        val t20 = timestampAtHour(20)

        val ordenes = listOf(
            // En horario 12-17, entregada en 4 min (en meta)
            Orden(
                id = "1",
                estado = EstadoOrden.ENTREGADA,
                total = 100.0,
                metodoPago = MetodoPago.EFECTIVO,
                timestampCobro = t13,
                timestampEntrega = t13 + 240_000L
            ),
            // En horario 12-17, entregada en 6 min (fuera de meta)
            Orden(
                id = "2",
                estado = EstadoOrden.ENTREGADA,
                total = 200.0,
                metodoPago = MetodoPago.TARJETA,
                timestampCobro = t15,
                timestampEntrega = t15 + 360_000L
            ),
            // Fuera de horario 12-17
            Orden(
                id = "3",
                estado = EstadoOrden.ENTREGADA,
                total = 500.0,
                metodoPago = MetodoPago.EFECTIVO,
                timestampCobro = t20,
                timestampEntrega = t20 + 60_000L
            )
        )

        val reporte = OrderMetricsHelper.construirReporte(
            fechaInicio = 0L,
            fechaFin = Long.MAX_VALUE,
            horaInicio = 12,
            horaFin = 17,
            ordenesPeriodo = ordenes
        )

        assertEquals(300.0, reporte.totalVentas, 0.001)
        assertEquals(2, reporte.totalOrdenes)
        assertEquals(300_000L, reporte.tiempoPromedioMs)
        assertEquals(2, reporte.ordenesConTiempoCount)
        assertEquals(1, reporte.ordenesEnMetaCount)
    }
}
