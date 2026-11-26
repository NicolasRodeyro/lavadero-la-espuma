package com.laespuma.lavadero.domain;

import com.laespuma.lavadero.config.PropiedadesLavadero;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class CalculadoraPrecios {

    private final PropiedadesLavadero.Precios precios;
    private final PoliticaSena politicaSena;

    public CalculadoraPrecios(PropiedadesLavadero propiedades, PoliticaSena politicaSena) {
        this.precios = propiedades.precios();
        this.politicaSena = politicaSena;
    }

    // El lavado gratis descuenta lo que sale un exterior de ese auto ese día; si pidió exterior, paga 0.
    public Cotizacion cotizar(Vehiculo vehiculo, TipoServicio servicio, LocalDate fecha, boolean lavadoGratis) {
        BigDecimal precioServicio = precioServicio(vehiculo, servicio, fecha);
        BigDecimal descuentoLavadoGratis = lavadoGratis
                ? precioServicio(vehiculo, TipoServicio.EXTERIOR, fecha).min(precioServicio)
                : BigDecimal.ZERO;
        BigDecimal total = precioServicio.subtract(descuentoLavadoGratis);
        BigDecimal sena = politicaSena.corresponde(servicio, vehiculo.getTipo())
                ? politicaSena.monto(total)
                : BigDecimal.ZERO;
        return new Cotizacion(precioServicio, descuentoLavadoGratis, total, sena);
    }

    // Primero el recargo por tipo de vehículo, después el descuento de jubilado, y al final el redondeo.
    private BigDecimal precioServicio(Vehiculo vehiculo, TipoServicio servicio, LocalDate fecha) {
        BigDecimal base = precios.baseSedan().get(servicio);
        BigDecimal recargo = precios.recargoPorcentaje().get(vehiculo.getTipo());
        BigDecimal precio = base.add(Dinero.porcentaje(base, recargo));
        if (correspondeDescuentoJubilado(vehiculo.getCliente(), fecha)) {
            precio = precio.subtract(Dinero.porcentaje(precio, precios.descuentoJubiladoPorcentaje()));
        }
        return Dinero.redondearHaciaArriba(precio, precios.redondeo());
    }

    // El día que cuenta es el del turno, no el día en que se reservó.
    private boolean correspondeDescuentoJubilado(Cliente cliente, LocalDate fecha) {
        return cliente.isJubilado() && precios.diasDescuentoJubilado().contains(fecha.getDayOfWeek());
    }
}
