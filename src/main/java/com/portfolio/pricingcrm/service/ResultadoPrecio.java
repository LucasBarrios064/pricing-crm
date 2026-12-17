package com.portfolio.pricingcrm.service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Precio calculado para un producto, una cantidad y un cliente.
 */
public record ResultadoPrecio(BigDecimal precioUnitario,
                              int cantidad,
                              BigDecimal subtotal,
                              BigDecimal porcentajeDescuento,
                              BigDecimal descuento,
                              BigDecimal total,
                              List<DescuentoAplicado> reglasAplicadas,
                              boolean topeAplicado) {
}
