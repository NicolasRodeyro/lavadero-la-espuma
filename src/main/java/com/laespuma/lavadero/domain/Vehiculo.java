package com.laespuma.lavadero.domain;

public class Vehiculo {

    private Long id;
    private final Cliente cliente;
    private final String modelo;
    private final String matricula;
    private final TipoVehiculo tipo;

    public Vehiculo(Cliente cliente, String modelo, String matricula, TipoVehiculo tipo) {
        this.cliente = cliente;
        this.modelo = modelo;
        this.matricula = normalizarMatricula(matricula);
        this.tipo = tipo;
    }

    // "AB 123 CD" y "ab123cd" son la misma patente.
    public static String normalizarMatricula(String matricula) {
        return matricula.replaceAll("\s+", "").toUpperCase();
    }

    public Long getId() {
        return id;
    }

    public void asignarId(Long id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getModelo() {
        return modelo;
    }

    public String getMatricula() {
        return matricula;
    }

    public TipoVehiculo getTipo() {
        return tipo;
    }
}
