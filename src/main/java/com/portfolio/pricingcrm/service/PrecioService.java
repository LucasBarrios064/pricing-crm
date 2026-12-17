package com.portfolio.pricingcrm.service;

import com.portfolio.pricingcrm.model.Cliente;
import com.portfolio.pricingcrm.model.Producto;
import com.portfolio.pricingcrm.model.ReglaPrecio;
import com.portfolio.pricingcrm.repository.ReglaPrecioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class PrecioService {

    private static final BigDecimal CIEN = new BigDecimal("100");

    private final ReglaPrecioRepository reglaPrecioRepository;
    private final MotorReglas motorReglas;

    public PrecioService(ReglaPrecioRepository reglaPrecioRepository, MotorReglas motorReglas) {
        this.reglaPrecioRepository = reglaPrecioRepository;
        this.motorReglas = motorReglas;
    }

    @Transactional(readOnly = true)
    public ResultadoPrecio calcular(Cliente cliente, Producto producto, int cantidad) {
        return calcular(cliente, producto, cantidad, LocalDate.now());
    }

    /**
     * Versión con fecha explícita, útil para tests y para cotizar "como si fuera" otro día.
     */
    @Transactional(readOnly = true)
    public ResultadoPrecio calcular(Cliente cliente, Producto producto, int cantidad, LocalDate fecha) {
        Objects.requireNonNull(cliente, "cliente");
        Objects.requireNonNull(producto, "producto");
        Objects.requireNonNull(fecha, "fecha");
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }

        List<ReglaPrecio> candidatas = reglaPrecioRepository.findCandidatas(producto.getId(), fecha);
        ResultadoDescuento descuento = motorReglas.evaluar(
                candidatas, cliente.getTipo(), producto.getId(), cantidad, fecha);

        BigDecimal precioUnitario = producto.getPrecioBase();
        BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal montoDescuento = subtotal.multiply(descuento.porcentajeTotal())
                .divide(CIEN, 2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.subtract(montoDescuento);

        return new ResultadoPrecio(
                precioUnitario,
                cantidad,
                subtotal,
                descuento.porcentajeTotal(),
                montoDescuento,
                total,
                descuento.aplicados(),
                descuento.topeAplicado());
    }
}
