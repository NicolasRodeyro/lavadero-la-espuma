package com.laespuma.lavadero.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class VehiculoTest {

    @Test
    void normalizaLaMatriculaSinEspaciosYEnMayusculas() {
        Vehiculo vehiculo = new Vehiculo(new Cliente("Ana", "ana@mail.com", "111", false),
                "Gol", " ab 123 cd ", TipoVehiculo.SEDAN);

        assertThat(vehiculo.getMatricula()).isEqualTo("AB123CD");
    }
}
