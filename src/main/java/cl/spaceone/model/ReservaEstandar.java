package cl.spaceone.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReservaEstandar extends Reserva {

    private static final double TARIFA_HORA = 12000;
    private static final double COSTO_PROYECTOR = 4000;

    private boolean proyector;

    public ReservaEstandar(Empresa empresa, Sala sala,
                           LocalDate fecha, LocalTime horaInicio,
                           int duracionHoras, int asistentes,
                           boolean proyector) {

        super(empresa, sala, fecha, horaInicio,
                duracionHoras, asistentes);

        if (sala.getTipo() != TipoSala.ESTANDAR) {
            throw new IllegalArgumentException(
                    "La reserva estándar requiere una sala estándar.");
        }

        this.proyector = proyector;
    }

    public boolean isProyector() {
        return proyector;
    }

    public void setProyector(boolean proyector) {
        this.proyector = proyector;
    }

    @Override
    public double calcularCosto() {

        double total = TARIFA_HORA * getDuracionHoras();

        if (proyector) {
            total += COSTO_PROYECTOR;
        }

        return total;
    }
}
