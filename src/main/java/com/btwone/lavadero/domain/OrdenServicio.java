package com.btwone.lavadero.domain;

import com.btwone.lavadero.exception.ReglaNegocioException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Orden de servicio de un vehículo. Concentra las reglas del ciclo de vida:
 * PENDIENTE -> EN_PROCESO -> TERMINADA -> PAGADA, con CANCELADA permitida solo antes de terminar.
 */
@Entity
@Table(name = "ordenes_servicio")
public class OrdenServicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehiculo_id")
    private Vehiculo vehiculo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoOrden estado = EstadoOrden.PENDIENTE;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private MetodoPago metodoPago;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    private LocalDateTime fechaPago;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleOrden> detalles = new ArrayList<>();

    protected OrdenServicio() {
        // requerido por JPA
    }

    public OrdenServicio(Vehiculo vehiculo, LocalDateTime fechaCreacion) {
        this.vehiculo = vehiculo;
        this.fechaCreacion = fechaCreacion;
    }

    public void agregarServicio(Servicio servicio) {
        exigirEstado("agregar servicios", EstadoOrden.PENDIENTE);
        detalles.add(new DetalleOrden(this, servicio));
        total = total.add(servicio.getPrecio());
    }

    public void iniciar() {
        exigirEstado("iniciar", EstadoOrden.PENDIENTE);
        if (detalles.isEmpty()) {
            throw new ReglaNegocioException("No se puede iniciar una orden sin servicios");
        }
        estado = EstadoOrden.EN_PROCESO;
    }

    public void terminar() {
        exigirEstado("terminar", EstadoOrden.EN_PROCESO);
        estado = EstadoOrden.TERMINADA;
    }

    public void pagar(MetodoPago metodo, LocalDateTime momento) {
        exigirEstado("pagar", EstadoOrden.TERMINADA);
        this.metodoPago = metodo;
        this.fechaPago = momento;
        estado = EstadoOrden.PAGADA;
    }

    public void cancelar() {
        exigirEstado("cancelar", EstadoOrden.PENDIENTE, EstadoOrden.EN_PROCESO);
        estado = EstadoOrden.CANCELADA;
    }

    private void exigirEstado(String accion, EstadoOrden... permitidos) {
        for (EstadoOrden permitido : permitidos) {
            if (estado == permitido) {
                return;
            }
        }
        throw new ReglaNegocioException(
                "No se puede " + accion + " una orden en estado " + estado);
    }

    public Long getId() {
        return id;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public List<DetalleOrden> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }
}
