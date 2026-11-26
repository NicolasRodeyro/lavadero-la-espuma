package com.laespuma.lavadero.domain;

import com.laespuma.lavadero.config.PropiedadesLavadero;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;

// Reglas de calendario de un turno. El orden importa: C13 espera "ya pasó" aunque sea lunes, y C08 "fuera de grilla" aunque no haya box.
@Component
public class ReglasHorario {

    private final PropiedadesLavadero.Agenda agenda;

    public ReglasHorario(PropiedadesLavadero propiedades) {
        this.agenda = propiedades.agenda();
    }

    public void validar(LocalDateTime inicio, LocalDateTime fin, LocalDateTime ahora) {
        if (inicio.isBefore(ahora)) {
            throw new ReglaNegocioException("HORARIO_PASADO", "No se puede reservar un turno en el pasado");
        }
        if (!agenda.diasAbiertos().contains(inicio.getDayOfWeek())) {
            throw new ReglaNegocioException("DIA_CERRADO", "El lavadero no abre ese día de la semana");
        }
        if (agenda.feriados().contains(inicio.toLocalDate())) {
            throw new ReglaNegocioException("FERIADO", "El lavadero no abre los feriados");
        }
        if (!estaEnLaGrilla(inicio.toLocalTime())) {
            throw new ReglaNegocioException("FUERA_DE_GRILLA",
                    "Los turnos empiezan cada " + agenda.minutosGrilla() + " minutos (:00, :15, :30, :45)");
        }
        if (inicio.toLocalTime().isBefore(agenda.apertura())) {
            throw new ReglaNegocioException("ANTES_DE_APERTURA", "El lavadero abre a las " + agenda.apertura());
        }
        // Terminar justo a la hora de cierre está permitido.
        if (!fin.toLocalDate().equals(inicio.toLocalDate()) || fin.toLocalTime().isAfter(agenda.cierre())) {
            throw new ReglaNegocioException("TERMINA_DESPUES_DEL_CIERRE",
                    "El turno tiene que terminar a más tardar a las " + agenda.cierre());
        }
    }

    private boolean estaEnLaGrilla(LocalTime hora) {
        return hora.getSecond() == 0 && hora.getNano() == 0
                && (hora.getHour() * 60 + hora.getMinute()) % agenda.minutosGrilla() == 0;
    }
}
