package com.laespuma.lavadero.domain;

// "Completado" (RF-10) y "finalizado" (RF-06) son el mismo estado: FINALIZADO.
public enum EstadoTurno {
    PENDIENTE,
    EN_PROCESO,
    FINALIZADO,
    AUSENTE,
    CANCELADO
}
