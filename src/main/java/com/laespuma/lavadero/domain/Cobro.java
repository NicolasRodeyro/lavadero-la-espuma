package com.laespuma.lavadero.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Ingreso de efectivo por un turno (único medio de pago aceptado).
public class Cobro {

    private Long id;
    private final Turno turno;
    private final ConceptoCobro concepto;
    private final BigDecimal monto;
    private final LocalDateTime fecha;

    public Cobro(Turno turno, ConceptoCobro concepto, BigDecimal monto, LocalDateTime fecha) {
        this.turno = turno;
        this.concepto = concepto;
        this.monto = monto;
        this.fecha = fecha;
    }

    public Long getId() {
        return id;
    }

    public void asignarId(Long id) {
        this.id = id;
    }

    public Turno getTurno() {
        return turno;
    }

    public ConceptoCobro getConcepto() {
        return concepto;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
