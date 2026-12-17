package com.portfolio.pricingcrm.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CotizacionRequest(

        @NotNull(message = "El cliente es obligatorio")
        Long clienteId,

        @NotEmpty(message = "La cotización necesita al menos un producto")
        @Valid
        List<ItemRequest> items) {

    public record ItemRequest(

            @NotNull(message = "El producto es obligatorio")
            Long productoId,

            @Min(value = 1, message = "La cantidad debe ser al menos 1")
            int cantidad) {
    }
}
