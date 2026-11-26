package com.laespuma.lavadero.domain;

// Una regla del negocio impide la operación; "regla" es un código estable para el cliente de la API.
public class ReglaNegocioException extends RuntimeException {

    private final String regla;

    public ReglaNegocioException(String regla, String mensaje) {
        super(mensaje);
        this.regla = regla;
    }

    public String getRegla() {
        return regla;
    }
}
