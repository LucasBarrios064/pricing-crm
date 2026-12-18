package com.portfolio.pricingcrm.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductoRequest(

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El SKU es obligatorio")
        @Size(max = 50, message = "El SKU no puede superar los 50 caracteres")
        String sku,

        @NotNull(message = "El precio base es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio base debe ser mayor a cero")
        BigDecimal precioBase,

        /** Opcional: si no se envía, el producto queda activo (al crear) o sin cambios (al actualizar). */
        Boolean activo) {
}
