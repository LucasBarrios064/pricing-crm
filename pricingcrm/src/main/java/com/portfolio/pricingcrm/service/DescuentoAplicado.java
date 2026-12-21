package com.portfolio.pricingcrm.service;

import com.portfolio.pricingcrm.model.ReglaPrecio;

import java.math.BigDecimal;

/**
 * Una regla que el motor decidió aplicar y el porcentaje con el que lo hizo.
 */
public record DescuentoAplicado(ReglaPrecio regla, BigDecimal porcentaje) {
}
