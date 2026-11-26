package com.laespuma.lavadero.controller;

import com.laespuma.lavadero.controller.dto.CobroResponse;
import com.laespuma.lavadero.controller.dto.TurnoRequest;
import com.laespuma.lavadero.controller.dto.TurnoResponse;
import com.laespuma.lavadero.service.ServicioTurnos;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/turnos")
@Tag(name = "Turnos y cobros")
public class TurnoController {

    private final ServicioTurnos servicioTurnos;

    public TurnoController(ServicioTurnos servicioTurnos) {
        this.servicioTurnos = servicioTurnos;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Reservar un turno",
            description = "Si la reserva es en el local (por defecto) y lleva seña, la seña se cobra en el momento.")
    public TurnoResponse reservar(@Valid @RequestBody TurnoRequest pedido) {
        return TurnoResponse.de(servicioTurnos.reservar(pedido.vehiculoId(), pedido.servicio(), pedido.fechaHora(),
                pedido.origenOLocal()));
    }

    @GetMapping
    @Operation(summary = "Agenda de un día")
    public List<TurnoResponse> listarPorFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return servicioTurnos.listarPorFecha(fecha).stream().map(TurnoResponse::de).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un turno")
    public TurnoResponse buscar(@PathVariable Long id) {
        return TurnoResponse.de(servicioTurnos.buscar(id));
    }

    @PostMapping("/{id}/sena")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar el pago de la seña (reservas por la app)")
    public CobroResponse pagarSena(@PathVariable Long id) {
        return CobroResponse.de(servicioTurnos.pagarSena(id));
    }

    @PostMapping("/{id}/iniciar")
    @Operation(summary = "El auto llegó y empieza el lavado")
    public TurnoResponse iniciar(@PathVariable Long id) {
        return TurnoResponse.de(servicioTurnos.iniciar(id));
    }

    @PostMapping("/{id}/finalizar")
    @Operation(summary = "Terminó el lavado")
    public TurnoResponse finalizar(@PathVariable Long id) {
        return TurnoResponse.de(servicioTurnos.finalizar(id));
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar un turno pendiente",
            description = "Con 2 h o más de anticipación la seña se devuelve; con menos, se pierde.")
    public TurnoResponse cancelar(@PathVariable Long id) {
        return TurnoResponse.de(servicioTurnos.cancelar(id));
    }

    @PostMapping("/{id}/cobros")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cobrar un turno finalizado",
            description = "Cobra en efectivo el saldo: precio congelado menos la seña pagada.")
    public CobroResponse cobrar(@PathVariable Long id) {
        return CobroResponse.de(servicioTurnos.cobrar(id));
    }

    @GetMapping("/{id}/cobros")
    @Operation(summary = "Cobros de un turno (seña y saldo)")
    public List<CobroResponse> listarCobros(@PathVariable Long id) {
        return servicioTurnos.listarCobros(id).stream().map(CobroResponse::de).toList();
    }
}
