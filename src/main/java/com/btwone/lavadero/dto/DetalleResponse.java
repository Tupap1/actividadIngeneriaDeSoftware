package com.btwone.lavadero.dto;

import com.btwone.lavadero.domain.DetalleOrden;
import java.math.BigDecimal;

public record DetalleResponse(Long servicioId, String servicio, BigDecimal precioUnitario) {

    public static DetalleResponse desde(DetalleOrden detalle) {
        return new DetalleResponse(detalle.getServicio().getId(), detalle.getServicio().getNombre(),
                detalle.getPrecioUnitario());
    }
}
