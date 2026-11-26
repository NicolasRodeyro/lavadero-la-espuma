package com.laespuma.lavadero.domain;

import com.laespuma.lavadero.config.PropiedadesLavadero;
import org.springframework.stereotype.Component;

import java.util.List;

// Cada 5 lavados finalizados del cliente (todos sus autos), el siguiente tiene un exterior gratis.
@Component
public class ProgramaFidelidad {

    private final int lavadosParaPremio;

    public ProgramaFidelidad(PropiedadesLavadero propiedades) {
        this.lavadosParaPremio = propiedades.fidelidad().lavadosParaPremio();
    }

    // El lavado gratis no suma para la vuelta siguiente; un premio cancelado o ausente se puede volver a usar.
    public boolean tienePremio(List<Turno> turnosDelCliente) {
        long lavadosQueCuentan = turnosDelCliente.stream()
                .filter(t -> t.getEstado() == EstadoTurno.FINALIZADO && !t.isLavadoGratis())
                .count();
        long premiosUsados = turnosDelCliente.stream()
                .filter(t -> t.isLavadoGratis()
                        && t.getEstado() != EstadoTurno.CANCELADO
                        && t.getEstado() != EstadoTurno.AUSENTE)
                .count();
        return lavadosQueCuentan >= lavadosParaPremio * (premiosUsados + 1);
    }
}
