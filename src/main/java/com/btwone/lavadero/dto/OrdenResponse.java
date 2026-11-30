package com.btwone.lavadero.dto;

import com.btwone.lavadero.domain.EstadoOrden;
import com.btwone.lavadero.domain.MetodoPago;
import com.btwone.lavadero.domain.OrdenServicio;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrdenResponse(
        Long id,
        Long vehiculoId,
        String placa,
        EstadoOrden estado,
        MetodoPago metodoPago,
        BigDecimal total,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaPago,
        List<DetalleResponse> detalles) {

    public static OrdenResponse desde(OrdenServicio orden) {
        List<DetalleResponse> detalles = orden.getDetalles().stream()
                .map(DetalleResponse::desde)
                .toList();
        return new OrdenResponse(orden.getId(), orden.getVehiculo().getId(), orden.getVehiculo().getPlaca(),
                orden.getEstado(), orden.getMetodoPago(), orden.getTotal(), orden.getFechaCreacion(),
                orden.getFechaPago(), detalles);
    }
}
