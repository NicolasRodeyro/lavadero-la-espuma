package com.laespuma.lavadero.controller.dto;

import com.laespuma.lavadero.domain.OrigenReserva;
import com.laespuma.lavadero.domain.TipoServicio;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

// origen es opcional: si no viene, se asume una reserva hecha en el local.
public record TurnoRequest(
        @NotNull(message = "el vehículo es obligatorio") Long vehiculoId,
        @NotNull(message = "el servicio es obligatorio (EXTERIOR, INTERIOR o COMPLETO)") TipoServicio servicio,
        @NotNull(message = "la fecha y hora es obligatoria") LocalDateTime fechaHora,
        OrigenReserva origen) {

    public OrigenReserva origenOLocal() {
        return origen == null ? OrigenReserva.LOCAL : origen;
    }
}
