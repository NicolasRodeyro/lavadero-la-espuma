package com.laespuma.lavadero.domain;

import com.laespuma.lavadero.PropiedadesDePrueba;
import com.laespuma.lavadero.config.PropiedadesLavadero;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class CalculadoraPreciosTest {

    private static final LocalDate MARTES = LocalDate.of(2027, 3, 23);
    private static final LocalDate JUEVES = LocalDate.of(2027, 3, 25);
    private static final LocalDate VIERNES = LocalDate.of(2027, 3, 26);
    private static final LocalDate SABADO = LocalDate.of(2027, 3, 27);

    private final PropiedadesLavadero propiedades = PropiedadesDePrueba.desdeApplicationYml();
    private final CalculadoraPrecios calculadora = new CalculadoraPrecios(propiedades, new PoliticaSena(propiedades));

    @Test
    void sedanPagaElPrecioDeLista() {
        Vehiculo sedan = vehiculo(TipoVehiculo.SEDAN, false);

        assertThat(calculadora.cotizar(sedan, TipoServicio.EXTERIOR, SABADO, false).total()).isEqualByComparingTo("9500");
        assertThat(calculadora.cotizar(sedan, TipoServicio.INTERIOR, SABADO, false).total()).isEqualByComparingTo("12000");
        assertThat(calculadora.cotizar(sedan, TipoServicio.COMPLETO, SABADO, false).total()).isEqualByComparingTo("18000");
    }

    @Test
    void suvYCamionetaTienenRecargoSobreElPrecioDelSedan() {
        // camioneta exterior: 9.500 + 40% = 13.300
        assertThat(calculadora.cotizar(vehiculo(TipoVehiculo.CAMIONETA, false), TipoServicio.EXTERIOR, SABADO, false).total())
                .isEqualByComparingTo("13300");
        // SUV interior: 12.000 + 20% = 14.400
        assertThat(calculadora.cotizar(vehiculo(TipoVehiculo.SUV, false), TipoServicio.INTERIOR, SABADO, false).total())
                .isEqualByComparingTo("14400");
    }

    @Test
    void c15_completoDeSuvElSabado_total21600_sena6500_saldo15100() {
        Cotizacion cotizacion = calculadora.cotizar(vehiculo(TipoVehiculo.SUV, false), TipoServicio.COMPLETO, SABADO, false);

        assertThat(cotizacion.total()).isEqualByComparingTo("21600");
        assertThat(cotizacion.sena()).isEqualByComparingTo("6500"); // 30% = 6.480 → 6.500
        assertThat(cotizacion.saldo()).isEqualByComparingTo("15100");
    }

    @Test
    void c16_exteriorDeSuvDeJubiladaUnJueves_10300() {
        // 11.400 − 10% = 10.260 → redondeo hacia arriba a 10.300
        Cotizacion cotizacion = calculadora.cotizar(vehiculo(TipoVehiculo.SUV, true), TipoServicio.EXTERIOR, JUEVES, false);

        assertThat(cotizacion.total()).isEqualByComparingTo("10300");
    }

    @Test
    void c17_mismoPedidoElSabadoNoTieneDescuentoDeJubilado_11400() {
        Cotizacion cotizacion = calculadora.cotizar(vehiculo(TipoVehiculo.SUV, true), TipoServicio.EXTERIOR, SABADO, false);

        assertThat(cotizacion.total()).isEqualByComparingTo("11400");
    }

    @Test
    void elDescuentoDeJubiladoSoloValeDeMartesAJueves() {
        Vehiculo deJubilado = vehiculo(TipoVehiculo.SEDAN, true);

        // 9.500 − 10% = 8.550 → 8.600
        assertThat(calculadora.cotizar(deJubilado, TipoServicio.EXTERIOR, MARTES, false).total()).isEqualByComparingTo("8600");
        assertThat(calculadora.cotizar(deJubilado, TipoServicio.EXTERIOR, VIERNES, false).total()).isEqualByComparingTo("9500");
    }

    @Test
    void c18_lavadoGratisDeExteriorPagaCero() {
        Cotizacion cotizacion = calculadora.cotizar(vehiculo(TipoVehiculo.SEDAN, true), TipoServicio.EXTERIOR, SABADO, true);

        assertThat(cotizacion.total()).isEqualByComparingTo("0");
        assertThat(cotizacion.esLavadoGratis()).isTrue();
    }

    @Test
    void lavadoGratisConInteriorPagaLaDiferenciaConUnExterior() {
        // sedán interior 12.000 − exterior 9.500 = 2.500
        Cotizacion cotizacion = calculadora.cotizar(vehiculo(TipoVehiculo.SEDAN, false), TipoServicio.INTERIOR, SABADO, true);

        assertThat(cotizacion.descuentoLavadoGratis()).isEqualByComparingTo("9500");
        assertThat(cotizacion.total()).isEqualByComparingTo("2500");
    }

    @Test
    void lavadoGratisDeJubiladoDescuentaElExteriorConSuMismoDescuento() {
        // SUV completo jueves: 21.600 − 10% = 19.440 → 19.500; exterior SUV jueves: 10.300 → paga 9.200
        Cotizacion cotizacion = calculadora.cotizar(vehiculo(TipoVehiculo.SUV, true), TipoServicio.COMPLETO, JUEVES, true);

        assertThat(cotizacion.precioServicio()).isEqualByComparingTo("19500");
        assertThat(cotizacion.descuentoLavadoGratis()).isEqualByComparingTo("10300");
        assertThat(cotizacion.total()).isEqualByComparingTo("9200");
        assertThat(cotizacion.sena()).isEqualByComparingTo("2800"); // 30% de 9.200 = 2.760 → 2.800
    }

    @Test
    void soloElCompletoDeSuvYCamionetaLlevaSena() {
        // camioneta completo: 25.200 × 30% = 7.560 → 7.600
        assertThat(calculadora.cotizar(vehiculo(TipoVehiculo.CAMIONETA, false), TipoServicio.COMPLETO, SABADO, false).sena())
                .isEqualByComparingTo("7600");
        assertThat(calculadora.cotizar(vehiculo(TipoVehiculo.SEDAN, false), TipoServicio.COMPLETO, SABADO, false).sena())
                .isEqualByComparingTo("0");
        assertThat(calculadora.cotizar(vehiculo(TipoVehiculo.SUV, false), TipoServicio.INTERIOR, SABADO, false).sena())
                .isEqualByComparingTo("0");
    }

    private Vehiculo vehiculo(TipoVehiculo tipo, boolean jubilado) {
        Cliente cliente = new Cliente("Cliente", "cliente@mail.com", "111", jubilado);
        return new Vehiculo(cliente, "Modelo", "AA000AA", tipo);
    }
}
