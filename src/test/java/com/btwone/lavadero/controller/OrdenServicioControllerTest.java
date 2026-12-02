package com.btwone.lavadero.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.btwone.lavadero.domain.EstadoOrden;
import com.btwone.lavadero.domain.MetodoPago;
import com.btwone.lavadero.dto.OrdenRequest;
import com.btwone.lavadero.dto.OrdenResponse;
import com.btwone.lavadero.exception.RecursoNoEncontradoException;
import com.btwone.lavadero.exception.ReglaNegocioException;
import com.btwone.lavadero.service.OrdenServicioService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrdenServicioController.class)
class OrdenServicioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrdenServicioService ordenService;

    private OrdenResponse ordenPendiente() {
        return new OrdenResponse(7L, 1L, "ABC123", EstadoOrden.PENDIENTE, null,
                new BigDecimal("40000"), LocalDateTime.of(2026, 12, 4, 10, 0), null, List.of());
    }

    @Test
    @DisplayName("POST /ordenes devuelve 201 con la cabecera Location")
    void crearDevuelve201() throws Exception {
        when(ordenService.crear(any(OrdenRequest.class))).thenReturn(ordenPendiente());

        mockMvc.perform(post("/api/v1/ordenes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehiculoId\":1,\"servicioIds\":[10,11]}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/ordenes/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
    }

    @Test
    @DisplayName("POST /ordenes sin servicios devuelve 400 con el detalle del campo")
    void rechazaOrdenSinServicios() throws Exception {
        mockMvc.perform(post("/api/v1/ordenes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehiculoId\":1,\"servicioIds\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.servicioIds").exists());
    }

    @Test
    @DisplayName("PATCH /pagar con una regla de negocio incumplida devuelve 409")
    void pagarOrdenNoTerminadaDevuelve409() throws Exception {
        when(ordenService.pagar(eq(7L), eq(MetodoPago.EFECTIVO)))
                .thenThrow(new ReglaNegocioException("No se puede pagar una orden en estado PENDIENTE"));

        mockMvc.perform(patch("/api/v1/ordenes/7/pagar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"metodoPago\":\"EFECTIVO\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Regla de negocio incumplida"));
    }

    @Test
    @DisplayName("PATCH /pagar con un método de pago desconocido devuelve 400")
    void rechazaMetodoDePagoInvalido() throws Exception {
        mockMvc.perform(patch("/api/v1/ordenes/7/pagar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"metodoPago\":\"BITCOIN\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /ordenes/{id} de una orden inexistente devuelve 404")
    void ordenInexistenteDevuelve404() throws Exception {
        when(ordenService.obtener(99L)).thenThrow(new RecursoNoEncontradoException("La orden 99 no existe"));

        mockMvc.perform(get("/api/v1/ordenes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("La orden 99 no existe"));
    }
}
