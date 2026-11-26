# Decisiones

## 1. Consultas a Marta

Hice **una sola ronda** de consultas (el enunciado permite dos). Pregunté solo lo que cambiaba el diseño y no salía de las fuentes. Sus respuestas, textuales:

**1. Lista de precios nueva.** *¿Cuáles son los precios del sedán desde el 1/3? ¿Los recargos de SUV y camioneta se calculan sobre el precio del sedán?*
> Desde el 1/3 el sedán sale: Exterior $9.500, interior $12.000 y completo $18.000. La SUV paga 20% más y la camioneta 40% más. Sí, los recargos van sobre el precio del sedán.

**2. Precio congelado.** *Si alguien reserva y después aumentan los precios, ¿paga el precio del día que reservó o el del día del lavado?*
> Se cobra lo que salía el día que reservó. Si aumento después, ese turno queda con el precio de antes.

**3. Seña.** *¿Cuándo se paga la seña si la reserva llega por la app? ¿El 30% es sobre el precio con descuento y se redondea? "Avisa 2 h antes": ¿2 horas justas alcanzan? ¿Qué servicios la llevan?*
> Si reserva acá, la deja en el momento. Si reserva por la app, tiene 24 horas para pasar a dejarla en efectivo. Mientras tanto el turno queda anotado; si no viene en esas 24 horas, se cae. Es el 30% de lo que termina pagando, con el descuento si tiene, redondeado para arriba a los $100. Si avisa con 2 horas justas, se la devuelvo. Con menos, la pierde. Los demás servicios no dejan seña. Solo el completo de SUV y de camioneta.

**4. Ausentes.** *¿El ausente lo marca usted o el sistema? ¿A los 15 minutos justos ya cuenta como ausente?*
> Lo tiene que marcar el sistema solo, yo no ando mirando el reloj. A los 15 minutos justos ya es ausente: un turno de las 18:00, a las 18:15.

**5. Descuento de jubilado.** *¿El descuento es del cliente o del auto? ¿Vale si el auto lo trae otra persona?*
> El descuento es del cliente, el de la ficha. Si el auto lo trae el hijo, igual se lo hago. Me muestra el carnet una vez y lo anoto en su ficha.

**6. Lavados gratis.** *¿Qué lavados cuentan? ¿Se cuentan por auto o por cliente? ¿El gratis suma para la vuelta siguiente? ¿Qué pasa si el sexto pide interior o completo?*
> Cuenta cualquier lavado terminado: exterior, interior o completo. Se cuentan por cliente, sumando todos sus autos. El lavado gratis no cuenta para la vuelta siguiente. Lo que regalo es un exterior. Si el sexto pide interior o completo, le descuento lo que sale un exterior de su auto y paga la diferencia. Después empiezo a contar de nuevo.

## 2. Contradicciones entre fuentes

| Tema | Qué dice cada fuente | Cómo lo resolví |
|---|---|---|
| Hora de cierre | Cuaderno: "el último auto tiene que salir antes de que cierre". Planilla: "salió 19 en punto". Enunciado C07: rechaza lo que termina *después* del cierre. | Se permite terminar **a las 19:00 justo**; después, no. |
| Servicio completo | Enunciado RF-07: "interior o ambos". Cuaderno: "¡NO es ext + int!", dura 1 h con 2 lavadores. | `COMPLETO` es un servicio propio (60', 2 lavadores), no la suma de los otros dos (que daría 75'). |
| "Completado" vs "finalizado" | Enunciado RF-10 dice "completado"; RF-06 y la planilla, "finalizado". | Es el mismo estado: `FINALIZADO`. |
| Estados del turno | Enunciado RF-06: pendiente, en proceso, finalizado. Planilla: también AUSENTE y CANCELADO. | Agregué `AUSENTE` y `CANCELADO`; sin ellos no se puede liberar el lugar ni aplicar las reglas de seña. |
| Fiorino | Planilla: "Fiorino" en la columna de tipo de vehículo. | Es un modelo. La cargo con tipo `CAMIONETA`: así se cobró (21.000 = 15.000 × 1,4; seña 6.300). |
| Lavado gratis | Cuaderno: "x auto" tachado y corregido a "x cliente". Planilla: el 13/10 se le regaló a AB 123 CD contando solo ese auto. | Por cliente, sumando todos sus autos (lo confirmó Marta). |
| Jueves Santo | Cuaderno: "J. Santo cerrado" tachado → "J. Santo SÍ abro". | Abre. Los feriados son una lista configurable que no incluye el 25/03/2027. |
| Precios | Cuaderno y planilla: sedán 8.000/10.000/15.000. Cuaderno: "AUMENTO desde 1/3 (pedímela)". | Uso la lista nueva de Marta (9.500/12.000/18.000) en `application.yml`. |
| Camioneta exterior | Planilla 15/10, AJ 555 TU: $11.000. Con la regla da 8.000 × 1,4 = 11.200. | Error de la planilla; no forcé el modelo para que coincida. |
| Jubilado sin descuento | Planilla: AD 789 HJ figura como jubilado, pero el 06/10 (martes) su dueño pagó $8.000 por AB 123 CD sin descuento. | El descuento es del cliente y se aplica desde que está en su ficha (respuesta 5). El dato de la planilla no cambia la regla. |

