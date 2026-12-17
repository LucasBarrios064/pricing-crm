package com.portfolio.pricingcrm.service;

import com.portfolio.pricingcrm.model.ReglaPrecio;
import com.portfolio.pricingcrm.model.TipoCliente;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Decide qué reglas de precio aplican y cuánto descuento resulta.
 * No accede a la base de datos: recibe las reglas ya cargadas, por eso es fácil de testear.
 *
 * Criterio de combinación:
 * 1. Se descartan las reglas que no aplican (inactivas, fuera de fecha, de otro producto,
 *    sin cantidad mínima alcanzada o de otro tipo de cliente).
 * 2. Entre las NO acumulables gana una sola: la de mayor prioridad (si empatan, la de mayor porcentaje).
 * 3. Todas las acumulables se suman.
 * 4. El total se limita a DESCUENTO_MAXIMO.
 */
@Component
public class MotorReglas {

    public static final BigDecimal DESCUENTO_MAXIMO = new BigDecimal("30.00");

    public ResultadoDescuento evaluar(List<ReglaPrecio> reglas,
                                      TipoCliente tipoCliente,
                                      Long productoId,
                                      int cantidad,
                                      LocalDate fecha) {
        Objects.requireNonNull(reglas, "reglas");
        Objects.requireNonNull(fecha, "fecha");

        List<ReglaPrecio> aplicables = reglas.stream()
                .filter(regla -> aplica(regla, tipoCliente, productoId, cantidad, fecha))
                .toList();

        List<DescuentoAplicado> aplicados = new ArrayList<>();

        aplicables.stream()
                .filter(regla -> !regla.isAcumulable())
                .max(Comparator.comparingInt(ReglaPrecio::getPrioridad)
                        .thenComparing(ReglaPrecio::getPorcentajeDescuento))
                .ifPresent(regla -> aplicados.add(new DescuentoAplicado(regla, regla.getPorcentajeDescuento())));

        aplicables.stream()
                .filter(ReglaPrecio::isAcumulable)
                .forEach(regla -> aplicados.add(new DescuentoAplicado(regla, regla.getPorcentajeDescuento())));

        BigDecimal suma = aplicados.stream()
                .map(DescuentoAplicado::porcentaje)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        boolean topeAplicado = suma.compareTo(DESCUENTO_MAXIMO) > 0;
        BigDecimal porcentajeTotal = (topeAplicado ? DESCUENTO_MAXIMO : suma).setScale(2, RoundingMode.HALF_UP);

        return new ResultadoDescuento(List.copyOf(aplicados), porcentajeTotal, topeAplicado);
    }

    private boolean aplica(ReglaPrecio regla,
                           TipoCliente tipoCliente,
                           Long productoId,
                           int cantidad,
                           LocalDate fecha) {
        if (!regla.isActiva()) {
            return false;
        }
        if (regla.getProducto() != null && !Objects.equals(regla.getProducto().getId(), productoId)) {
            return false;
        }
        if (regla.getFechaInicio() != null && fecha.isBefore(regla.getFechaInicio())) {
            return false;
        }
        if (regla.getFechaFin() != null && fecha.isAfter(regla.getFechaFin())) {
            return false;
        }
        return switch (regla.getTipo()) {
            case VOLUMEN -> regla.getCantidadMinima() != null && cantidad >= regla.getCantidadMinima();
            case TIPO_CLIENTE -> regla.getTipoCliente() != null && regla.getTipoCliente() == tipoCliente;
            case PROMOCION -> true;
        };
    }
}
