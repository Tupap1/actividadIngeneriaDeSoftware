package com.btwone.lavadero.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.btwone.lavadero.domain.Cliente;
import com.btwone.lavadero.domain.TipoVehiculo;
import com.btwone.lavadero.domain.Vehiculo;
import com.btwone.lavadero.dto.VehiculoRequest;
import com.btwone.lavadero.dto.VehiculoResponse;
import com.btwone.lavadero.exception.RecursoNoEncontradoException;
import com.btwone.lavadero.exception.ReglaNegocioException;
import com.btwone.lavadero.repository.ClienteRepository;
import com.btwone.lavadero.repository.VehiculoRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VehiculoServiceTest {

    @Mock
    private VehiculoRepository vehiculoRepository;
    @Mock
    private ClienteRepository clienteRepository;

    private VehiculoService servicio;

    @BeforeEach
    void preparar() {
        servicio = new VehiculoService(vehiculoRepository, clienteRepository);
    }

    @Test
    @DisplayName("Guarda la placa en mayúsculas")
    void normalizaLaPlaca() {
        Cliente cliente = new Cliente("Ana Pérez", "3001234567", null);
        when(vehiculoRepository.existsByPlaca("ABC123")).thenReturn(false);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(vehiculoRepository.save(any(Vehiculo.class))).thenAnswer(inv -> inv.getArgument(0));

        VehiculoResponse respuesta = servicio.crear(
                new VehiculoRequest("abc123", TipoVehiculo.CARRO, "Mazda", 1L));

        assertEquals("ABC123", respuesta.placa());
    }

    @Test
    @DisplayName("Rechaza una placa repetida")
    void rechazaPlacaDuplicada() {
        when(vehiculoRepository.existsByPlaca("ABC123")).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> servicio.crear(new VehiculoRequest("ABC123", TipoVehiculo.CARRO, "Mazda", 1L)));
        verify(vehiculoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechaza un vehículo para un cliente que no existe")
    void rechazaClienteInexistente() {
        when(vehiculoRepository.existsByPlaca("XYZ98A")).thenReturn(false);
        when(clienteRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.crear(new VehiculoRequest("XYZ98A", TipoVehiculo.MOTO, "Yamaha", 5L)));
    }
}
