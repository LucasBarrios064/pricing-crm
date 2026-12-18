package com.portfolio.pricingcrm.dto;

import com.portfolio.pricingcrm.model.TipoCliente;
import com.portfolio.pricingcrm.model.TipoRegla;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Qué campos hacen falta depende del tipo de regla:
 * VOLUMEN necesita cantidadMinima, TIPO_CLIENTE necesita tipoCliente
 * y PROMOCION necesita fechaInicio y fechaFin (esas reglas las valida el servicio).
 */
public record ReglaPrecioRequest(

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotNull(message = "El tipo de regla es obligatorio")
        TipoRegla tipo,

        @NotNull(message = "El porcentaje de descuento es obligatorio")
        @DecimalMin(value = "0.01", message = "El porcentaje debe ser mayor a cero")
        @DecimalMax(value = "100.00", message = "El porcentaje no puede superar 100")
        BigDecimal porcentajeDescuento,

        @Min(value = 1, message = "La cantidad mínima debe ser al menos 1")
        Integer cantidadMinima,

        TipoCliente tipoCliente,

        /** Si es null, la regla aplica a todos los productos. */
        Long productoId,

        LocalDate fechaInicio,
        LocalDate fechaFin,

        /** Opcional, por defecto 1. */
        Integer prioridad,

        /** Opcional, por defecto false. */
        Boolean acumulable,

        /** Opcional, por defecto true. */
        Boolean activa) {
}
