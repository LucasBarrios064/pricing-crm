package com.portfolio.pricingcrm.config;

import com.portfolio.pricingcrm.model.Cliente;
import com.portfolio.pricingcrm.model.Producto;
import com.portfolio.pricingcrm.model.ReglaPrecio;
import com.portfolio.pricingcrm.model.TipoCliente;
import com.portfolio.pricingcrm.model.TipoRegla;
import com.portfolio.pricingcrm.repository.ClienteRepository;
import com.portfolio.pricingcrm.repository.ProductoRepository;
import com.portfolio.pricingcrm.repository.ReglaPrecioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Carga datos de ejemplo al arrancar, solo si la base está vacía.
 * Sirve para probar los repositorios y para la demo del portfolio.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final ReglaPrecioRepository reglaPrecioRepository;

    public DataLoader(ProductoRepository productoRepository,
                      ClienteRepository clienteRepository,
                      ReglaPrecioRepository reglaPrecioRepository) {
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.reglaPrecioRepository = reglaPrecioRepository;
    }

    @Override
    public void run(String... args) {
        if (productoRepository.count() > 0) {
            log.info("Datos de ejemplo ya cargados, no se vuelve a cargar.");
            return;
        }

        productoRepository.saveAll(List.of(
                new Producto("Teclado mecánico", "TEC-001", new BigDecimal("100.00")),
                new Producto("Mouse inalámbrico", "MOU-001", new BigDecimal("40.00")),
                new Producto("Monitor 24 pulgadas", "MON-001", new BigDecimal("250.00"))
        ));

        clienteRepository.saveAll(List.of(
                new Cliente("Juan Pérez", "juan@ejemplo.com", TipoCliente.MINORISTA),
                new Cliente("Distribuidora Norte", "ventas@norte.com", TipoCliente.MAYORISTA),
                new Cliente("Tech Solutions SA", "compras@techsolutions.com", TipoCliente.VIP)
        ));

        reglaPrecioRepository.saveAll(List.of(
                volumen("Volumen 50+", 50, "10.00", 2),
                volumen("Volumen 100+", 100, "15.00", 3),
                tipoCliente("Cliente mayorista", TipoCliente.MAYORISTA, "5.00"),
                tipoCliente("Cliente VIP", TipoCliente.VIP, "8.00"),
                promocion("Promo de fin de año", "12.00")
        ));

        log.info("Datos de ejemplo cargados: {} productos, {} clientes, {} reglas.",
                productoRepository.count(), clienteRepository.count(), reglaPrecioRepository.count());
    }

    private ReglaPrecio volumen(String nombre, int cantidadMinima, String porcentaje, int prioridad) {
        ReglaPrecio regla = new ReglaPrecio();
        regla.setNombre(nombre);
        regla.setTipo(TipoRegla.VOLUMEN);
        regla.setPorcentajeDescuento(new BigDecimal(porcentaje));
        regla.setCantidadMinima(cantidadMinima);
        regla.setPrioridad(prioridad);
        regla.setAcumulable(false);
        return regla;
    }

    private ReglaPrecio tipoCliente(String nombre, TipoCliente tipoCliente, String porcentaje) {
        ReglaPrecio regla = new ReglaPrecio();
        regla.setNombre(nombre);
        regla.setTipo(TipoRegla.TIPO_CLIENTE);
        regla.setPorcentajeDescuento(new BigDecimal(porcentaje));
        regla.setTipoCliente(tipoCliente);
        regla.setPrioridad(1);
        regla.setAcumulable(true);
        return regla;
    }

    private ReglaPrecio promocion(String nombre, String porcentaje) {
        ReglaPrecio regla = new ReglaPrecio();
        regla.setNombre(nombre);
        regla.setTipo(TipoRegla.PROMOCION);
        regla.setPorcentajeDescuento(new BigDecimal(porcentaje));
        regla.setFechaInicio(LocalDate.now());
        regla.setFechaFin(LocalDate.now().plusDays(30));
        regla.setPrioridad(1);
        regla.setAcumulable(true);
        return regla;
    }
}
