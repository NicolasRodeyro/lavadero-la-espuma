package com.laespuma.lavadero.controller;

import com.laespuma.lavadero.controller.dto.ClienteRequest;
import com.laespuma.lavadero.controller.dto.ClienteResponse;
import com.laespuma.lavadero.controller.dto.VehiculoRequest;
import com.laespuma.lavadero.controller.dto.VehiculoResponse;
import com.laespuma.lavadero.domain.Cliente;
import com.laespuma.lavadero.service.ServicioClientes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Clientes y vehículos")
public class ClienteController {

    private final ServicioClientes servicioClientes;

    public ClienteController(ServicioClientes servicioClientes) {
        this.servicioClientes = servicioClientes;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un cliente")
    public ClienteResponse crear(@Valid @RequestBody ClienteRequest pedido) {
        Cliente cliente = servicioClientes.crear(pedido.nombre(), pedido.email(), pedido.telefono(), pedido.jubilado());
        return ClienteResponse.de(cliente, List.of());
    }

    @GetMapping
    @Operation(summary = "Listar los clientes")
    public List<ClienteResponse> listar() {
        return servicioClientes.listar().stream()
                .map(c -> ClienteResponse.de(c, servicioClientes.vehiculosDe(c.getId())))
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un cliente con sus vehículos")
    public ClienteResponse buscar(@PathVariable Long id) {
        return ClienteResponse.de(servicioClientes.buscar(id), servicioClientes.vehiculosDe(id));
    }

    @PostMapping("/{id}/vehiculos")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un vehículo y asociarlo al cliente")
    public VehiculoResponse agregarVehiculo(@PathVariable Long id, @Valid @RequestBody VehiculoRequest pedido) {
        return VehiculoResponse.de(
                servicioClientes.agregarVehiculo(id, pedido.modelo(), pedido.matricula(), pedido.tipo()));
    }
}
