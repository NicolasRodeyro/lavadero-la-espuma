package com.laespuma.lavadero.config;

import com.laespuma.lavadero.service.ServicioTurnos;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

// Marta no mira el reloj: cada minuto el sistema marca ausentes aunque nadie use la API.
@Configuration
@EnableScheduling
public class TareasProgramadas {

    private final ServicioTurnos servicioTurnos;

    public TareasProgramadas(ServicioTurnos servicioTurnos) {
        this.servicioTurnos = servicioTurnos;
    }

    @Scheduled(cron = "0 * * * * *")
    public void actualizarEstadosDeTurnos() {
        servicioTurnos.actualizarEstados();
    }
}
