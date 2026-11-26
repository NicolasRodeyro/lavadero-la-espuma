package com.laespuma.lavadero.controller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ClienteRequest(
        @NotBlank(message = "el nombre es obligatorio") String nombre,
        @NotBlank(message = "el correo es obligatorio") @Email(message = "el correo no tiene un formato válido") String email,
        @NotBlank(message = "el teléfono es obligatorio") String telefono,
        boolean jubilado) {
}
