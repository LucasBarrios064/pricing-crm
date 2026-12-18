package com.portfolio.pricingcrm.service;

import com.portfolio.pricingcrm.dto.ProductoRequest;
import com.portfolio.pricingcrm.dto.ProductoResponse;
import com.portfolio.pricingcrm.exception.RecursoNoEncontradoException;
import com.portfolio.pricingcrm.model.Producto;
import com.portfolio.pricingcrm.repository.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(boolean soloActivos) {
        List<Producto> productos = soloActivos
                ? productoRepository.findByActivoTrue()
                : productoRepository.findAll(Sort.by("id"));
        return productos.stream().map(ProductoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(buscar(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        String sku = request.sku().trim();
        if (productoRepository.existsBySku(sku)) {
            throw new IllegalStateException("Ya existe un producto con el SKU '" + sku + "'");
        }

        Producto producto = new Producto(
                request.nombre().trim(),
                sku,
                request.precioBase().setScale(2, RoundingMode.HALF_UP));
        if (request.activo() != null) {
            producto.setActivo(request.activo());
        }
        return ProductoResponse.desde(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscar(id);
        String sku = request.sku().trim();

        boolean skuEnUsoPorOtro = productoRepository.findBySku(sku)
                .filter(otro -> !otro.getId().equals(id))
                .isPresent();
        if (skuEnUsoPorOtro) {
            throw new IllegalStateException("Ya existe un producto con el SKU '" + sku + "'");
        }

        producto.setNombre(request.nombre().trim());
        producto.setSku(sku);
        producto.setPrecioBase(request.precioBase().setScale(2, RoundingMode.HALF_UP));
        if (request.activo() != null) {
            producto.setActivo(request.activo());
        }
        return ProductoResponse.desde(productoRepository.save(producto));
    }

    /**
     * Baja lógica: el producto puede estar en cotizaciones ya hechas, así que no se borra.
     */
    @Transactional
    public void desactivar(Long id) {
        buscar(id).setActivo(false);
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
    }
}
