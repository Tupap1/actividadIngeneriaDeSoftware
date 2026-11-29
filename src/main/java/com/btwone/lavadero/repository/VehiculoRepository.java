package com.btwone.lavadero.repository;

import com.btwone.lavadero.domain.Vehiculo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    boolean existsByPlaca(String placa);

    boolean existsByClienteId(Long clienteId);

    List<Vehiculo> findByClienteId(Long clienteId);
}
