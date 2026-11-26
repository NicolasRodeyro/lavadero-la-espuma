package com.laespuma.lavadero;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

// Reloj fijo en hora de Buenos Aires que el test puede mover ("ahora son las 18:16 del martes").
public class RelojDePrueba extends Clock {

    private static final ZoneId BUENOS_AIRES = ZoneId.of("America/Argentina/Buenos_Aires");

    private volatile Instant instante;

    public RelojDePrueba(LocalDateTime ahora) {
        ponerEn(ahora);
    }

    public void ponerEn(LocalDateTime ahora) {
        this.instante = ahora.atZone(BUENOS_AIRES).toInstant();
    }

    @Override
    public ZoneId getZone() {
        return BUENOS_AIRES;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return Clock.fixed(instante, zone);
    }

    @Override
    public Instant instant() {
        return instante;
    }
}
