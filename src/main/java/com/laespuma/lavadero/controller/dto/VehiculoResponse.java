package com.laespuma.lavadero.controller.dto;

import com.laespuma.lavadero.domain.TipoVehiculo;
import com.laespuma.lavadero.domain.Vehiculo;

public record VehiculoResponse(Long id, Long clienteId, String modelo, String matricula, TipoVehiculo tipo) {

    public static VehiculoResponse de(Vehiculo vehiculo) {
        return new VehiculoResponse(vehiculo.getId(), vehiculo.getCliente().getId(), vehiculo.getModelo(),
                vehiculo.getMatricula(), vehiculo.getTipo());
    }
}
