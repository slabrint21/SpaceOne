package cl.spaceone.dao;

import cl.spaceone.conexion.ConexionBD;
import cl.spaceone.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaMysqlDAO implements ReservaDAO {

    @Override
    public List<Reserva> obtenerTodas() {

        List<Reserva> reservas = new ArrayList<>();

        String sql = """
                SELECT
                    r.id AS reserva_id,
                    r.fecha,
                    r.hora_inicio,
                    r.duracion_horas,
                    r.asistentes,
                    r.estado,
                    r.proyector,
                    r.asistencia_tecnica,

                    e.id AS empresa_id,
                    e.rut,
                    e.razon_social,
                    e.correo,
                    e.telefono,

                    s.id AS sala_id,
                    s.codigo AS sala_codigo,
                    s.nombre AS sala_nombre,
                    s.tipo AS sala_tipo,
                    s.capacidad AS sala_capacidad,
                    s.activa AS sala_activa

                FROM reserva r
                INNER JOIN empresa e ON r.empresa_id = e.id
                INNER JOIN sala s ON r.sala_id = s.id
                ORDER BY r.id
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {

            while (filas.next()) {
                reservas.add(leerReserva(filas));
            }

            return reservas;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al obtener las reservas desde MySQL.", e
            );
        }
    }

    private Reserva leerReserva(ResultSet fila)
            throws SQLException {

        Empresa empresa = new Empresa(
                fila.getString("rut"),
                fila.getString("razon_social"),
                fila.getString("correo"),
                fila.getString("telefono")
        );

        empresa.setId(fila.getInt("empresa_id"));

        TipoSala tipo = TipoSala.valueOf(
                fila.getString("sala_tipo")
        );

        Sala sala = new Sala(
                fila.getString("sala_codigo"),
                fila.getString("sala_nombre"),
                tipo,
                fila.getInt("sala_capacidad"),
                fila.getBoolean("sala_activa")
        );

        sala.setId(fila.getInt("sala_id"));

        Reserva reserva;

        if (tipo == TipoSala.ESTANDAR) {

            reserva = new ReservaEstandar(
                    empresa,
                    sala,
                    fila.getDate("fecha").toLocalDate(),
                    fila.getTime("hora_inicio").toLocalTime(),
                    fila.getInt("duracion_horas"),
                    fila.getInt("asistentes"),
                    fila.getBoolean("proyector")
            );

        } else if (tipo == TipoSala.DIRECTORIO) {

            reserva = new ReservaDirectorio(
                    empresa,
                    sala,
                    fila.getDate("fecha").toLocalDate(),
                    fila.getTime("hora_inicio").toLocalTime(),
                    fila.getInt("duracion_horas"),
                    fila.getInt("asistentes"),
                    fila.getBoolean("asistencia_tecnica")
            );

        } else {
            throw new IllegalStateException(
                    "Tipo de sala desconocido."
            );
        }

        reserva.setId(fila.getInt("reserva_id"));

        reserva.setEstado(
                EstadoReserva.valueOf(
                        fila.getString("estado")
                )
        );

        return reserva;
    }

    @Override
    public void insertar(Reserva reserva) {

        String sql = """
                INSERT INTO reserva
                (empresa_id, sala_id, fecha, hora_inicio,
                 duracion_horas, asistentes, estado,
                 proyector, asistencia_tecnica)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             sql, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(sentencia, reserva);

            int filasAfectadas = sentencia.executeUpdate();

            if (filasAfectadas != 1) {
                throw new IllegalStateException(
                        "No se pudo registrar la reserva."
                );
            }

            try (ResultSet claves =
                         sentencia.getGeneratedKeys()) {

                if (claves.next()) {
                    reserva.setId(claves.getInt(1));
                } else {
                    throw new IllegalStateException(
                            "No se obtuvo el ID de la reserva."
                    );
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al registrar la reserva en MySQL.", e
            );
        }
    }

    @Override
    public void actualizar(Reserva reserva) {

        String sql = """
                UPDATE reserva
                SET empresa_id = ?,
                    sala_id = ?,
                    fecha = ?,
                    hora_inicio = ?,
                    duracion_horas = ?,
                    asistentes = ?,
                    estado = ?,
                    proyector = ?,
                    asistencia_tecnica = ?
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            asignarParametros(sentencia, reserva);
            sentencia.setInt(10, reserva.getId());

            int filasAfectadas = sentencia.executeUpdate();

            if (filasAfectadas != 1) {
                throw new IllegalStateException(
                        "No se encontró la reserva para actualizar."
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al actualizar la reserva en MySQL.", e
            );
        }
    }

    @Override
    public void eliminar(int id) {

        String sql = "DELETE FROM reserva WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            int filasAfectadas = sentencia.executeUpdate();

            if (filasAfectadas != 1) {
                throw new IllegalStateException(
                        "No se encontró la reserva para eliminar."
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al eliminar la reserva en MySQL.", e
            );
        }
    }

    private void asignarParametros(
            PreparedStatement sentencia,
            Reserva reserva) throws SQLException {

        if (reserva.getEmpresa().getId() <= 0 ||
                reserva.getSala().getId() <= 0) {

            throw new IllegalArgumentException(
                    "La empresa y la sala deben estar registradas."
            );
        }

        sentencia.setInt(1, reserva.getEmpresa().getId());
        sentencia.setInt(2, reserva.getSala().getId());

        sentencia.setDate(
                3, Date.valueOf(reserva.getFecha())
        );

        sentencia.setTime(
                4, Time.valueOf(reserva.getHoraInicio())
        );

        sentencia.setInt(5, reserva.getDuracionHoras());
        sentencia.setInt(6, reserva.getAsistentes());

        sentencia.setString(
                7, reserva.getEstado().name()
        );

        boolean proyector =
                reserva instanceof ReservaEstandar estandar
                        && estandar.isProyector();

        boolean asistencia =
                reserva instanceof ReservaDirectorio directorio
                        && directorio.isAsistenciaTecnica();

        sentencia.setBoolean(8, proyector);
        sentencia.setBoolean(9, asistencia);
    }
}
