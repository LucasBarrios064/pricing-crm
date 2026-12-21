package com.portfolio.pricingcrm.dto;

import com.portfolio.pricingcrm.model.Cliente;
import com.portfolio.pricingcrm.model.TipoCliente;

public record ClienteResponse(Long id, String nombre, String email, TipoCliente tipo) {

    public static ClienteResponse desde(Cliente cliente) {
        return new ClienteResponse(cliente.getId(), cliente.getNombre(), cliente.getEmail(), cliente.getTipo());
    }
}
