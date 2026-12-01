package com.btwone.lavadero.controller;

import com.btwone.lavadero.domain.EstadoOrden;
import com.btwone.lavadero.dto.OrdenRequest;
import com.btwone.lavadero.dto.OrdenResponse;
import com.btwone.lavadero.dto.PagoRequest;
import com.btwone.lavadero.service.OrdenServicioService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ordenes")
public class OrdenServicioController {

    private final OrdenServicioService ordenService;

    public OrdenServicioController(OrdenServicioService ordenService) {
        this.ordenService = ordenService;
    }

    @PostMapping
    public ResponseEntity<OrdenResponse> crear(@Valid @RequestBody OrdenRequest request) {
        OrdenResponse creada = ordenService.crear(request);
        return ResponseEntity.created(URI.create("/api/v1/ordenes/" + creada.id())).body(creada);
    }

    @GetMapping
    public List<OrdenResponse> listar(@RequestParam(required = false) EstadoOrden estado) {
        return ordenService.listar(estado);
    }

    @GetMapping("/{id}")
    public OrdenResponse obtener(@PathVariable Long id) {
        return ordenService.obtener(id);
    }

    @PatchMapping("/{id}/iniciar")
    public OrdenResponse iniciar(@PathVariable Long id) {
        return ordenService.iniciar(id);
    }

    @PatchMapping("/{id}/terminar")
    public OrdenResponse terminar(@PathVariable Long id) {
        return ordenService.terminar(id);
    }

    @PatchMapping("/{id}/pagar")
    public OrdenResponse pagar(@PathVariable Long id, @Valid @RequestBody PagoRequest request) {
        return ordenService.pagar(id, request.metodoPago());
    }

    @PatchMapping("/{id}/cancelar")
    public OrdenResponse cancelar(@PathVariable Long id) {
        return ordenService.cancelar(id);
    }
}
