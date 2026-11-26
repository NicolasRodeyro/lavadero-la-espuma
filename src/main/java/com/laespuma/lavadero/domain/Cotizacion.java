package com.laespuma.lavadero.domain;

import java.math.BigDecimal;

// Resultado del cálculo de precio de un turno; se congela en el turno al reservar.
public record Cotizacion(
        BigDecimal precioServicio,
        BigDecimal descuentoLavadoGratis,
        BigDecimal total,
        BigDecimal sena) {

    public BigDecimal saldo() {
        return total.subtract(sena);
    }

    public boolean esLavadoGratis() {
        return descuentoLavadoGratis.signum() > 0;
    }
}
