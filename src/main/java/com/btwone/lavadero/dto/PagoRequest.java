package com.btwone.lavadero.dto;

import com.btwone.lavadero.domain.MetodoPago;
import jakarta.validation.constraints.NotNull;

public record PagoRequest(
        @NotNull(message = "El método de pago es obligatorio")
        MetodoPago metodoPago) {
}
