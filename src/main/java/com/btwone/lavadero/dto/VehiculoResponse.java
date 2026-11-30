package com.btwone.lavadero.dto;

import com.btwone.lavadero.domain.TipoVehiculo;
import com.btwone.lavadero.domain.Vehiculo;

public record VehiculoResponse(Long id, String placa, TipoVehiculo tipo, String marca, Long clienteId) {

    public static VehiculoResponse desde(Vehiculo vehiculo) {
        return new VehiculoResponse(vehiculo.getId(), vehiculo.getPlaca(), vehiculo.getTipo(),
                vehiculo.getMarca(), vehiculo.getCliente().getId());
    }
}
