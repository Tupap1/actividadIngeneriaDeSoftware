package com.btwone.lavadero.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.btwone.lavadero.domain.Cliente;
import com.btwone.lavadero.domain.EstadoOrden;
import com.btwone.lavadero.domain.MetodoPago;
import com.btwone.lavadero.domain.OrdenServicio;
import com.btwone.lavadero.domain.Servicio;
import com.btwone.lavadero.domain.TipoVehiculo;
import com.btwone.lavadero.domain.Vehiculo;
import com.btwone.lavadero.dto.OrdenRequest;
import com.btwone.lavadero.dto.OrdenResponse;
import com.btwone.lavadero.exception.RecursoNoEncontradoException;
import com.btwone.lavadero.exception.ReglaNegocioException;
import com.btwone.lavadero.repository.OrdenServicioRepository;
import com.btwone.lavadero.repository.ServicioRepository;
import com.btwone.lavadero.repository.VehiculoRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrdenServicioServiceTest {

    private static final Clock RELOJ_FIJO =
            Clock.fixed(Instant.parse("2026-12-04T15:00:00Z"), ZoneId.of("America/Bogota"));
    private static final LocalDateTime AHORA = LocalDateTime.now(RELOJ_FIJO);

    @Mock
    private OrdenServicioRepository ordenRepository;
    @Mock
    private VehiculoRepository vehiculoRepository;
    @Mock
    private ServicioRepository servicioRepository;

    private OrdenServicioService servicio;
    private Vehiculo vehiculo;
    private Servicio lavado;
    private Servicio brillado;

    @BeforeEach
    void preparar() {
        servicio = new OrdenServicioService(ordenRepository, vehiculoRepository, servicioRepository, RELOJ_FIJO);
        Cliente cliente = new Cliente("Ana Pérez", "3001234567", null);
        vehiculo = new Vehiculo("ABC123", TipoVehiculo.CARRO, "Mazda", cliente);
        lavado = new Servicio("Lavado básico", new BigDecimal("25000"), 30);
        brillado = new Servicio("Brillado", new BigDecimal("15000"), 20);
    }

    @Test
    @DisplayName("Crea una orden con el total correcto y la hora del reloj inyectado")
    void creaUnaOrdenConServiciosValidos() {
        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculo));
        when(servicioRepository.findAllById(anyIterable())).thenReturn(List.of(lavado, brillado));
        when(ordenRepository.save(any(OrdenServicio.class))).thenAnswer(inv -> inv.getArgument(0));

        OrdenResponse respuesta = servicio.crear(new OrdenRequest(1L, List.of(10L, 11L)));

        assertEquals(EstadoOrden.PENDIENTE, respuesta.estado());
        assertEquals(0, new BigDecimal("40000").compareTo(respuesta.total()));
        assertEquals(AHORA, respuesta.fechaCreacion());
        assertEquals(2, respuesta.detalles().size());
    }

    @Test
    @DisplayName("Rechaza una orden para un vehículo que no existe")
    void rechazaUnVehiculoInexistente() {
        when(vehiculoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.crear(new OrdenRequest(99L, List.of(10L))));
        verify(ordenRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechaza una orden con un servicio que no existe")
    void rechazaUnServicioInexistente() {
        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculo));
        when(servicioRepository.findAllById(anyIterable())).thenReturn(List.of(lavado));

        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.crear(new OrdenRequest(1L, List.of(10L, 11L))));
        verify(ordenRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechaza una orden con un servicio desactivado")
    void rechazaUnServicioDesactivado() {
        brillado.desactivar();
        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculo));
        when(servicioRepository.findAllById(anyIterable())).thenReturn(List.of(lavado, brillado));

        assertThrows(ReglaNegocioException.class,
                () -> servicio.crear(new OrdenRequest(1L, List.of(10L, 11L))));
        verify(ordenRepository, never()).save(any());
    }

    @Test
    @DisplayName("Al pagar registra el método y la fecha del reloj inyectado")
    void pagarRegistraMetodoYFecha() {
        OrdenServicio orden = new OrdenServicio(vehiculo, AHORA);
        orden.agregarServicio(lavado);
        orden.iniciar();
        orden.terminar();
        when(ordenRepository.findById(5L)).thenReturn(Optional.of(orden));
        when(ordenRepository.save(orden)).thenReturn(orden);

        OrdenResponse respuesta = servicio.pagar(5L, MetodoPago.EFECTIVO);

        assertEquals(EstadoOrden.PAGADA, respuesta.estado());
        assertEquals(MetodoPago.EFECTIVO, respuesta.metodoPago());
        assertEquals(AHORA, respuesta.fechaPago());
    }

    @Test
    @DisplayName("No guarda nada si se intenta pagar una orden pendiente")
    void noPagaUnaOrdenPendiente() {
        OrdenServicio orden = new OrdenServicio(vehiculo, AHORA);
        orden.agregarServicio(lavado);
        when(ordenRepository.findById(5L)).thenReturn(Optional.of(orden));

        assertThrows(ReglaNegocioException.class, () -> servicio.pagar(5L, MetodoPago.TARJETA));
        verify(ordenRepository, never()).save(any());
    }

    @Test
    @DisplayName("Falla con 404 lógico si la orden no existe")
    void fallaSiLaOrdenNoExiste() {
        when(ordenRepository.findById(77L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.obtener(77L));
    }
}
