package com.laespuma.lavadero.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.laespuma.lavadero.EscenarioLavadero;
import com.laespuma.lavadero.RelojDePrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Clock;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prueba la API de punta a punta (HTTP → servicio → dominio → repositorio) con el reloj fijo.
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegracionTest {

    @TestConfiguration
    static class RelojFijo {
        @Bean
        @Primary
        RelojDePrueba relojDePrueba() {
            return new RelojDePrueba(EscenarioLavadero.LUNES_22_10HS);
        }
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private Clock reloj;

    @BeforeEach
    void volverAlLunes() {
        ((RelojDePrueba) reloj).ponerEn(EscenarioLavadero.LUNES_22_10HS);
    }

    @Test
    void circuitoCompletoDeUnCompletoDeSuvConSena() throws Exception {
        long clienteId = crearCliente("Ana", "ana@mail.com");
        long vehiculoId = crearVehiculo(clienteId, "AK 666 VW", "SUV");

        mvc.perform(get("/api/precios").param("vehiculoId", String.valueOf(vehiculoId))
                        .param("servicio", "COMPLETO").param("fecha", "2027-03-27"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(21600))
                .andExpect(jsonPath("$.sena").value(6500))
                .andExpect(jsonPath("$.saldo").value(15100));

        JsonNode turno = leer(reservar(vehiculoId, "COMPLETO", "2027-03-27T10:00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.estadoSena").value("PAGADA"))
                .andExpect(jsonPath("$.precio").value(21600)));
        long turnoId = turno.get("id").asLong();

        mvc.perform(post("/api/turnos/{id}/cobros", turnoId))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.regla").value("TURNO_NO_FINALIZADO"))
                .andExpect(jsonPath("$.status").value(422));

        ((RelojDePrueba) reloj).ponerEn(LocalDateTime.of(2027, 3, 27, 10, 5));
        mvc.perform(post("/api/turnos/{id}/iniciar", turnoId)).andExpect(jsonPath("$.estado").value("EN_PROCESO"));
        ((RelojDePrueba) reloj).ponerEn(LocalDateTime.of(2027, 3, 27, 11, 0));
        mvc.perform(post("/api/turnos/{id}/finalizar", turnoId)).andExpect(jsonPath("$.estado").value("FINALIZADO"));

        mvc.perform(post("/api/turnos/{id}/cobros", turnoId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.concepto").value("SALDO"))
                .andExpect(jsonPath("$.monto").value(15100))
                .andExpect(jsonPath("$.fecha").value("2027-03-27T11:00:00"));

        mvc.perform(get("/api/turnos/{id}/cobros", turnoId))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].concepto").value("SENA"));
    }

    @Test
    void elClienteSeDevuelveConSusVehiculos() throws Exception {
        long clienteId = crearCliente("Beto", "beto@mail.com");
        crearVehiculo(clienteId, "ab 123 cd", "SEDAN");
        crearVehiculo(clienteId, "AD 789 HJ", "SEDAN");

        mvc.perform(get("/api/clientes/{id}", clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehiculos.length()").value(2))
                .andExpect(jsonPath("$.vehiculos[0].matricula").value("AB123CD"));
    }

    @Test
    void unCorreoInvalidoDevuelve400ConElCampo() throws Exception {
        mvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"email\":\"no-es-un-correo\",\"telefono\":\"111\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.email").value("el correo no tiene un formato válido"));
    }

    @Test
    void unaMatriculaVaciaDevuelve400() throws Exception {
        long clienteId = crearCliente("Caro", "caro@mail.com");

        mvc.perform(post("/api/clientes/{id}/vehiculos", clienteId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"modelo\":\"Gol\",\"matricula\":\"  \",\"tipo\":\"SEDAN\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.matricula").value("la matrícula no puede estar vacía"));
    }

    @Test
    void unaMotoSeRechaza() throws Exception {
        long clienteId = crearCliente("Dani", "dani@mail.com");

        mvc.perform(post("/api/clientes/{id}/vehiculos", clienteId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"modelo\":\"Honda\",\"matricula\":\"A123BCD\",\"tipo\":\"MOTO\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unaMatriculaRepetidaSeRechaza() throws Exception {
        long clienteId = crearCliente("Eli", "eli@mail.com");
        crearVehiculo(clienteId, "AE 111 KL", "SUV");

        mvc.perform(post("/api/clientes/{id}/vehiculos", clienteId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"modelo\":\"Otro\",\"matricula\":\"AE111KL\",\"tipo\":\"SUV\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.regla").value("MATRICULA_DUPLICADA"));
    }

    @Test
    void unTurnoEnElPasadoSeRechazaConLaRegla() throws Exception {
        long vehiculoId = crearVehiculo(crearCliente("Fede", "fede@mail.com"), "AH 444 RS", "SEDAN");

        reservar(vehiculoId, "EXTERIOR", "2027-03-22T09:45")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.regla").value("HORARIO_PASADO"))
                .andExpect(jsonPath("$.type").value("https://lavadero-la-espuma/errores/HORARIO_PASADO"));
    }

    @Test
    void unRecursoInexistenteDevuelve404() throws Exception {
        mvc.perform(get("/api/clientes/{id}", 9999)).andExpect(status().isNotFound());
        mvc.perform(post("/api/turnos/{id}/cobros", 9999)).andExpect(status().isNotFound());
    }

    private long crearCliente(String nombre, String email) throws Exception {
        String cuerpo = "{\"nombre\":\"%s\",\"email\":\"%s\",\"telefono\":\"11-5555-0000\",\"jubilado\":false}"
                .formatted(nombre, email);
        return leer(mvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated())).get("id").asLong();
    }

    private long crearVehiculo(long clienteId, String matricula, String tipo) throws Exception {
        String cuerpo = "{\"modelo\":\"Modelo\",\"matricula\":\"%s\",\"tipo\":\"%s\"}".formatted(matricula, tipo);
        return leer(mvc.perform(post("/api/clientes/{id}/vehiculos", clienteId)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated())).get("id").asLong();
    }

    private ResultActions reservar(long vehiculoId, String servicio, String fechaHora) throws Exception {
        String cuerpo = "{\"vehiculoId\":%d,\"servicio\":\"%s\",\"fechaHora\":\"%s\"}"
                .formatted(vehiculoId, servicio, fechaHora);
        return mvc.perform(post("/api/turnos").contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private JsonNode leer(ResultActions resultado) throws Exception {
        return json.readTree(resultado.andReturn().getResponse().getContentAsString());
    }
}
