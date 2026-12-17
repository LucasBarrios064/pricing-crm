package com.portfolio.pricingcrm.service;

import com.portfolio.pricingcrm.model.Producto;
import com.portfolio.pricingcrm.model.ReglaPrecio;
import com.portfolio.pricingcrm.model.TipoCliente;
import com.portfolio.pricingcrm.model.TipoRegla;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MotorReglasTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 14);

    private final MotorReglas motor = new MotorReglas();

    // ---------- Casos básicos ----------

    @Test
    @DisplayName("Sin reglas no hay descuento")
    void sinReglas() {
        ResultadoDescuento resultado = motor.evaluar(List.of(), TipoCliente.MINORISTA, 1L, 10, HOY);

        assertThat(resultado.aplicados()).isEmpty();
        assertThat(resultado.porcentajeTotal()).isEqualByComparingTo("0");
        assertThat(resultado.topeAplicado()).isFalse();
    }

    @Test
    @DisplayName("Regla inactiva no se aplica")
    void reglaInactiva() {
        ReglaPrecio regla = volumen("Volumen 50+", 50, "10.00", 1);
        regla.setActiva(false);

        ResultadoDescuento resultado = motor.evaluar(List.of(regla), TipoCliente.MINORISTA, 1L, 100, HOY);

        assertThat(resultado.aplicados()).isEmpty();
    }

    // ---------- Volumen ----------

    @Test
    @DisplayName("Volumen: no aplica por debajo del mínimo y sí al alcanzarlo")
    void volumenCantidadMinima() {
        List<ReglaPrecio> reglas = List.of(volumen("Volumen 50+", 50, "10.00", 1));

        ResultadoDescuento debajo = motor.evaluar(reglas, TipoCliente.MINORISTA, 1L, 49, HOY);
        ResultadoDescuento exacto = motor.evaluar(reglas, TipoCliente.MINORISTA, 1L, 50, HOY);

        assertThat(debajo.aplicados()).isEmpty();
        assertThat(exacto.porcentajeTotal()).isEqualByComparingTo("10");
    }

    @Test
    @DisplayName("Volumen no acumulable: entre dos tramos gana el de mayor prioridad")
    void volumenGanaMayorPrioridad() {
        List<ReglaPrecio> reglas = List.of(
                volumen("Volumen 50+", 50, "10.00", 2),
                volumen("Volumen 100+", 100, "15.00", 3));

        ResultadoDescuento resultado = motor.evaluar(reglas, TipoCliente.MINORISTA, 1L, 120, HOY);

        assertThat(resultado.aplicados()).hasSize(1);
        assertThat(resultado.aplicados().get(0).regla().getNombre()).isEqualTo("Volumen 100+");
        assertThat(resultado.porcentajeTotal()).isEqualByComparingTo("15");
    }

    @Test
    @DisplayName("Con 60 unidades solo aplica el tramo de 50+")
    void volumenTramoIntermedio() {
        List<ReglaPrecio> reglas = List.of(
                volumen("Volumen 50+", 50, "10.00", 2),
                volumen("Volumen 100+", 100, "15.00", 3));

        ResultadoDescuento resultado = motor.evaluar(reglas, TipoCliente.MINORISTA, 1L, 60, HOY);

        assertThat(resultado.porcentajeTotal()).isEqualByComparingTo("10");
    }

    @Test
    @DisplayName("La prioridad manda sobre el porcentaje")
    void prioridadSobrePorcentaje() {
        List<ReglaPrecio> reglas = List.of(
                volumen("Alto descuento, baja prioridad", 1, "20.00", 1),
                volumen("Bajo descuento, alta prioridad", 1, "10.00", 5));

        ResultadoDescuento resultado = motor.evaluar(reglas, TipoCliente.MINORISTA, 1L, 5, HOY);

        assertThat(resultado.aplicados().get(0).regla().getNombre()).isEqualTo("Bajo descuento, alta prioridad");
        assertThat(resultado.porcentajeTotal()).isEqualByComparingTo("10");
    }

    @Test
    @DisplayName("Si empatan en prioridad gana el mayor porcentaje")
    void empateDePrioridad() {
        List<ReglaPrecio> reglas = List.of(
                volumen("Chico", 1, "5.00", 2),
                volumen("Grande", 1, "8.00", 2));

        ResultadoDescuento resultado = motor.evaluar(reglas, TipoCliente.MINORISTA, 1L, 5, HOY);

        assertThat(resultado.aplicados().get(0).regla().getNombre()).isEqualTo("Grande");
    }

    // ---------- Tipo de cliente ----------

    @Test
    @DisplayName("Descuento por tipo de cliente solo aplica al tipo indicado")
    void tipoDeCliente() {
        List<ReglaPrecio> reglas = List.of(tipoCliente("Mayorista", TipoCliente.MAYORISTA, "5.00"));

        ResultadoDescuento minorista = motor.evaluar(reglas, TipoCliente.MINORISTA, 1L, 1, HOY);
        ResultadoDescuento mayorista = motor.evaluar(reglas, TipoCliente.MAYORISTA, 1L, 1, HOY);

        assertThat(minorista.aplicados()).isEmpty();
        assertThat(mayorista.porcentajeTotal()).isEqualByComparingTo("5");
    }

    // ---------- Promociones y fechas ----------

    @Test
    @DisplayName("Promoción vencida o futura no aplica; vigente sí, incluyendo los días límite")
    void promocionesPorFecha() {
        ReglaPrecio vencida = promocion("Vencida", "12.00", HOY.minusDays(10), HOY.minusDays(1));
        ReglaPrecio futura = promocion("Futura", "12.00", HOY.plusDays(1), HOY.plusDays(10));
        ReglaPrecio ultimoDia = promocion("Último día", "12.00", HOY.minusDays(5), HOY);
        ReglaPrecio primerDia = promocion("Primer día", "12.00", HOY, HOY.plusDays(5));

        assertThat(motor.evaluar(List.of(vencida), TipoCliente.MINORISTA, 1L, 1, HOY).aplicados()).isEmpty();
        assertThat(motor.evaluar(List.of(futura), TipoCliente.MINORISTA, 1L, 1, HOY).aplicados()).isEmpty();
        assertThat(motor.evaluar(List.of(ultimoDia), TipoCliente.MINORISTA, 1L, 1, HOY).aplicados()).hasSize(1);
        assertThat(motor.evaluar(List.of(primerDia), TipoCliente.MINORISTA, 1L, 1, HOY).aplicados()).hasSize(1);
    }

    // ---------- Producto ----------

    @Test
    @DisplayName("Regla de un producto no aplica a otro; una regla general aplica a todos")
    void reglaPorProducto() {
        ReglaPrecio paraProducto1 = promocion("Solo producto 1", "10.00", HOY, HOY.plusDays(5));
        paraProducto1.setProducto(producto(1L));
        ReglaPrecio general = promocion("General", "3.00", HOY, HOY.plusDays(5));

        ResultadoDescuento enProducto1 = motor.evaluar(List.of(paraProducto1, general), TipoCliente.MINORISTA, 1L, 1, HOY);
        ResultadoDescuento enProducto2 = motor.evaluar(List.of(paraProducto1, general), TipoCliente.MINORISTA, 2L, 1, HOY);

        assertThat(enProducto1.porcentajeTotal()).isEqualByComparingTo("13");
        assertThat(enProducto2.porcentajeTotal()).isEqualByComparingTo("3");
    }

    // ---------- Combinaciones y tope ----------

    @Test
    @DisplayName("Las reglas acumulables se suman")
    void acumulablesSeSuman() {
        List<ReglaPrecio> reglas = List.of(
                tipoCliente("Mayorista", TipoCliente.MAYORISTA, "5.00"),
                promocion("Promo", "12.00", HOY.minusDays(1), HOY.plusDays(1)));

        ResultadoDescuento resultado = motor.evaluar(reglas, TipoCliente.MAYORISTA, 1L, 1, HOY);

        assertThat(resultado.aplicados()).hasSize(2);
        assertThat(resultado.porcentajeTotal()).isEqualByComparingTo("17");
        assertThat(resultado.topeAplicado()).isFalse();
    }

    @Test
    @DisplayName("La regla no acumulable ganadora se suma a las acumulables")
    void noAcumulableMasAcumulables() {
        List<ReglaPrecio> reglas = List.of(
                volumen("Volumen 50+", 50, "10.00", 2),
                tipoCliente("Mayorista", TipoCliente.MAYORISTA, "5.00"));

        ResultadoDescuento resultado = motor.evaluar(reglas, TipoCliente.MAYORISTA, 1L, 50, HOY);

        assertThat(resultado.aplicados()).hasSize(2);
        assertThat(resultado.porcentajeTotal()).isEqualByComparingTo("15");
    }

    @Test
    @DisplayName("El descuento total se recorta al tope máximo")
    void topeMaximo() {
        List<ReglaPrecio> reglas = List.of(
                volumen("Volumen 100+", 100, "15.00", 3),
                tipoCliente("Mayorista", TipoCliente.MAYORISTA, "5.00"),
                promocion("Promo", "12.00", HOY.minusDays(1), HOY.plusDays(1)));

        ResultadoDescuento resultado = motor.evaluar(reglas, TipoCliente.MAYORISTA, 1L, 100, HOY);

        // 15 + 5 + 12 = 32, pero el tope es 30
        assertThat(resultado.aplicados()).hasSize(3);
        assertThat(resultado.porcentajeTotal()).isEqualByComparingTo("30");
        assertThat(resultado.topeAplicado()).isTrue();
    }

    // ---------- Helpers ----------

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

    private ReglaPrecio promocion(String nombre, String porcentaje, LocalDate inicio, LocalDate fin) {
        ReglaPrecio regla = new ReglaPrecio();
        regla.setNombre(nombre);
        regla.setTipo(TipoRegla.PROMOCION);
        regla.setPorcentajeDescuento(new BigDecimal(porcentaje));
        regla.setFechaInicio(inicio);
        regla.setFechaFin(fin);
        regla.setPrioridad(1);
        regla.setAcumulable(true);
        return regla;
    }

    private Producto producto(Long id) {
        Producto producto = new Producto("Producto " + id, "SKU-" + id, new BigDecimal("100.00"));
        ReflectionTestUtils.setField(producto, "id", id);
        return producto;
    }
}
