package com.btwone.lavadero.service;

import com.btwone.lavadero.domain.EstadoOrden;
import com.btwone.lavadero.dto.ReporteDiarioResponse;
import com.btwone.lavadero.repository.OrdenServicioRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReporteService {

    private final OrdenServicioRepository ordenRepository;
    private final Clock clock;

    public ReporteService(OrdenServicioRepository ordenRepository, Clock clock) {
        this.ordenRepository = ordenRepository;
        this.clock = clock;
    }

    /**
     * Resume las órdenes pagadas en un día. Si no se indica fecha, usa el día actual.
     */
    @Transactional(readOnly = true)
    public ReporteDiarioResponse ventasDelDia(LocalDate fecha) {
        LocalDate dia = fecha != null ? fecha : LocalDate.now(clock);
        LocalDateTime desde = dia.atStartOfDay();
        LocalDateTime hasta = dia.plusDays(1).atStartOfDay();

        long cantidad = ordenRepository.contarPorEstadoYFechaPago(EstadoOrden.PAGADA, desde, hasta);
        BigDecimal suma = ordenRepository.sumarTotalPorEstadoYFechaPago(EstadoOrden.PAGADA, desde, hasta);
        return new ReporteDiarioResponse(dia, cantidad, suma != null ? suma : BigDecimal.ZERO);
    }
}
