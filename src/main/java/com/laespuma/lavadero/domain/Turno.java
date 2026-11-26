package com.laespuma.lavadero.domain;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Lo que se decide al reservar (fin, lavadores, precio, seña) queda congelado en el turno.
public class Turno {

    private Long id;
    private final Vehiculo vehiculo;
    private final TipoServicio servicio;
    private final LocalDateTime inicio;
    private final LocalDateTime fin;
    private final int lavadores;
    private final OrigenReserva origen;
    private final LocalDateTime creadoEn;
    private final BigDecimal precio;
    private final boolean lavadoGratis;
    private final BigDecimal montoSena;
    private final LocalDateTime vencimientoSena;
    private EstadoTurno estado;
    private EstadoSena estadoSena;
    private boolean pagado;

    public Turno(Vehiculo vehiculo, TipoServicio servicio, LocalDateTime inicio, LocalDateTime fin, int lavadores,
                 OrigenReserva origen, LocalDateTime creadoEn, Cotizacion cotizacion, LocalDateTime vencimientoSena) {
        this.vehiculo = vehiculo;
        this.servicio = servicio;
        this.inicio = inicio;
        this.fin = fin;
        this.lavadores = lavadores;
        this.origen = origen;
        this.creadoEn = creadoEn;
        this.precio = cotizacion.total();
        this.lavadoGratis = cotizacion.esLavadoGratis();
        this.montoSena = cotizacion.sena();
        this.vencimientoSena = vencimientoSena;
        this.estado = EstadoTurno.PENDIENTE;
        this.estadoSena = montoSena.signum() > 0 ? EstadoSena.PENDIENTE : EstadoSena.NO_CORRESPONDE;
        this.pagado = false;
    }

    public void iniciar() {
        if (estado != EstadoTurno.PENDIENTE) {
            throw new ReglaNegocioException("TURNO_NO_PENDIENTE", "Solo se puede iniciar un turno pendiente; está " + estado);
        }
        if (estadoSena == EstadoSena.PENDIENTE) {
            throw new ReglaNegocioException("SENA_NO_PAGADA", "No se puede iniciar el turno: falta pagar la seña");
        }
        estado = EstadoTurno.EN_PROCESO;
    }

    public void finalizar() {
        if (estado != EstadoTurno.EN_PROCESO) {
            throw new ReglaNegocioException("TURNO_NO_EN_PROCESO", "Solo se puede finalizar un turno en proceso; está " + estado);
        }
        estado = EstadoTurno.FINALIZADO;
    }

    // A los 15 minutos justos sin llegar ya es ausente (turno de las 18:00 → ausente a las 18:15).
    public boolean debeMarcarseAusente(LocalDateTime ahora, Duration tolerancia) {
        return estado == EstadoTurno.PENDIENTE && !ahora.isBefore(inicio.plus(tolerancia));
    }

    // Libera box y lavadores; si había dejado seña, la pierde.
    public void marcarAusente() {
        if (estado != EstadoTurno.PENDIENTE) {
            throw new ReglaNegocioException("TURNO_NO_PENDIENTE", "Solo un turno pendiente puede quedar ausente; está " + estado);
        }
        estado = EstadoTurno.AUSENTE;
        if (estadoSena == EstadoSena.PAGADA) {
            estadoSena = EstadoSena.PERDIDA;
        }
    }

    public Cobro pagarSena(LocalDateTime ahora) {
        if (estado != EstadoTurno.PENDIENTE) {
            throw new ReglaNegocioException("TURNO_NO_PENDIENTE", "Solo se paga la seña de un turno pendiente; está " + estado);
        }
        if (estadoSena != EstadoSena.PENDIENTE) {
            throw new ReglaNegocioException("SENA_NO_PENDIENTE", "No hay seña pendiente de pago; está " + estadoSena);
        }
        estadoSena = EstadoSena.PAGADA;
        return new Cobro(this, ConceptoCobro.SENA, montoSena, ahora);
    }

    // Reserva por la app sin seña dentro del plazo: el turno se cae solo.
    public boolean senaVencida(LocalDateTime ahora) {
        return estado == EstadoTurno.PENDIENTE && estadoSena == EstadoSena.PENDIENTE
                && !ahora.isBefore(vencimientoSena);
    }

    public void anularPorSenaVencida() {
        estado = EstadoTurno.CANCELADO;
        estadoSena = EstadoSena.NO_PAGADA;
    }

    // Si devolverSena es falso (avisó con menos de 2 h), la seña pagada se pierde.
    public void cancelar(boolean devolverSena) {
        if (estado != EstadoTurno.PENDIENTE) {
            throw new ReglaNegocioException("TURNO_NO_PENDIENTE", "Solo se puede cancelar un turno pendiente; está " + estado);
        }
        estado = EstadoTurno.CANCELADO;
        if (estadoSena == EstadoSena.PAGADA) {
            estadoSena = devolverSena ? EstadoSena.DEVUELTA : EstadoSena.PERDIDA;
        } else if (estadoSena == EstadoSena.PENDIENTE) {
            estadoSena = EstadoSena.NO_PAGADA;
        }
    }

    // Solo se cobra un turno finalizado ("completado" en RF-10), y una sola vez.
    public Cobro cobrarSaldo(LocalDateTime ahora) {
        if (estado != EstadoTurno.FINALIZADO) {
            throw new ReglaNegocioException("TURNO_NO_FINALIZADO", "Solo se puede cobrar un turno finalizado; está " + estado);
        }
        if (pagado) {
            throw new ReglaNegocioException("TURNO_YA_COBRADO", "El turno ya fue cobrado");
        }
        pagado = true;
        return new Cobro(this, ConceptoCobro.SALDO, saldo(), ahora);
    }

    // Lo que falta pagar al retirar: el precio congelado menos la seña que ya dejó.
    public BigDecimal saldo() {
        return estadoSena == EstadoSena.PAGADA ? precio.subtract(montoSena) : precio;
    }

    // Solo los turnos que todavía pueden usar el box y los lavadores cuentan para la capacidad.
    public boolean ocupaLugar() {
        return estado == EstadoTurno.PENDIENTE || estado == EstadoTurno.EN_PROCESO;
    }

    // Intervalos semiabiertos [inicio, fin): uno que termina 10:00 no choca con otro que empieza 10:00.
    public boolean seSuperponeCon(Turno otro) {
        return inicio.isBefore(otro.fin) && otro.inicio.isBefore(fin);
    }

    public LocalDate getFecha() {
        return inicio.toLocalDate();
    }

    public Long getId() {
        return id;
    }

    public void asignarId(Long id) {
        this.id = id;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public Cliente getCliente() {
        return vehiculo.getCliente();
    }

    public TipoServicio getServicio() {
        return servicio;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFin() {
        return fin;
    }

    public int getLavadores() {
        return lavadores;
    }

    public OrigenReserva getOrigen() {
        return origen;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public boolean isLavadoGratis() {
        return lavadoGratis;
    }

    public BigDecimal getMontoSena() {
        return montoSena;
    }

    public LocalDateTime getVencimientoSena() {
        return vencimientoSena;
    }

    public EstadoTurno getEstado() {
        return estado;
    }

    public EstadoSena getEstadoSena() {
        return estadoSena;
    }

    public boolean isPagado() {
        return pagado;
    }
}
