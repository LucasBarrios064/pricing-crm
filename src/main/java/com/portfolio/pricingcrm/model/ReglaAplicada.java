package com.portfolio.pricingcrm.model;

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
 * Historial: qué regla se aplicó a cada item y con qué porcentaje.
 */
@Entity
@Table(name = "reglas_aplicadas")
public class ReglaAplicada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_cotizacion_id", nullable = false)
    private ItemCotizacion itemCotizacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "regla_id", nullable = false)
    private ReglaPrecio regla;

    @Column(name = "porcentaje_aplicado", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeAplicado;

    protected ReglaAplicada() {
        // requerido por JPA
    }

    public ReglaAplicada(ReglaPrecio regla, BigDecimal porcentajeAplicado) {
        this.regla = regla;
        this.porcentajeAplicado = porcentajeAplicado;
    }

    public Long getId() { return id; }

    public ItemCotizacion getItemCotizacion() { return itemCotizacion; }
    void setItemCotizacion(ItemCotizacion itemCotizacion) { this.itemCotizacion = itemCotizacion; }

    public ReglaPrecio getRegla() { return regla; }

    public BigDecimal getPorcentajeAplicado() { return porcentajeAplicado; }
}
