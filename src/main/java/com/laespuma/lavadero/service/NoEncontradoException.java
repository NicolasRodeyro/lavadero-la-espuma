package com.laespuma.lavadero.service;

// El recurso pedido (cliente, vehículo, turno) no existe; se responde 404.
public class NoEncontradoException extends RuntimeException {

    public NoEncontradoException(String recurso, Long id) {
        super("No existe " + recurso + " con id " + id);
    }
}
