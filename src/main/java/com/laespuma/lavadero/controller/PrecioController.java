package com.laespuma.lavadero.controller;

import com.laespuma.lavadero.controller.dto.CotizacionResponse;
import com.laespuma.lavadero.domain.TipoServicio;
import com.laespuma.lavadero.service.ServicioTurnos;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/precios")
@Tag(name = "Precios")
public class PrecioController {

    private final ServicioTurnos servicioTurnos;

    public PrecioController(ServicioTurnos servicioTurnos) {
        this.servicioTurnos = servicioTurnos;
    }

    @GetMapping
    @Operation(summary = "Consultar precio, seña y saldo",
            description = "Incluye el descuento de jubilado según el día y el lavado gratis si al cliente le toca.")
    public CotizacionResponse cotizar(@RequestParam Long vehiculoId, @RequestParam TipoServicio servicio,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return CotizacionResponse.de(servicioTurnos.cotizar(vehiculoId, servicio, fecha));
    }
}
