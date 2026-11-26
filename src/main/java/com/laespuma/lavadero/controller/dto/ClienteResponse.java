package com.laespuma.lavadero.controller.dto;

import com.laespuma.lavadero.domain.Cliente;
import com.laespuma.lavadero.domain.Vehiculo;

import java.util.List;

public record ClienteResponse(Long id, String nombre, String email, String telefono, boolean jubilado,
                              List<VehiculoResponse> vehiculos) {

    public static ClienteResponse de(Cliente cliente, List<Vehiculo> vehiculos) {
        return new ClienteResponse(cliente.getId(), cliente.getNombre(), cliente.getEmail(), cliente.getTelefono(),
                cliente.isJubilado(), vehiculos.stream().map(VehiculoResponse::de).toList());
    }
}