## 3. Supuestos propios

| Supuesto | Alternativa descartada |
|---|---|
| **Seña por la app con menos de 24 h hasta el turno**: el plazo es lo primero que ocurra entre 24 h desde la reserva y el inicio del turno. Si llega la hora sin seña, el turno se cae. | Exigir la seña en el momento (la app no cobra) o dejarlo llegar sin seña (Marta perdería la garantía). |
| **Lavado gratis + jubilado**: calculo el servicio normal (recargo → descuento de jubilado si corresponde ese día → redondeo) y le resto un exterior de su auto calculado con las mismas reglas ese día. Si pide exterior paga $0; nunca da negativo. | Aplicar el descuento de jubilado solo sobre la diferencia: da montos distintos según el orden y es menos claro. |
| **Feriados**: los nacionales de 2027 como lista de fechas en `application.yml`, con los trasladables ya movidos. No incluye el Jueves Santo. | Calcularlos con una librería o una API externa: más complejo y no lo pide el enunciado. |
| **El lavado gratis se decide al reservar** (porque ahí se congela el precio). Un premio reservado cuenta como usado; si ese turno se cancela o queda ausente, el premio vuelve a estar disponible. | Decidirlo al cobrar: el precio dejaría de estar congelado. |
| **Un turno cancelado no cuenta** para "1 auto = 1 turno por día". | Bloquear el día aunque haya cancelado. |
| **La seña es un cobro** (concepto `SENA`); al retirar se cobra el saldo (`SALDO`). La devolución queda como estado de la seña (`DEVUELTA`) y no como un cobro negativo. | Un cobro negativo: Marta no pidió llevar la caja. |
| El **monto del cobro lo calcula el sistema** (precio congelado − seña pagada). | Que lo informe quien cobra: abre la puerta a errores. |
| **No se puede iniciar un turno con la seña pendiente.** | — |
| **Matrícula única**, sin espacios y en mayúsculas ("AB 123 CD" = "ab123cd"). | — |

## 4. Decisiones técnicas

- **Capas**: `controller` (HTTP y formato), `service` (casos de uso, lock, reloj), `domain` (entidades y reglas), `repository` (interfaces + memoria), `config`.
- **Reglas en clases chicas** que leen `application.yml`: `ReglasHorario`, `ReglasDisponibilidad`, `CalculadoraPrecios`, `PoliticaSena` y `ProgramaFidelidad`. Las transiciones de estado son métodos de `Turno`, que rechaza las que no valen.
- **Lo que se decide al reservar queda fijo en el turno**: precio, seña, hora de fin y lavadores. Es la regla del precio congelado aplicada a todo.
- **Capacidad**: cada turno ocupa 1 box y N lavadores desde el inicio hasta el fin, sin incluir el fin. Reviso la ocupación en el inicio del nuevo turno y en el de cada turno que se le superpone, que es donde está el máximo. No asigno un box concreto porque alcanza con contar.
- **Orden de validación**: primero horario (pasado → día cerrado → feriado → grilla → apertura → cierre), después disponibilidad (1 turno por día → boxes → lavadores). C13 y C08 cumplen dos reglas a la vez y el enunciado indica cuál informar.
- **Concurrencia**: un `ReentrantLock` en `ServicioTurnos` envuelve "verificar disponibilidad + guardar" y toda operación que cambia estados. Así dos pedidos simultáneos no toman el último lugar; hay un test con 10 hilos. Alcanza para una instancia; con varias haría falta un bloqueo en la base de datos.
- **Ausentes y señas vencidas** se actualizan antes de cada operación (así se prueban con reloj fijo) y además cada minuto con `@Scheduled`.
- **Reloj**: un `Clock` inyectable en hora de Buenos Aires; los tests usan uno fijo que se puede mover.
- **Dinero**: `BigDecimal` y redondeo hacia arriba a $100 una sola vez, al final.
- **Errores** con Problem Details (RFC 9457):
  - **422** cuando el pedido es válido pero el negocio no lo permite. Incluye el campo `regla` con un código estable, como `SIN_BOX_LIBRE`.
  - **400** por formato (Bean Validation o JSON ilegible, por ejemplo `tipo: MOTO`), con el detalle de cada campo.
  - **404** si el recurso no existe.
