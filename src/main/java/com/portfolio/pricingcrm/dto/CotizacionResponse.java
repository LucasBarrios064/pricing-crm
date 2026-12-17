package com.portfolio.pricingcrm.dto;

import com.portfolio.pricingcrm.model.Cotizacion;
import com.portfolio.pricingcrm.model.EstadoCotizacion;
import com.portfolio.pricingcrm.model.ItemCotizacion;
import com.portfolio.pricingcrm.model.ReglaAplicada;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CotizacionResponse(Long id,
                                 Long clienteId,
                                 String clienteNombre,
                                 LocalDateTime fecha,
                                 EstadoCotizacion estado,
                                 BigDecimal subtotal,
                                 BigDecimal descuentoTotal,
                                 BigDecimal total,
                                 List<ItemResponse> items) {

    public record ItemResponse(Long productoId,
                               String productoNombre,
                               int cantidad,
                               BigDecimal precioUnitario,
                               BigDecimal descuento,
                               BigDecimal total,
                               List<ReglaResponse> reglas) {
    }

    public record ReglaResponse(String nombre, BigDecimal porcentaje) {
    }

    /**
     * Convierte la entidad en DTO. Debe llamarse dentro de una transacción,
     * porque recorre relaciones LAZY (cliente, producto, reglas).
     */
    public static CotizacionResponse desde(Cotizacion cotizacion) {
        List<ItemResponse> items = cotizacion.getItems().stream()
                .map(CotizacionResponse::desde)
                .toList();

        return new CotizacionResponse(
                cotizacion.getId(),
                cotizacion.getCliente().getId(),
                cotizacion.getCliente().getNombre(),
                cotizacion.getFecha(),
                cotizacion.getEstado(),
                cotizacion.getSubtotal(),
                cotizacion.getDescuentoTotal(),
                cotizacion.getTotal(),
                items);
    }

    private static ItemResponse desde(ItemCotizacion item) {
        List<ReglaResponse> reglas = item.getReglasAplicadas().stream()
                .map(CotizacionResponse::desde)
                .toList();

        return new ItemResponse(
                item.getProducto().getId(),
                item.getProducto().getNombre(),
                item.getCantidad(),
                item.getPrecioUnitario(),
                item.getDescuentoAplicado(),
                item.getSubtotal(),
                reglas);
    }

    private static ReglaResponse desde(ReglaAplicada reglaAplicada) {
        return new ReglaResponse(reglaAplicada.getRegla().getNombre(), reglaAplicada.getPorcentajeAplicado());
    }
}
