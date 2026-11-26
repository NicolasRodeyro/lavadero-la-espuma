package com.laespuma.lavadero.controller.dto;

import com.laespuma.lavadero.domain.Cobro;
import com.laespuma.lavadero.domain.ConceptoCobro;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CobroResponse(Long id, Long turnoId, ConceptoCobro concepto, BigDecimal monto, LocalDateTime fecha) {

    public static CobroResponse de(Cobro cobro) {
        return new CobroResponse(cobro.getId(), cobro.getTurno().getId(), cobro.getConcepto(), cobro.getMonto(),
                cobro.getFecha());
    }
}
