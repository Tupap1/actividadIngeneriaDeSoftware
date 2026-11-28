package com.btwone.lavadero.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * Línea de una orden. Guarda el precio del servicio al momento de la venta,
 * para que un cambio posterior en el catálogo no altere órdenes ya registradas.
 */
@Entity
@Table(name = "detalles_orden")
public class DetalleOrden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orden_id")
    private OrdenServicio orden;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servicio_id")
    private Servicio servicio;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precioUnitario;

    protected DetalleOrden() {
        // requerido por JPA
    }

    DetalleOrden(OrdenServicio orden, Servicio servicio) {
        this.orden = orden;
        this.servicio = servicio;
        this.precioUnitario = servicio.getPrecio();
    }

    public Long getId() {
        return id;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }
}
