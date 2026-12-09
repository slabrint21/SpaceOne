package cl.spaceone.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReservaDirectorio extends Reserva {

    private static final double TARIFA_HORA = 25000;
    private static final double COSTO_ASISTENCIA = 15000;

    private boolean asistenciaTecnica;

    public ReservaDirectorio(Empresa empresa, Sala sala,
                             LocalDate fecha, LocalTime horaInicio,
                             int duracionHoras, int asistentes,
                             boolean asistenciaTecnica) {

        super(empresa, sala, fecha, horaInicio,
                duracionHoras, asistentes);

        if (sala.getTipo() != TipoSala.DIRECTORIO) {
            throw new IllegalArgumentException(
                    "La reserva de directorio requiere una sala de directorio.");
        }

        this.asistenciaTecnica = asistenciaTecnica;
    }

    public boolean isAsistenciaTecnica() {
        return asistenciaTecnica;
    }

    public void setAsistenciaTecnica(boolean asistenciaTecnica) {
        this.asistenciaTecnica = asistenciaTecnica;
    }

    @Override
    public double calcularCosto() {

        double total = TARIFA_HORA * getDuracionHoras();

        if (asistenciaTecnica) {
            total += COSTO_ASISTENCIA;
        }

        return total;
    }
}
