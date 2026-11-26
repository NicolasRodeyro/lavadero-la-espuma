package com.laespuma.lavadero.service;

import com.laespuma.lavadero.domain.Cliente;
import com.laespuma.lavadero.domain.ReglaNegocioException;
import com.laespuma.lavadero.domain.TipoVehiculo;
import com.laespuma.lavadero.domain.Vehiculo;
import com.laespuma.lavadero.repository.ClienteRepository;
import com.laespuma.lavadero.repository.VehiculoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServicioClientes {

    private final ClienteRepository clientes;
    private final VehiculoRepository vehiculos;

    public ServicioClientes(ClienteRepository clientes, VehiculoRepository vehiculos) {
        this.clientes = clientes;
        this.vehiculos = vehiculos;
    }

    public Cliente crear(String nombre, String email, String telefono, boolean jubilado) {
        return clientes.guardar(new Cliente(nombre, email, telefono, jubilado));
    }

    public List<Cliente> listar() {
        return clientes.listar();
    }

    public Cliente buscar(Long clienteId) {
        return clientes.buscarPorId(clienteId).orElseThrow(() -> new NoEncontradoException("cliente", clienteId));
    }

    public List<Vehiculo> vehiculosDe(Long clienteId) {
        return vehiculos.listarPorCliente(clienteId);
    }

    // synchronized: dos altas simultáneas de la misma patente no pueden pasar las dos el control de duplicado.
    public synchronized Vehiculo agregarVehiculo(Long clienteId, String modelo, String matricula, TipoVehiculo tipo) {
        Cliente cliente = buscar(clienteId);
        if (vehiculos.buscarPorMatricula(matricula).isPresent()) {
            throw new ReglaNegocioException("MATRICULA_DUPLICADA",
                    "Ya existe un vehículo con la matrícula " + Vehiculo.normalizarMatricula(matricula));
        }
        return vehiculos.guardar(new Vehiculo(cliente, modelo, matricula, tipo));
    }
}
