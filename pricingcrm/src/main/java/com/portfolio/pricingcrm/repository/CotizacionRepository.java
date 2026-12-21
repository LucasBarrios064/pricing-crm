package com.portfolio.pricingcrm.repository;

import com.portfolio.pricingcrm.model.Cotizacion;
import com.portfolio.pricingcrm.model.EstadoCotizacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {

    List<Cotizacion> findByClienteIdOrderByFechaDesc(Long clienteId);

    List<Cotizacion> findByEstadoOrderByFechaDesc(EstadoCotizacion estado);
}