- **Rutas agregadas** para que el circuito funcione de punta a punta:
  - `POST /api/turnos/{id}/iniciar`, `/finalizar`, `/cancelar` y `/sena`;
  - `GET /api/turnos?fecha=`, `GET /api/turnos/{id}`, `GET /api/turnos/{id}/cobros`;
  - `GET /api/precios`.
  - Una acción por ruta, y no un `PATCH` de estado, para que no se puedan saltear transiciones.

## 5. Casos C01–C19

"Ahora" es el lunes 22/03/2027 10:00, salvo que el caso diga otra cosa. Todos están en `CasosEnunciadoTest`.

| Caso | Resultado | Regla que lo justifica |
|---|---|---|
| C01 | Aceptado | A las 09:00 y 09:30 hay 2 boxes y 3 lavadores en uso: alcanza. |
| C02 | Rechazado | Sin box libre: T-103 y T-104 ocupan los dos a las 10:30. |
| C03 | Aceptado | T-103 y T-104 terminan 11:00 justo; con T-105 suman 2 boxes y 3 lavadores. |
| C04 | Rechazado | Faltan lavadores: dos completos necesitan 4 y hay 3. |
| C05 | Rechazado | A las 18:15 no hay box libre (T-106 + T-107). |
| C06 | Aceptado | Termina 19:00 justo, permitido. |
| C07 | Rechazado | Termina 19:15, después del cierre. |
| C08 | Rechazado | Fuera de la grilla de 15 minutos. |
| C09 | Rechazado | Un auto, un turno por día (ya tiene T-101). |
| C10 | Rechazado | 24/03 es feriado. |
| C11 | Aceptado | Jueves Santo abre. |
| C12 | Rechazado | Viernes Santo es feriado. |
| C13 | Rechazado | El horario ya pasó. |
| C14 | Rechazado | El turno no está finalizado. |
| C15 | Total $21.600, seña $6.500, saldo $15.100 | SUV +20%; seña 30% = 6.480, redondeada a 6.500. |
| C16 | $10.300 | SUV exterior 11.400 − 10% de jubilada = 10.260, redondeado a 10.300. |
| C17 | $11.400 | Sábado: sin descuento de jubilado. |
| C18 | $0 | 6° lavado del cliente (3 + 2 entre sus dos autos): exterior gratis. |
| C19 | Aceptado | T-106 pasó a ausente a las 18:15 y liberó lugar; a las 18:30 queda T-107 + el nuevo. |

## 6. El cambio de Marta

No recibí el correo con el cambio de reglas antes de la entrega, así que no hay cambios que documentar.

El diseño está preparado para incorporarlo con pocos cambios:
- Si cambia un valor (precios, recargos, descuento de jubilado, seña, plazos, horario, días abiertos, boxes, lavadores, duraciones, feriados o lavados para el premio), se modifica solo `application.yml`. Los turnos ya reservados conservan su precio y su seña.
- Si cambia una regla, se modifica la clase que la tiene y su test: `ReglasHorario`, `ReglasDisponibilidad`, `CalculadoraPrecios`, `PoliticaSena` o `ProgramaFidelidad`.

## 7. Qué falta y cómo lo resolvería

- **Desafío opcional (atributos dinámicos)**: no lo hice. Lo resolvería con definiciones de atributos en configuración y un `Map<String, Object>` en `Vehiculo`, validado contra esas definiciones al crearlo.
- **Caja**: la devolución de seña no queda como movimiento de dinero. Si Marta quiere arqueo, agregaría un cobro de concepto `DEVOLUCION_SENA` con monto negativo.
- **Feriados de otros años**: hay que cargarlos en `application.yml` cada año.
