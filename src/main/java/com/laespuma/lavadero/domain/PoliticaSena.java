package com.laespuma.lavadero.domain;

import com.laespuma.lavadero.config.PropiedadesLavadero;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Cuándo corresponde seña, cuánto es, hasta cuándo se puede pagar y si se devuelve al cancelar.
@Component
public class PoliticaSena {

    private final PropiedadesLavadero.Sena sena;
    private final BigDecimal redondeo;

    public PoliticaSena(PropiedadesLavadero propiedades) {
        this.sena = propiedades.sena();
        this.redondeo = propiedades.precios().redondeo();
    }

    public boolean corresponde(TipoServicio servicio, TipoVehiculo tipoVehiculo) {
        return sena.servicios().contains(servicio) && sena.tiposVehiculo().contains(tipoVehiculo);
    }

    // Porcentaje de lo que termina pagando (ya con descuentos), redondeado hacia arriba.
    public BigDecimal monto(BigDecimal total) {
        return Dinero.redondearHaciaArriba(Dinero.porcentaje(total, sena.porcentaje()), redondeo);
    }

    // En el local se paga en el momento; por la app, lo que ocurra primero: 24 h o el inicio del turno.
    public LocalDateTime vencimiento(OrigenReserva origen, LocalDateTime creadoEn, LocalDateTime inicio) {
        if (origen == OrigenReserva.LOCAL) {
            return creadoEn;
        }
        LocalDateTime plazo = creadoEn.plusHours(sena.horasParaPagarReservaApp());
        return plazo.isBefore(inicio) ? plazo : inicio;
    }

    // Avisar con 2 h justas todavía cuenta para la devolución.
    public boolean seDevuelve(LocalDateTime ahora, LocalDateTime inicio) {
        return !ahora.isAfter(inicio.minusHours(sena.horasAnticipacionDevolucion()));
    }
}
