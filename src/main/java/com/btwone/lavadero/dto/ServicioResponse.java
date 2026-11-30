package com.btwone.lavadero.dto;

import com.btwone.lavadero.domain.Servicio;
import java.math.BigDecimal;

public record ServicioResponse(Long id, String nombre, BigDecimal precio, int duracionMinutos, boolean activo) {

    public static ServicioResponse desde(Servicio servicio) {
        return new ServicioResponse(servicio.getId(), servicio.getNombre(), servicio.getPrecio(),
                servicio.getDuracionMinutos(), servicio.isActivo());
    }
}
