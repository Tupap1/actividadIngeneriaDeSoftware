package com.btwone.lavadero.controller;

import com.btwone.lavadero.dto.ServicioRequest;
import com.btwone.lavadero.dto.ServicioResponse;
import com.btwone.lavadero.service.ServicioService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/servicios")
public class ServicioController {

    private final ServicioService servicioService;

    public ServicioController(ServicioService servicioService) {
        this.servicioService = servicioService;
    }

    @PostMapping
    public ResponseEntity<ServicioResponse> crear(@Valid @RequestBody ServicioRequest request) {
        ServicioResponse creado = servicioService.crear(request);
        return ResponseEntity.created(URI.create("/api/v1/servicios/" + creado.id())).body(creado);
    }

    @GetMapping
    public List<ServicioResponse> listar(@RequestParam(defaultValue = "true") boolean soloActivos) {
        return servicioService.listar(soloActivos);
    }

    @GetMapping("/{id}")
    public ServicioResponse obtener(@PathVariable Long id) {
        return servicioService.obtener(id);
    }

    @PutMapping("/{id}")
    public ServicioResponse actualizar(@PathVariable Long id, @Valid @RequestBody ServicioRequest request) {
        return servicioService.actualizar(id, request);
    }

    @PatchMapping("/{id}/desactivar")
    public ServicioResponse desactivar(@PathVariable Long id) {
        return servicioService.desactivar(id);
    }
}
