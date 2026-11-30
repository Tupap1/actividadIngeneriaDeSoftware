package com.btwone.lavadero.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record OrdenRequest(
        @NotNull(message = "El vehículo es obligatorio")
        Long vehiculoId,

        @NotEmpty(message = "La orden debe tener al menos un servicio")
        List<@NotNull(message = "Los identificadores de servicio no pueden ser nulos") Long> servicioIds) {
}
