package com.btwone.lavadero.repository;

import com.btwone.lavadero.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
