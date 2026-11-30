package com.btwone.lavadero.dto;

import com.btwone.lavadero.domain.Cliente;

public record ClienteResponse(Long id, String nombre, String telefono, String email) {

    public static ClienteResponse desde(Cliente cliente) {
        return new ClienteResponse(cliente.getId(), cliente.getNombre(),
                cliente.getTelefono(), cliente.getEmail());
    }
}
