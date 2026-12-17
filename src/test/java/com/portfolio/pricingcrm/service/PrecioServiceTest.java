package com.portfolio.pricingcrm.service;

import com.portfolio.pricingcrm.model.Cliente;
import com.portfolio.pricingcrm.model.Producto;
import com.portfolio.pricingcrm.model.ReglaPrecio;
import com.portfolio.pricingcrm.model.TipoCliente;
import com.portfolio.pricingcrm.model.TipoRegla;
import com.portfolio.pricingcrm.repository.ReglaPrecioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PrecioServiceTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 14);

    @Mock
    private ReglaPrecioRepository reglaPrecioRepository;

    private PrecioService service;

    @BeforeEach
    void setUp() {
        service = new PrecioService(reglaPrecioRepository, new MotorReglas());
    }

    @Test
    @DisplayName("Calcula subtotal, descuento y total aplicando las reglas")
    void calculaTotalConDescuentos() {
        Producto producto = producto(1L, "100.00");
        Cliente cliente = new Cliente("Distribuidora Norte", "ventas@norte.com", TipoCliente.MAYORISTA);
        when(reglaPrecioRepository.findCandidatas(1L, HOY)).thenReturn(List.of(
                volumen("Volumen 50+", 50, "10.00"),
                tipoCliente("Mayorista", TipoCliente.MAYORISTA, "5.00")));

        ResultadoPrecio resultado = service.calcular(cliente, producto, 50, HOY);

        assertThat(resultado.subtotal()).isEqualByComparingTo("5000.00");
        assertThat(resultado.porcentajeDescuento()).isEqualByComparingTo("15");
        assertThat(resultado.descuento()).isEqualByComparingTo("750.00");
        assertThat(resultado.total()).isEqualByComparingTo("4250.00");
        assertThat(resultado.reglasAplicadas()).hasSize(2);
    }

    @Test
    @DisplayName("Sin reglas el total es el precio base por la cantidad")
    void sinDescuento() {
        Producto producto = producto(2L, "40.00");
        Cliente cliente = new Cliente("Juan Pérez", "juan@ejemplo.com", TipoCliente.MINORISTA);

        ResultadoPrecio resultado = service.calcular(cliente, producto, 3, HOY);

        assertThat(resultado.subtotal()).isEqualByComparingTo("120.00");
        assertThat(resultado.descuento()).isEqualByComparingTo("0.00");
        assertThat(resultado.total()).isEqualByComparingTo("120.00");
    }

    @Test
    @DisplayName("Los montos se redondean a 2 decimales")
    void redondeo() {
        Producto producto = producto(3L, "33.33");
        Cliente cliente = new Cliente("Juan Pérez", "juan@ejemplo.com", TipoCliente.MINORISTA);
        when(reglaPrecioRepository.findCandidatas(3L, HOY)).thenReturn(List.of(
                volumen("Volumen 1+", 1, "10.00")));

        ResultadoPrecio resultado = service.calcular(cliente, producto, 3, HOY);

        // subtotal 99.99, descuento 9.999 -> 10.00
        assertThat(resultado.subtotal()).isEqualByComparingTo("99.99");
        assertThat(resultado.descuento()).isEqualByComparingTo("10.00");
        assertThat(resultado.total()).isEqualByComparingTo("89.99");
    }

    @Test
    @DisplayName("Una cantidad cero o negativa es inválida")
    void cantidadInvalida() {
        Producto producto = producto(1L, "100.00");
        Cliente cliente = new Cliente("Juan Pérez", "juan@ejemplo.com", TipoCliente.MINORISTA);

        assertThatThrownBy(() -> service.calcular(cliente, producto, 0, HOY))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.calcular(cliente, producto, -5, HOY))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ---------- Helpers ----------

    private Producto producto(Long id, String precio) {
        Producto producto = new Producto("Producto " + id, "SKU-" + id, new BigDecimal(precio));
        ReflectionTestUtils.setField(producto, "id", id);
        return producto;
    }

    private ReglaPrecio volumen(String nombre, int cantidadMinima, String porcentaje) {
        ReglaPrecio regla = new ReglaPrecio();
        regla.setNombre(nombre);
        regla.setTipo(TipoRegla.VOLUMEN);
        regla.setPorcentajeDescuento(new BigDecimal(porcentaje));
        regla.setCantidadMinima(cantidadMinima);
        regla.setPrioridad(1);
        regla.setAcumulable(false);
        return regla;
    }

    private ReglaPrecio tipoCliente(String nombre, TipoCliente tipo, String porcentaje) {
        ReglaPrecio regla = new ReglaPrecio();
        regla.setNombre(nombre);
        regla.setTipo(TipoRegla.TIPO_CLIENTE);
        regla.setPorcentajeDescuento(new BigDecimal(porcentaje));
        regla.setTipoCliente(tipo);
        regla.setPrioridad(1);
        regla.setAcumulable(true);
        return regla;
    }
}
