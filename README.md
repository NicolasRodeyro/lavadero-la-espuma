# Lavadero La Espuma — API REST

API para registrar clientes, vehículos, turnos de lavado y cobros del Lavadero La Espuma. Está hecha en Java 21 con Spring Boot 3.5 y guarda los datos en memoria.

- Las reglas del negocio, los supuestos, las contradicciones entre fuentes y los 19 casos están en [DECISIONES.md](DECISIONES.md).
- El diagrama de clases está en [docs/diagrama-clases.png](docs/diagrama-clases.png); su fuente PlantUML es `docs/diagrama-clases.puml`.

## Requisitos

- **JDK 21** o superior. `JAVA_HOME` tiene que apuntar a ese JDK.
- No hace falta instalar Maven: el repositorio trae el wrapper (`mvnw` / `mvnw.cmd`).

## Compilar, probar y correr

| Acción | Linux / macOS | Windows |
|---|---|---|
| Correr todos los tests | `./mvnw test` | `mvnw.cmd test` |
| Correr solo los 19 casos del enunciado | `./mvnw test -Dtest=CasosEnunciadoTest` | `mvnw.cmd test -Dtest=CasosEnunciadoTest` |
| Levantar la API (puerto 8080) | `./mvnw spring-boot:run` | `mvnw.cmd spring-boot:run` |

Para generar el jar y correrlo directamente:

```bash
./mvnw package
java -jar target/lavadero-la-espuma-0.1.0.jar
```

- **Swagger UI**: http://localhost:8080/swagger-ui.html. Desde ahí se pueden probar todos los endpoints.
- **OpenAPI (JSON)**: http://localhost:8080/v3/api-docs.

## Configuración

Todo lo que cambia seguido está en `src/main/resources/application.yml`, bajo `lavadero:`. Se puede modificar sin tocar el código:

- horario de atención, días abiertos y grilla;
- boxes y lavadores;
- duración de cada servicio y cuántos lavadores usa;
- precios base y recargos por tipo de vehículo;
- descuento de jubilado;
- seña y plazos;
- cantidad de lavados para el lavado gratis;
- feriados.

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/clientes` | Crear cliente |
| GET | `/api/clientes` | Listar clientes (con sus vehículos) |
| GET | `/api/clientes/{id}` | Obtener cliente |
| POST | `/api/clientes/{id}/vehiculos` | Crear vehículo del cliente |
| POST | `/api/turnos` | Reservar turno (`origen`: `LOCAL` por defecto, o `APP`) |
| GET | `/api/turnos?fecha=AAAA-MM-DD` | Agenda de un día |
| GET | `/api/turnos/{id}` | Obtener turno |
| POST | `/api/turnos/{id}/sena` | Pagar la seña (reservas por la app) |
| POST | `/api/turnos/{id}/iniciar` | Empezar el lavado |
| POST | `/api/turnos/{id}/finalizar` | Terminar el lavado |
| POST | `/api/turnos/{id}/cancelar` | Cancelar (con 2 h o más de aviso, devuelve la seña) |
| POST | `/api/turnos/{id}/cobros` | Cobrar el saldo de un turno finalizado |
| GET | `/api/turnos/{id}/cobros` | Cobros de un turno |
| GET | `/api/precios?vehiculoId=&servicio=&fecha=` | Consultar precio, seña y saldo |

## Ejemplos con curl

Los ejemplos usan sintaxis de bash. En PowerShell, usá `curl.exe` y escapá las comillas del JSON (o probalos desde Swagger UI).

```bash
# 1. Crear un cliente jubilado
curl -X POST localhost:8080/api/clientes -H "Content-Type: application/json" \
  -d '{"nombre":"Ana Pérez","email":"ana@mail.com","telefono":"11-5555-0000","jubilado":true}'

# 2. Agregarle una SUV
curl -X POST localhost:8080/api/clientes/1/vehiculos -H "Content-Type: application/json" \
  -d '{"modelo":"EcoSport","matricula":"AE 111 KL","tipo":"SUV"}'

# 3. Consultar el precio de un completo para el jueves 25/03/2027
curl "localhost:8080/api/precios?vehiculoId=1&servicio=COMPLETO&fecha=2027-03-25"

# 4. Reservar en el local (la seña del completo de SUV se cobra en el momento)
curl -X POST localhost:8080/api/turnos -H "Content-Type: application/json" \
  -d '{"vehiculoId":1,"servicio":"COMPLETO","fechaHora":"2027-03-25T10:00"}'

# 5. Circuito del turno: iniciar, finalizar y cobrar el saldo
curl -X POST localhost:8080/api/turnos/1/iniciar
curl -X POST localhost:8080/api/turnos/1/finalizar
curl -X POST localhost:8080/api/turnos/1/cobros

# 6. Agenda del día
curl "localhost:8080/api/turnos?fecha=2027-03-25"
```

Los errores salen con formato Problem Details (RFC 9457). El campo `regla` indica qué regla del negocio se incumplió:

```json
{
  "type": "https://lavadero-la-espuma/errores/HORARIO_PASADO",
  "title": "Regla de negocio incumplida",
  "status": 422,
  "detail": "No se puede reservar un turno en el pasado",
  "instance": "/api/turnos",
  "regla": "HORARIO_PASADO"
}
```

| Código HTTP | Cuándo |
|---|---|
| 400 | Formato inválido: correo, matrícula vacía, tipo `MOTO`, JSON ilegible. |
| 404 | El recurso no existe. |
| 422 | Una regla del negocio impide la operación. |

## Estructura

```
src/main/java/com/laespuma/lavadero/
├── controller/   HTTP: controladores y DTOs (records con Bean Validation)
├── service/      casos de uso (reservar, cobrar, cancelar…), lock de agenda
├── domain/       entidades, enums y reglas (horario, disponibilidad, precios, seña, fidelidad)
├── repository/   interfaces + implementación en memoria
└── config/       propiedades del lavadero, Clock, errores, Swagger, tarea programada
```

## Uso de inteligencia artificial

**Herramienta.** Usé Claude Code (modelo Claude Opus), un asistente de programación que trabaja en la terminal sobre el repositorio.

**Cómo lo usé.**
- Escribí un prompt con todo el contexto: el enunciado, las respuestas de Marta, mis tres supuestos (seña por la app con menos de 24 h, lavado gratis con descuento de jubilado, feriados como lista configurable), la arquitectura y las restricciones.
- Le pedí trabajar por etapas: estructura, diagrama, dominio, precios, agenda, cobros, API, los 19 casos y la documentación. Revisé cada etapa antes de pasar a la siguiente.
- El asistente escribió la mayor parte del código. Yo revisé el diseño, corrí los tests y ajusté la documentación.
- Las preguntas a Marta y las decisiones de negocio son mías.

**Casos en que corregí o descarté lo que propuso.**
- **Verificar antes de fijar resultados.** No acepté los resultados de los 19 casos tal como salían. Le pedí verificar cada uno contra las reglas antes de escribir el test, y que avisara si algo no cerraba en lugar de forzarlo. Esa revisión mostró que C13 y C08 cumplen dos reglas a la vez. Por eso el orden de las validaciones importa: primero se revisa si el horario ya pasó y la grilla, y recién después la capacidad.

