package com.btwone.lavadero.controller;

import com.btwone.lavadero.dto.VehiculoRequest;
import com.btwone.lavadero.dto.VehiculoResponse;
import com.btwone.lavadero.service.VehiculoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/vehiculos")
public class VehiculoController {

    private final VehiculoService vehiculoService;

    public VehiculoController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @PostMapping
    public ResponseEntity<VehiculoResponse> crear(@Valid @RequestBody VehiculoRequest request) {
        VehiculoResponse creado = vehiculoService.crear(request);
        return ResponseEntity.created(URI.create("/api/v1/vehiculos/" + creado.id())).body(creado);
    }

    @GetMapping
    public List<VehiculoResponse> listar(@RequestParam(required = false) Long clienteId) {
        return vehiculoService.listar(clienteId);
    }

    @GetMapping("/{id}")
    public VehiculoResponse obtener(@PathVariable Long id) {
        return vehiculoService.obtener(id);
    }
}
