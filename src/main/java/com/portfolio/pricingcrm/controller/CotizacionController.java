package com.portfolio.pricingcrm.controller;

import com.portfolio.pricingcrm.dto.CotizacionRequest;
import com.portfolio.pricingcrm.dto.CotizacionResponse;
import com.portfolio.pricingcrm.model.EstadoCotizacion;
import com.portfolio.pricingcrm.service.CotizacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cotizaciones")
public class CotizacionController {

    private final CotizacionService cotizacionService;

    public CotizacionController(CotizacionService cotizacionService) {
        this.cotizacionService = cotizacionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CotizacionResponse crear(@Valid @RequestBody CotizacionRequest request) {
        return cotizacionService.crear(request);
    }

    /** Calcula el precio y el estado resultante sin guardar nada. */
    @PostMapping("/simular")
    public CotizacionResponse simular(@Valid @RequestBody CotizacionRequest request) {
        return cotizacionService.simular(request);
    }

    @GetMapping
    public List<CotizacionResponse> listar(@RequestParam(required = false) EstadoCotizacion estado) {
        return cotizacionService.listar(estado);
    }

    @GetMapping("/{id}")
    public CotizacionResponse obtener(@PathVariable Long id) {
        return cotizacionService.obtener(id);
    }

    @PostMapping("/{id}/aprobar")
    public CotizacionResponse aprobar(@PathVariable Long id) {
        return cotizacionService.aprobar(id);
    }

    @PostMapping("/{id}/rechazar")
    public CotizacionResponse rechazar(@PathVariable Long id) {
        return cotizacionService.rechazar(id);
    }
}
