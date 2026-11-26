package com.laespuma.lavadero.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Operaciones con montos en BigDecimal (nunca double, para no perder centavos).
final class Dinero {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private Dinero() {
    }

    static BigDecimal porcentaje(BigDecimal monto, BigDecimal porcentaje) {
        return monto.multiply(porcentaje).divide(CIEN);
    }

    // Marta no tiene monedas: 10.260 → 10.300.
    static BigDecimal redondearHaciaArriba(BigDecimal monto, BigDecimal multiplo) {
        return monto.divide(multiplo, 0, RoundingMode.CEILING).multiply(multiplo);
    }
}
