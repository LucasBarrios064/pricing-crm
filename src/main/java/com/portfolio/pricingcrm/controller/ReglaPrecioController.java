package com.portfolio.pricingcrm.controller;

import com.portfolio.pricingcrm.dto.ReglaPrecioRequest;
import com.portfolio.pricingcrm.dto.ReglaPrecioResponse;
import com.portfolio.pricingcrm.service.ReglaPrecioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reglas")
public class ReglaPrecioController {

    private final ReglaPrecioService reglaPrecioService;

    public ReglaPrecioController(ReglaPrecioService reglaPrecioService) {
        this.reglaPrecioService = reglaPrecioService;
    }

    @GetMapping
    public List<ReglaPrecioResponse> listar(@RequestParam(defaultValue = "false") boolean soloActivas) {
        return reglaPrecioService.listar(soloActivas);
    }

    @GetMapping("/{id}")
    public ReglaPrecioResponse obtener(@PathVariable Long id) {
        return reglaPrecioService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReglaPrecioResponse crear(@Valid @RequestBody ReglaPrecioRequest request) {
        return reglaPrecioService.crear(request);
    }

    @PutMapping("/{id}")
    public ReglaPrecioResponse actualizar(@PathVariable Long id, @Valid @RequestBody ReglaPrecioRequest request) {
        return reglaPrecioService.actualizar(id, request);
    }

    /** Baja lógica: deja la regla inactiva. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable Long id) {
        reglaPrecioService.desactivar(id);
    }
}
