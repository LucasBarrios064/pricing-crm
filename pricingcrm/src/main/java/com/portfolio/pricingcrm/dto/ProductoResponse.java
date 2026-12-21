package com.portfolio.pricingcrm.dto;

import com.portfolio.pricingcrm.model.Producto;

import java.math.BigDecimal;

public record ProductoResponse(Long id, String nombre, String sku, BigDecimal precioBase, boolean activo) {

    public static ProductoResponse desde(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getSku(),
                producto.getPrecioBase(),
                producto.isActivo());
    }
}
