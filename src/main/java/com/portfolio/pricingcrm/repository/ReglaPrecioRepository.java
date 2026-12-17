package com.portfolio.pricingcrm.repository;

import com.portfolio.pricingcrm.model.ReglaPrecio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReglaPrecioRepository extends JpaRepository<ReglaPrecio, Long> {

    List<ReglaPrecio> findByActivaTrue();

    /**
     * Reglas candidatas para un producto en una fecha: activas, vigentes por fechas
     * y generales (sin producto) o específicas de ese producto.
     * El resto de las condiciones (cantidad mínima, tipo de cliente) las resuelve el motor de reglas.
     */
    @Query("""
            select r from ReglaPrecio r
            where r.activa = true
              and (r.producto is null or r.producto.id = :productoId)
              and (r.fechaInicio is null or r.fechaInicio <= :fecha)
              and (r.fechaFin is null or r.fechaFin >= :fecha)
            order by r.prioridad desc
            """)
    List<ReglaPrecio> findCandidatas(@Param("productoId") Long productoId,
                                     @Param("fecha") LocalDate fecha);
}
