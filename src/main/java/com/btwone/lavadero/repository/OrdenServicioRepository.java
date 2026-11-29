package com.btwone.lavadero.repository;

import com.btwone.lavadero.domain.EstadoOrden;
import com.btwone.lavadero.domain.OrdenServicio;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrdenServicioRepository extends JpaRepository<OrdenServicio, Long> {

    List<OrdenServicio> findByEstadoOrderByFechaCreacionDesc(EstadoOrden estado);

    @Query("select count(o) from OrdenServicio o "
            + "where o.estado = :estado and o.fechaPago >= :desde and o.fechaPago < :hasta")
    long contarPorEstadoYFechaPago(@Param("estado") EstadoOrden estado,
                                   @Param("desde") LocalDateTime desde,
                                   @Param("hasta") LocalDateTime hasta);

    @Query("select sum(o.total) from OrdenServicio o "
            + "where o.estado = :estado and o.fechaPago >= :desde and o.fechaPago < :hasta")
    BigDecimal sumarTotalPorEstadoYFechaPago(@Param("estado") EstadoOrden estado,
                                             @Param("desde") LocalDateTime desde,
                                             @Param("hasta") LocalDateTime hasta);
}
