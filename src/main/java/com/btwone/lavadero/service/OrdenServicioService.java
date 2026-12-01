package com.btwone.lavadero.service;

import com.btwone.lavadero.domain.EstadoOrden;
import com.btwone.lavadero.domain.MetodoPago;
import com.btwone.lavadero.domain.OrdenServicio;
import com.btwone.lavadero.domain.Servicio;
import com.btwone.lavadero.domain.Vehiculo;
import com.btwone.lavadero.dto.OrdenRequest;
import com.btwone.lavadero.dto.OrdenResponse;
import com.btwone.lavadero.exception.RecursoNoEncontradoException;
import com.btwone.lavadero.exception.ReglaNegocioException;
import com.btwone.lavadero.repository.OrdenServicioRepository;
import com.btwone.lavadero.repository.ServicioRepository;
import com.btwone.lavadero.repository.VehiculoRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrdenServicioService {

    private final OrdenServicioRepository ordenRepository;
    private final VehiculoRepository vehiculoRepository;
    private final ServicioRepository servicioRepository;
    private final Clock clock;

    public OrdenServicioService(OrdenServicioRepository ordenRepository,
                                VehiculoRepository vehiculoRepository,
                                ServicioRepository servicioRepository,
                                Clock clock) {
        this.ordenRepository = ordenRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.servicioRepository = servicioRepository;
        this.clock = clock;
    }

    @Transactional
    public OrdenResponse crear(OrdenRequest request) {
        Vehiculo vehiculo = vehiculoRepository.findById(request.vehiculoId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El vehículo " + request.vehiculoId() + " no existe"));

        Set<Long> idsSolicitados = new LinkedHashSet<>(request.servicioIds());
        List<Servicio> servicios = servicioRepository.findAllById(idsSolicitados);
        if (servicios.size() != idsSolicitados.size()) {
            throw new RecursoNoEncontradoException("Uno o más servicios solicitados no existen");
        }
        servicios.forEach(this::exigirActivo);

        OrdenServicio orden = new OrdenServicio(vehiculo, LocalDateTime.now(clock));
        servicios.forEach(orden::agregarServicio);
        return OrdenResponse.desde(ordenRepository.save(orden));
    }

    @Transactional(readOnly = true)
    public OrdenResponse obtener(Long id) {
        return OrdenResponse.desde(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> listar(EstadoOrden estado) {
        List<OrdenServicio> ordenes = estado == null
                ? ordenRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaCreacion"))
                : ordenRepository.findByEstadoOrderByFechaCreacionDesc(estado);
        return ordenes.stream().map(OrdenResponse::desde).toList();
    }

    @Transactional
    public OrdenResponse iniciar(Long id) {
        OrdenServicio orden = buscar(id);
        orden.iniciar();
        return OrdenResponse.desde(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenResponse terminar(Long id) {
        OrdenServicio orden = buscar(id);
        orden.terminar();
        return OrdenResponse.desde(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenResponse pagar(Long id, MetodoPago metodo) {
        OrdenServicio orden = buscar(id);
        orden.pagar(metodo, LocalDateTime.now(clock));
        return OrdenResponse.desde(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenResponse cancelar(Long id) {
        OrdenServicio orden = buscar(id);
        orden.cancelar();
        return OrdenResponse.desde(ordenRepository.save(orden));
    }

    private void exigirActivo(Servicio servicio) {
        if (!servicio.isActivo()) {
            throw new ReglaNegocioException(
                    "El servicio '" + servicio.getNombre() + "' está desactivado y no se puede vender");
        }
    }

    private OrdenServicio buscar(Long id) {
        return ordenRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La orden " + id + " no existe"));
    }
}
