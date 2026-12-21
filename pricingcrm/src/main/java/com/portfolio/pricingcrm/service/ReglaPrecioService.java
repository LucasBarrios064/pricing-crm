package com.portfolio.pricingcrm.service;

import com.portfolio.pricingcrm.dto.ReglaPrecioRequest;
import com.portfolio.pricingcrm.dto.ReglaPrecioResponse;
import com.portfolio.pricingcrm.exception.RecursoNoEncontradoException;
import com.portfolio.pricingcrm.model.Producto;
import com.portfolio.pricingcrm.model.ReglaPrecio;
import com.portfolio.pricingcrm.model.TipoRegla;
import com.portfolio.pricingcrm.repository.ProductoRepository;
import com.portfolio.pricingcrm.repository.ReglaPrecioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.List;

@Service
public class ReglaPrecioService {

    private final ReglaPrecioRepository reglaPrecioRepository;
    private final ProductoRepository productoRepository;

    public ReglaPrecioService(ReglaPrecioRepository reglaPrecioRepository, ProductoRepository productoRepository) {
        this.reglaPrecioRepository = reglaPrecioRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<ReglaPrecioResponse> listar(boolean soloActivas) {
        List<ReglaPrecio> reglas = soloActivas
                ? reglaPrecioRepository.findByActivaTrue()
                : reglaPrecioRepository.findAll(Sort.by("id"));
        return reglas.stream().map(ReglaPrecioResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ReglaPrecioResponse obtener(Long id) {
        return ReglaPrecioResponse.desde(buscar(id));
    }

    @Transactional
    public ReglaPrecioResponse crear(ReglaPrecioRequest request) {
        ReglaPrecio regla = new ReglaPrecio();
        aplicar(regla, request);
        return ReglaPrecioResponse.desde(reglaPrecioRepository.save(regla));
    }

    /**
     * Los cambios afectan solo a cotizaciones futuras: las ya hechas guardan su propio historial.
     */
    @Transactional
    public ReglaPrecioResponse actualizar(Long id, ReglaPrecioRequest request) {
        ReglaPrecio regla = buscar(id);
        aplicar(regla, request);
        return ReglaPrecioResponse.desde(reglaPrecioRepository.save(regla));
    }

    /**
     * Baja lógica: la regla puede figurar en el historial de cotizaciones, así que no se borra.
     */
    @Transactional
    public void desactivar(Long id) {
        buscar(id).setActiva(false);
    }

    private void aplicar(ReglaPrecio regla, ReglaPrecioRequest request) {
        validar(request);

        Producto producto = null;
        if (request.productoId() != null) {
            producto = productoRepository.findById(request.productoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto", request.productoId()));
        }

        regla.setNombre(request.nombre().trim());
        regla.setTipo(request.tipo());
        regla.setPorcentajeDescuento(request.porcentajeDescuento().setScale(2, RoundingMode.HALF_UP));
        // Cada tipo usa sus propios campos; los que no corresponden se limpian para no dejar datos confusos
        regla.setCantidadMinima(request.tipo() == TipoRegla.VOLUMEN ? request.cantidadMinima() : null);
        regla.setTipoCliente(request.tipo() == TipoRegla.TIPO_CLIENTE ? request.tipoCliente() : null);
        regla.setFechaInicio(request.fechaInicio());
        regla.setFechaFin(request.fechaFin());
        regla.setProducto(producto);
        regla.setPrioridad(request.prioridad() != null ? request.prioridad() : 1);
        regla.setAcumulable(Boolean.TRUE.equals(request.acumulable()));
        regla.setActiva(request.activa() == null || request.activa());
    }

    private void validar(ReglaPrecioRequest request) {
        switch (request.tipo()) {
            case VOLUMEN -> {
                if (request.cantidadMinima() == null) {
                    throw new IllegalArgumentException("Una regla de volumen necesita la cantidad mínima");
                }
            }
            case TIPO_CLIENTE -> {
                if (request.tipoCliente() == null) {
                    throw new IllegalArgumentException("Una regla por tipo de cliente necesita indicar el tipo de cliente");
                }
            }
            case PROMOCION -> {
                if (request.fechaInicio() == null || request.fechaFin() == null) {
                    throw new IllegalArgumentException("Una promoción necesita fecha de inicio y de fin");
                }
            }
        }
        if (request.fechaInicio() != null && request.fechaFin() != null
                && request.fechaFin().isBefore(request.fechaInicio())) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la de inicio");
        }
    }

    private ReglaPrecio buscar(Long id) {
        return reglaPrecioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Regla", id));
    }
}
