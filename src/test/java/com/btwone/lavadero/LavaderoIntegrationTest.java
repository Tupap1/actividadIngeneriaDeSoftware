package com.btwone.lavadero;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Prueba de integración: levanta toda la aplicación con H2 en memoria y recorre el flujo
 * de negocio completo a través de los endpoints REST.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LavaderoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private long crear(String url, String json) throws Exception {
        String cuerpo = mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(cuerpo, "$.id");
        return id.longValue();
    }

    @Test
    @DisplayName("Flujo completo: cliente, vehículo, servicios, orden, pago y reporte del día")
    void flujoCompletoDeUnaVenta() throws Exception {
        long clienteId = crear("/api/v1/clientes",
                "{\"nombre\":\"Ana Pérez\",\"telefono\":\"3001234567\",\"email\":\"ana@correo.com\"}");
        long vehiculoId = crear("/api/v1/vehiculos",
                "{\"placa\":\"abc123\",\"tipo\":\"CARRO\",\"marca\":\"Mazda\",\"clienteId\":" + clienteId + "}");
        long lavadoId = crear("/api/v1/servicios",
                "{\"nombre\":\"Lavado básico\",\"precio\":25000,\"duracionMinutos\":30}");
        long brilladoId = crear("/api/v1/servicios",
                "{\"nombre\":\"Brillado\",\"precio\":15000,\"duracionMinutos\":20}");
        long ordenId = crear("/api/v1/ordenes",
                "{\"vehiculoId\":" + vehiculoId + ",\"servicioIds\":[" + lavadoId + "," + brilladoId + "]}");

        mockMvc.perform(patch("/api/v1/ordenes/" + ordenId + "/iniciar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_PROCESO"));
        mockMvc.perform(patch("/api/v1/ordenes/" + ordenId + "/terminar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("TERMINADA"));
        mockMvc.perform(patch("/api/v1/ordenes/" + ordenId + "/pagar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"metodoPago\":\"EFECTIVO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PAGADA"))
                .andExpect(jsonPath("$.total").value(40000.0));

        mockMvc.perform(get("/api/v1/ordenes/" + ordenId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.placa").value("ABC123"))
                .andExpect(jsonPath("$.detalles.length()").value(2));

        mockMvc.perform(get("/api/v1/reportes/ventas-diarias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ordenesPagadas").value(1))
                .andExpect(jsonPath("$.totalVentas").value(40000.0));

        mockMvc.perform(patch("/api/v1/ordenes/" + ordenId + "/pagar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"metodoPago\":\"EFECTIVO\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("No permite registrar dos vehículos con la misma placa")
    void rechazaPlacaRepetida() throws Exception {
        long clienteId = crear("/api/v1/clientes",
                "{\"nombre\":\"Luis Gómez\",\"telefono\":\"3109876543\"}");
        String vehiculo = "{\"placa\":\"XYZ98A\",\"tipo\":\"MOTO\",\"marca\":\"Yamaha\",\"clienteId\":"
                + clienteId + "}";
        crear("/api/v1/vehiculos", vehiculo);

        mockMvc.perform(post("/api/v1/vehiculos").contentType(MediaType.APPLICATION_JSON).content(vehiculo))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("No permite vender un servicio desactivado")
    void rechazaServicioDesactivado() throws Exception {
        long clienteId = crear("/api/v1/clientes",
                "{\"nombre\":\"Marta Ruiz\",\"telefono\":\"3201112233\"}");
        long vehiculoId = crear("/api/v1/vehiculos",
                "{\"placa\":\"DEF456\",\"tipo\":\"CAMIONETA\",\"marca\":\"Toyota\",\"clienteId\":" + clienteId + "}");
        long servicioId = crear("/api/v1/servicios",
                "{\"nombre\":\"Lavado de motor\",\"precio\":30000,\"duracionMinutos\":40}");

        mockMvc.perform(patch("/api/v1/servicios/" + servicioId + "/desactivar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));

        mockMvc.perform(post("/api/v1/ordenes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehiculoId\":" + vehiculoId + ",\"servicioIds\":[" + servicioId + "]}"))
                .andExpect(status().isConflict());
    }
}
