package com.laespuma.lavadero.domain;

import com.laespuma.lavadero.config.PropiedadesLavadero;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

// Un auto, un turno por día; y en cada instante los turnos no pueden superar los boxes ni los lavadores.
@Component
public class ReglasDisponibilidad {

    private final PropiedadesLavadero.Agenda agenda;

    public ReglasDisponibilidad(PropiedadesLavadero propiedades) {
        this.agenda = propiedades.agenda();
    }

    public void validar(Turno nuevo, List<Turno> turnosDelDia) {
        validarUnTurnoPorDia(nuevo, turnosDelDia);
        validarCapacidad(nuevo, turnosDelDia);
    }

    // Un turno cancelado no cuenta: el auto puede volver a reservar ese día.
    private void validarUnTurnoPorDia(Turno nuevo, List<Turno> turnosDelDia) {
        boolean yaTieneTurno = turnosDelDia.stream()
                .anyMatch(t -> t.getEstado() != EstadoTurno.CANCELADO
                        && t.getVehiculo().getMatricula().equals(nuevo.getVehiculo().getMatricula()));
        if (yaTieneTurno) {
            throw new ReglaNegocioException("UN_TURNO_POR_DIA",
                    "El vehículo " + nuevo.getVehiculo().getMatricula() + " ya tiene un turno ese día");
        }
    }

    // La ocupación solo sube cuando empieza un turno: alcanza con revisar el inicio del nuevo y el de cada turno que se le superpone.
    private void validarCapacidad(Turno nuevo, List<Turno> turnosDelDia) {
        List<Turno> superpuestos = turnosDelDia.stream()
                .filter(Turno::ocupaLugar)
                .filter(t -> t.seSuperponeCon(nuevo))
                .toList();
        List<LocalDateTime> instantes = Stream.concat(Stream.of(nuevo.getInicio()),
                        superpuestos.stream().map(Turno::getInicio).filter(i -> i.isAfter(nuevo.getInicio())))
                .sorted()
                .toList();

        for (LocalDateTime instante : instantes) {
            List<Turno> enCurso = superpuestos.stream()
                    .filter(t -> !t.getInicio().isAfter(instante) && t.getFin().isAfter(instante))
                    .toList();
            int boxes = enCurso.size() + 1;
            int lavadores = enCurso.stream().mapToInt(Turno::getLavadores).sum() + nuevo.getLavadores();
            if (boxes > agenda.boxes()) {
                throw new ReglaNegocioException("SIN_BOX_LIBRE", "No hay box libre a las " + instante.toLocalTime());
            }
            if (lavadores > agenda.lavadores()) {
                throw new ReglaNegocioException("SIN_LAVADORES",
                        "No hay lavadores suficientes a las " + instante.toLocalTime());
            }
        }
    }
}
