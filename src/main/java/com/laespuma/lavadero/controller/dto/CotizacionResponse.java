package com.laespuma.lavadero.controller.dto;

import com.laespuma.lavadero.domain.Cotizacion;

import java.math.BigDecimal;

public record CotizacionResponse(BigDecimal precioServicio, BigDecimal descuentoLavadoGratis, BigDecimal total,
                                 BigDecimal sena, BigDecimal saldo) {

    public static CotizacionResponse de(Cotizacion cotizacion) {
        return new CotizacionResponse(cotizacion.precioServicio(), cotizacion.descuentoLavadoGratis(),
                cotizacion.total(), cotizacion.sena(), cotizacion.saldo());
    }
}
