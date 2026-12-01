package com.btwone.lavadero.service;

import com.btwone.lavadero.domain.Servicio;
import com.btwone.lavadero.dto.ServicioRequest;
import com.btwone.lavadero.dto.ServicioResponse;
import com.btwone.lavadero.exception.RecursoNoEncontradoException;
import com.btwone.lavadero.repository.ServicioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioService {

    private final ServicioRepository servicioRepository;

    public ServicioService(ServicioRepository servicioRepository) {
        this.servicioRepository = servicioRepository;
    }

    @Transactional
    public ServicioResponse crear(ServicioRequest request) {
        Servicio servicio = new Servicio(request.nombre(), request.precio(), request.duracionMinutos());
        return ServicioResponse.desde(servicioRepository.save(servicio));
    }

    @Transactional(readOnly = true)
    public ServicioResponse obtener(Long id) {
        return ServicioResponse.desde(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<ServicioResponse> listar(boolean soloActivos) {
        List<Servicio> servicios = soloActivos
                ? servicioRepository.findByActivoTrue()
                : servicioRepository.findAll();
        return servicios.stream().map(ServicioResponse::desde).toList();
    }

    @Transactional
    public ServicioResponse actualizar(Long id, ServicioRequest request) {
        Servicio servicio = buscar(id);
        servicio.actualizar(request.nombre(), request.precio(), request.duracionMinutos());
        return ServicioResponse.desde(servicioRepository.save(servicio));
    }

    @Transactional
    public ServicioResponse desactivar(Long id) {
        Servicio servicio = buscar(id);
        servicio.desactivar();
        return ServicioResponse.desde(servicioRepository.save(servicio));
    }

    private Servicio buscar(Long id) {
        return servicioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El servicio " + id + " no existe"));
    }
}
