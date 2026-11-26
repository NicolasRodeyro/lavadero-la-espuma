package com.laespuma.lavadero.domain;

public class Cliente {

    private Long id;
    private final String nombre;
    private final String email;
    private final String telefono;
    // El descuento de jubilado es del cliente: vale para cualquiera de sus autos.
    private final boolean jubilado;

    public Cliente(String nombre, String email, String telefono, boolean jubilado) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.jubilado = jubilado;
    }

    public Long getId() {
        return id;
    }

    public void asignarId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public boolean isJubilado() {
        return jubilado;
    }
}
