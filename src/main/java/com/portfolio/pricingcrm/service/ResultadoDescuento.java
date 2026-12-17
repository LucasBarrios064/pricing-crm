package com.portfolio.pricingcrm.service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resultado del motor de reglas.
 *
 * @param aplicados       reglas que se aplicaron, cada una con su porcentaje nominal
 * @param porcentajeTotal porcentaje final de descuento (ya limitado por el tope)
 * @param topeAplicado    true si la suma de las reglas superó el tope y se recortó
 */
public record ResultadoDescuento(List<DescuentoAplicado> aplicados,
                                 BigDecimal porcentajeTotal,
                                 boolean topeAplicado) {
}
