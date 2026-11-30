package com.btwone.lavadero.dto;

import com.btwone.lavadero.domain.TipoVehiculo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VehiculoRequest(
        @NotBlank(message = "La placa es obligatoria")
        @Pattern(regexp = "^[A-Za-z]{3}[0-9]{2}[0-9A-Za-z]$",
                message = "La placa debe tener el formato ABC123 (carro) o ABC12D (moto)")
        String placa,

        @NotNull(message = "El tipo de vehículo es obligatorio")
        TipoVehiculo tipo,

        @Size(max = 60, message = "La marca no puede superar 60 caracteres")
        String marca,

        @NotNull(message = "El cliente es obligatorio")
        Long clienteId) {
}
