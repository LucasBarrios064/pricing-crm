package com.portfolio.pricingcrm.dto;

import com.portfolio.pricingcrm.model.ReglaPrecio;
import com.portfolio.pricingcrm.model.TipoCliente;
import com.portfolio.pricingcrm.model.TipoRegla;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReglaPrecioResponse(Long id,
                                  String nombre,
                                  TipoRegla tipo,
                                  BigDecimal porcentajeDescuento,
                                  Integer cantidadMinima,
                                  TipoCliente tipoCliente,
                                  Long productoId,
                                  String productoNombre,
                                  LocalDate fechaInicio,
                                  LocalDate fechaFin,
                                  int prioridad,
                                  boolean acumulable,
                                  boolean activa) {

    /** Debe llamarse dentro de una transacción: lee el producto, que es una relación LAZY. */
    public static ReglaPrecioResponse desde(ReglaPrecio regla) {
        return new ReglaPrecioResponse(
                regla.getId(),
                regla.getNombre(),
                regla.getTipo(),
                regla.getPorcentajeDescuento(),
                regla.getCantidadMinima(),
                regla.getTipoCliente(),
                regla.getProducto() != null ? regla.getProducto().getId() : null,
                regla.getProducto() != null ? regla.getProducto().getNombre() : null,
                regla.getFechaInicio(),
                regla.getFechaFin(),
                regla.getPrioridad(),
                regla.isAcumulable(),
                regla.isActiva());
    }
}
