package com.laespuma.lavadero.config;

import com.laespuma.lavadero.domain.TipoServicio;
import com.laespuma.lavadero.domain.TipoVehiculo;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.Set;

// Reglas del negocio que cambian seguido; se leen de application.yml (prefijo "lavadero").
@ConfigurationProperties(prefix = "lavadero")
public record PropiedadesLavadero(
        ZoneId zonaHoraria,
        Agenda agenda,
        Map<TipoServicio, Servicio> servicios,
        Precios precios,
        Sena sena,
        Fidelidad fidelidad) {

    public record Agenda(
            LocalTime apertura,
            LocalTime cierre,
            Set<DayOfWeek> diasAbiertos,
            int minutosGrilla,
            int boxes,
            int lavadores,
            int minutosToleranciaAusente,
            Set<LocalDate> feriados) {
    }

    public record Servicio(int duracionMinutos, int lavadores) {
    }

    public record Precios(
            Map<TipoServicio, BigDecimal> baseSedan,
            Map<TipoVehiculo, BigDecimal> recargoPorcentaje,
            BigDecimal descuentoJubiladoPorcentaje,
            Set<DayOfWeek> diasDescuentoJubilado,
            BigDecimal redondeo) {
    }

    public record Sena(
            BigDecimal porcentaje,
            Set<TipoServicio> servicios,
            Set<TipoVehiculo> tiposVehiculo,
            int horasParaPagarReservaApp,
            int horasAnticipacionDevolucion) {
    }

    public record Fidelidad(int lavadosParaPremio) {
    }
}
