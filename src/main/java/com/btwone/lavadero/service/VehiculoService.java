package com.btwone.lavadero.service;

import com.btwone.lavadero.domain.Cliente;
import com.btwone.lavadero.domain.Vehiculo;
import com.btwone.lavadero.dto.VehiculoRequest;
import com.btwone.lavadero.dto.VehiculoResponse;
import com.btwone.lavadero.exception.RecursoNoEncontradoException;
import com.btwone.lavadero.exception.ReglaNegocioException;
import com.btwone.lavadero.repository.ClienteRepository;
import com.btwone.lavadero.repository.VehiculoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final ClienteRepository clienteRepository;

    public VehiculoService(VehiculoRepository vehiculoRepository, ClienteRepository clienteRepository) {
        this.vehiculoRepository = vehiculoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public VehiculoResponse crear(VehiculoRequest request) {
        String placa = request.placa().toUpperCase();
        if (vehiculoRepository.existsByPlaca(placa)) {
            throw new ReglaNegocioException("Ya existe un vehículo con la placa " + placa);
        }
        Cliente cliente = clienteRepository.findById(request.clienteId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El cliente " + request.clienteId() + " no existe"));
        Vehiculo vehiculo = new Vehiculo(placa, request.tipo(), request.marca(), cliente);
        return VehiculoResponse.desde(vehiculoRepository.save(vehiculo));
    }

    @Transactional(readOnly = true)
    public VehiculoResponse obtener(Long id) {
        return vehiculoRepository.findById(id)
                .map(VehiculoResponse::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("El vehículo " + id + " no existe"));
    }

    @Transactional(readOnly = true)
    public List<VehiculoResponse> listar(Long clienteId) {
        List<Vehiculo> vehiculos = clienteId == null
                ? vehiculoRepository.findAll()
                : vehiculoRepository.findByClienteId(clienteId);
        return vehiculos.stream().map(VehiculoResponse::desde).toList();
    }
}
