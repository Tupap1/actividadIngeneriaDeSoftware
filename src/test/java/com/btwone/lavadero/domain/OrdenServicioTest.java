package com.btwone.lavadero.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.btwone.lavadero.exception.ReglaNegocioException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OrdenServicioTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 4, 10, 0);

    private Vehiculo vehiculo;
    private Servicio lavadoBasico;
    private Servicio brillado;

    @BeforeEach
    void preparar() {
        Cliente cliente = new Cliente("Ana Pérez", "3001234567", "ana@correo.com");
        vehiculo = new Vehiculo("ABC123", TipoVehiculo.CARRO, "Mazda", cliente);
        lavadoBasico = new Servicio("Lavado básico", new BigDecimal("25000"), 30);
        brillado = new Servicio("Brillado", new BigDecimal("15000"), 20);
    }

    private OrdenServicio ordenConDosServicios() {
        OrdenServicio orden = new OrdenServicio(vehiculo, AHORA);
        orden.agregarServicio(lavadoBasico);
        orden.agregarServicio(brillado);
        return orden;
    }

    @Test
    @DisplayName("El total es la suma de los precios de los servicios")
    void calculaElTotalSumandoLosServicios() {
        OrdenServicio orden = ordenConDosServicios();

        assertEquals(0, new BigDecimal("40000").compareTo(orden.getTotal()));
        assertEquals(2, orden.getDetalles().size());
    }

    @Test
    @DisplayName("Una orden nueva queda en estado PENDIENTE")
    void unaOrdenNuevaEstaPendiente() {
        OrdenServicio orden = new OrdenServicio(vehiculo, AHORA);

        assertEquals(EstadoOrden.PENDIENTE, orden.getEstado());
        assertNull(orden.getFechaPago());
    }

    @Test
    @DisplayName("Recorre el flujo completo hasta PAGADA")
    void recorreElFlujoCompletoHastaPagada() {
        OrdenServicio orden = ordenConDosServicios();

        orden.iniciar();
        assertEquals(EstadoOrden.EN_PROCESO, orden.getEstado());

        orden.terminar();
        assertEquals(EstadoOrden.TERMINADA, orden.getEstado());

        orden.pagar(MetodoPago.EFECTIVO, AHORA.plusHours(1));
        assertEquals(EstadoOrden.PAGADA, orden.getEstado());
        assertEquals(MetodoPago.EFECTIVO, orden.getMetodoPago());
        assertEquals(AHORA.plusHours(1), orden.getFechaPago());
    }

    @Test
    @DisplayName("No se puede pagar una orden que no está terminada")
    void noPermitePagarUnaOrdenSinTerminar() {
        OrdenServicio orden = ordenConDosServicios();
        orden.iniciar();

        assertThrows(ReglaNegocioException.class, () -> orden.pagar(MetodoPago.TARJETA, AHORA));
    }

    @Test
    @DisplayName("No se puede iniciar una orden sin servicios")
    void noPermiteIniciarUnaOrdenVacia() {
        OrdenServicio orden = new OrdenServicio(vehiculo, AHORA);

        assertThrows(ReglaNegocioException.class, orden::iniciar);
    }

    @Test
    @DisplayName("No se puede cancelar una orden ya pagada")
    void noPermiteCancelarUnaOrdenPagada() {
        OrdenServicio orden = ordenConDosServicios();
        orden.iniciar();
        orden.terminar();
        orden.pagar(MetodoPago.TRANSFERENCIA, AHORA);

        assertThrows(ReglaNegocioException.class, orden::cancelar);
    }

    @Test
    @DisplayName("No se pueden agregar servicios después de iniciar la orden")
    void noPermiteAgregarServiciosDespuesDeIniciar() {
        OrdenServicio orden = ordenConDosServicios();
        orden.iniciar();

        assertThrows(ReglaNegocioException.class, () -> orden.agregarServicio(brillado));
    }

    @Test
    @DisplayName("El precio de la línea no cambia si luego cambia el catálogo")
    void conservaElPrecioHistoricoDelServicio() {
        OrdenServicio orden = ordenConDosServicios();

        lavadoBasico.actualizar("Lavado básico", new BigDecimal("30000"), 30);

        assertEquals(0, new BigDecimal("25000")
                .compareTo(orden.getDetalles().get(0).getPrecioUnitario()));
    }
}
