package com.btwone.lavadero.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.btwone.lavadero.domain.EstadoOrden;
import com.btwone.lavadero.dto.ReporteDiarioResponse;
import com.btwone.lavadero.repository.OrdenServicioRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    private static final Clock RELOJ_FIJO =
            Clock.fixed(Instant.parse("2026-12-04T15:00:00Z"), ZoneId.of("America/Bogota"));

    @Mock
    private OrdenServicioRepository ordenRepository;

    private ReporteService servicio;

    @BeforeEach
    void preparar() {
        servicio = new ReporteService(ordenRepository, RELOJ_FIJO);
    }

    @Test
    @DisplayName("Resume cantidad y total de las órdenes pagadas del día pedido")
    void resumeLasVentasDeUnDia() {
        LocalDate dia = LocalDate.of(2026, 12, 3);
        when(ordenRepository.contarPorEstadoYFechaPago(EstadoOrden.PAGADA,
                dia.atStartOfDay(), dia.plusDays(1).atStartOfDay())).thenReturn(3L);
        when(ordenRepository.sumarTotalPorEstadoYFechaPago(EstadoOrden.PAGADA,
                dia.atStartOfDay(), dia.plusDays(1).atStartOfDay())).thenReturn(new BigDecimal("120000"));

        ReporteDiarioResponse reporte = servicio.ventasDelDia(dia);

        assertEquals(dia, reporte.fecha());
        assertEquals(3L, reporte.ordenesPagadas());
        assertEquals(0, new BigDecimal("120000").compareTo(reporte.totalVentas()));
    }

    @Test
    @DisplayName("Si no se indica fecha usa el día del reloj y devuelve cero cuando no hay ventas")
    void usaElDiaActualYDevuelveCeroSinVentas() {
        LocalDate hoy = LocalDate.of(2026, 12, 4);
        when(ordenRepository.contarPorEstadoYFechaPago(EstadoOrden.PAGADA,
                hoy.atStartOfDay(), hoy.plusDays(1).atStartOfDay())).thenReturn(0L);
        when(ordenRepository.sumarTotalPorEstadoYFechaPago(EstadoOrden.PAGADA,
                hoy.atStartOfDay(), hoy.plusDays(1).atStartOfDay())).thenReturn(null);

        ReporteDiarioResponse reporte = servicio.ventasDelDia(null);

        assertEquals(hoy, reporte.fecha());
        assertEquals(0L, reporte.ordenesPagadas());
        assertEquals(0, BigDecimal.ZERO.compareTo(reporte.totalVentas()));
    }
}
