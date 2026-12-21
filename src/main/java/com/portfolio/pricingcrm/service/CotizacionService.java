package com.portfolio.pricingcrm.service;

import com.portfolio.pricingcrm.dto.CotizacionRequest;
import com.portfolio.pricingcrm.dto.CotizacionResponse;
import com.portfolio.pricingcrm.exception.RecursoNoEncontradoException;
import com.portfolio.pricingcrm.model.Cliente;
import com.portfolio.pricingcrm.model.Cotizacion;
import com.portfolio.pricingcrm.model.EstadoCotizacion;
import com.portfolio.pricingcrm.model.ItemCotizacion;
import com.portfolio.pricingcrm.model.Producto;
import com.portfolio.pricingcrm.model.ReglaAplicada;
import com.portfolio.pricingcrm.repository.ClienteRepository;
import com.portfolio.pricingcrm.repository.CotizacionRepository;
import com.portfolio.pricingcrm.repository.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class CotizacionService {

    /** Si el descuento total de la cotización supera este porcentaje, necesita aprobación. */
    public static final BigDecimal LIMITE_DESCUENTO_SIN_APROBACION = new BigDecimal("15.00");

    private static final BigDecimal CIEN = new BigDecimal("100");

    private final CotizacionRepository cotizacionRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final PrecioService precioService;

    public CotizacionService(CotizacionRepository cotizacionRepository,
                             ClienteRepository clienteRepository,
                             ProductoRepository productoRepository,
                             PrecioService precioService) {
        this.cotizacionRepository = cotizacionRepository;
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.precioService = precioService;
    }

    @Transactional
    public CotizacionResponse crear(CotizacionRequest request) {
        return CotizacionResponse.desde(cotizacionRepository.save(armar(request)));
    }

    /**
     * Calcula la cotización completa sin guardarla. Sirve para mostrar el precio y el estado
     * resultante antes de confirmar (el id y la fecha quedan en null).
     */
    @Transactional(readOnly = true)
    public CotizacionResponse simular(CotizacionRequest request) {
        return CotizacionResponse.desde(armar(request));
    }

    private Cotizacion armar(CotizacionRequest request) {
        Cliente cliente = clienteRepository.findById(request.clienteId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente", request.clienteId()));

        LocalDate hoy = LocalDate.now();
        Cotizacion cotizacion = new Cotizacion(cliente);

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal descuentoTotal = BigDecimal.ZERO;
        BigDecimal total = BigDecimal.ZERO;

        for (CotizacionRequest.ItemRequest itemRequest : request.items()) {
            Producto producto = productoRepository.findById(itemRequest.productoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto", itemRequest.productoId()));
            if (!producto.isActivo()) {
                throw new IllegalArgumentException("El producto '" + producto.getNombre() + "' no está activo");
            }

            ResultadoPrecio precio = precioService.calcular(cliente, producto, itemRequest.cantidad(), hoy);

            ItemCotizacion item = new ItemCotizacion(producto, itemRequest.cantidad(), precio.precioUnitario());
            item.setDescuentoAplicado(precio.descuento());
            item.setSubtotal(precio.total());
            precio.reglasAplicadas().forEach(descuento ->
                    item.agregarReglaAplicada(new ReglaAplicada(descuento.regla(), descuento.porcentaje())));
            cotizacion.agregarItem(item);

            subtotal = subtotal.add(precio.subtotal());
            descuentoTotal = descuentoTotal.add(precio.descuento());
            total = total.add(precio.total());
        }

        cotizacion.setSubtotal(subtotal);
        cotizacion.setDescuentoTotal(descuentoTotal);
        cotizacion.setTotal(total);
        cotizacion.setEstado(requiereAprobacion(subtotal, descuentoTotal)
                ? EstadoCotizacion.PENDIENTE_APROBACION
                : EstadoCotizacion.APROBADA);

        return cotizacion;
    }

    @Transactional(readOnly = true)
    public CotizacionResponse obtener(Long id) {
        return CotizacionResponse.desde(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<CotizacionResponse> listar(EstadoCotizacion estado) {
        List<Cotizacion> cotizaciones = (estado == null)
                ? cotizacionRepository.findAll(Sort.by(Sort.Direction.DESC, "fecha"))
                : cotizacionRepository.findByEstadoOrderByFechaDesc(estado);

        return cotizaciones.stream().map(CotizacionResponse::desde).toList();
    }

    @Transactional
    public CotizacionResponse aprobar(Long id) {
        return resolver(id, EstadoCotizacion.APROBADA);
    }

    @Transactional
    public CotizacionResponse rechazar(Long id) {
        return resolver(id, EstadoCotizacion.RECHAZADA);
    }

    private CotizacionResponse resolver(Long id, EstadoCotizacion nuevoEstado) {
        Cotizacion cotizacion = buscar(id);
        if (cotizacion.getEstado() != EstadoCotizacion.PENDIENTE_APROBACION) {
            throw new IllegalStateException(
                    "Solo se pueden resolver cotizaciones pendientes de aprobación (estado actual: "
                            + cotizacion.getEstado() + ")");
        }
        cotizacion.setEstado(nuevoEstado);
        return CotizacionResponse.desde(cotizacion);
    }

    private Cotizacion buscar(Long id) {
        return cotizacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cotización", id));
    }

    private boolean requiereAprobacion(BigDecimal subtotal, BigDecimal descuentoTotal) {
        if (subtotal.signum() <= 0) {
            return false;
        }
        BigDecimal porcentaje = descuentoTotal.multiply(CIEN).divide(subtotal, 2, RoundingMode.HALF_UP);
        return porcentaje.compareTo(LIMITE_DESCUENTO_SIN_APROBACION) > 0;
    }
}
