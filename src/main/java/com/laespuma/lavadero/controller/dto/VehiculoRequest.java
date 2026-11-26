package com.laespuma.lavadero.controller.dto;

import com.laespuma.lavadero.domain.TipoVehiculo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// tipo solo admite SEDAN, SUV o CAMIONETA: una moto se rechaza al leer el pedido.
public record VehiculoRequest(
        @NotBlank(message = "el modelo es obligatorio") String modelo,
        @NotBlank(message = "la matrícula no puede estar vacía") String matricula,
        @NotNull(message = "el tipo es obligatorio (SEDAN, SUV o CAMIONETA)") TipoVehiculo tipo) {
}
