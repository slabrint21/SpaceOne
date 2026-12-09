package cl.spaceone.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Duration;

public abstract class Reserva implements Confirmable {

    private int id;
    private Empresa empresa;
    private Sala sala;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private int duracionHoras;
    private int asistentes;
    private EstadoReserva estado;

    public Reserva(Empresa empresa, Sala sala,
                   LocalDate fecha, LocalTime horaInicio,
                   int duracionHoras, int asistentes) {

        this.id = 0;
        this.estado = EstadoReserva.PENDIENTE;

        setEmpresa(empresa);
        setSala(sala);
        setFecha(fecha);
        setHoraInicio(horaInicio);
        setDuracionHoras(duracionHoras);
        setAsistentes(asistentes);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException(
                    "El ID no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        if (id == 0) {
            return "SIN-ASIGNAR";
        }
        return String.format("RES-%04d", id);
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        if (empresa == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar una empresa.");
        }
        this.empresa = empresa;
    }

    public Sala getSala() {
        return sala;
    }

    public void setSala(Sala sala) {
        if (sala == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar una sala.");
        }

        if (asistentes > sala.getCapacidad()) {
            throw new IllegalArgumentException(
                    "La cantidad de asistentes supera la capacidad.");
        }

        this.sala = sala;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException(
                    "La fecha es obligatoria.");
        }

        if (fecha.getDayOfWeek() == DayOfWeek.SATURDAY ||
                fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException(
                    "Solo se permiten reservas de lunes a viernes.");
        }

        this.fecha = fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        if (horaInicio == null) {
            throw new IllegalArgumentException(
                    "La hora de inicio es obligatoria.");
        }

        validarHorario(horaInicio, duracionHoras);
        this.horaInicio = horaInicio;
    }

    public int getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(int duracionHoras) {
        if (duracionHoras < 1 || duracionHoras > 8) {
            throw new IllegalArgumentException(
                    "La duración debe ser entre 1 y 8 horas.");
        }

        if (horaInicio != null) {
            validarHorario(horaInicio, duracionHoras);
        }

        this.duracionHoras = duracionHoras;
    }

    private void validarHorario(LocalTime inicio, int horas) {
        LocalTime apertura = LocalTime.of(9, 0);
        LocalTime cierre = LocalTime.of(19, 0);

        if (inicio.isBefore(apertura) ||
                !inicio.isBefore(cierre)) {
            throw new IllegalArgumentException(
                    "El horario debe comenzar entre 09:00 y 19:00.");
        }

        long minutosDisponibles =
                Duration.between(inicio, cierre).toMinutes();

        if (horas > 0 && horas * 60L > minutosDisponibles) {
            throw new IllegalArgumentException(
                    "La reserva no puede terminar después de las 19:00.");
        }
    }

    public LocalTime getHoraFin() {
        return horaInicio.plusHours(duracionHoras);
    }

    public int getAsistentes() {
        return asistentes;
    }

    public void setAsistentes(int asistentes) {
        if (asistentes <= 0) {
            throw new IllegalArgumentException(
                    "Debe existir al menos un asistente.");
        }

        if (sala != null && asistentes > sala.getCapacidad()) {
            throw new IllegalArgumentException(
                    "La cantidad de asistentes supera la capacidad.");
        }

        this.asistentes = asistentes;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado es obligatorio.");
        }
        this.estado = estado;
    }

    @Override
    public void confirmar() {
        if (estado != EstadoReserva.PENDIENTE) {
            throw new IllegalStateException(
                    "Solo se pueden confirmar reservas pendientes.");
        }

        estado = EstadoReserva.CONFIRMADA;
    }

    @Override
    public void cancelar() {
        if (estado != EstadoReserva.PENDIENTE &&
                estado != EstadoReserva.CONFIRMADA) {
            throw new IllegalStateException(
                    "Esta reserva ya no puede cancelarse.");
        }

        estado = EstadoReserva.CANCELADA;
    }

    public void iniciar() {
        if (estado != EstadoReserva.CONFIRMADA) {
            throw new IllegalStateException(
                    "Solo se pueden iniciar reservas confirmadas.");
        }

        estado = EstadoReserva.EN_CURSO;
    }

    public void finalizar() {
        if (estado != EstadoReserva.EN_CURSO) {
            throw new IllegalStateException(
                    "Solo se pueden finalizar reservas en curso.");
        }

        estado = EstadoReserva.FINALIZADA;
    }

    public abstract double calcularCosto();

    @Override
    public String toString() {
        return getCodigo() + " - " + empresa.getRazonSocial();
    }
}
