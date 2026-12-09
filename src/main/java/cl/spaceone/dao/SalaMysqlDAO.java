package cl.spaceone.dao;

import cl.spaceone.conexion.ConexionBD;
import cl.spaceone.model.Sala;
import cl.spaceone.model.TipoSala;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SalaMysqlDAO implements SalaDAO {

    @Override
    public List<Sala> obtenerTodas() {

        List<Sala> salas = new ArrayList<>();

        String sql = """
                SELECT id, codigo, nombre, tipo, capacidad, activa
                FROM sala
                ORDER BY id
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {

            while (filas.next()) {

                TipoSala tipo = TipoSala.valueOf(
                        filas.getString("tipo")
                );

                Sala sala = new Sala(
                        filas.getString("codigo"),
                        filas.getString("nombre"),
                        tipo,
                        filas.getInt("capacidad"),
                        filas.getBoolean("activa")
                );

                sala.setId(filas.getInt("id"));

                salas.add(sala);
            }

            return salas;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al obtener las salas desde MySQL.", e
            );
        }
    }

    @Override
    public void insertar(Sala sala) {

        String sql = """
                INSERT INTO sala
                (codigo, nombre, tipo, capacidad, activa)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             sql, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, sala.getCodigo());
            sentencia.setString(2, sala.getNombre());
            sentencia.setString(3, sala.getTipo().name());
            sentencia.setInt(4, sala.getCapacidad());
            sentencia.setBoolean(5, sala.isActiva());

            int filasAfectadas = sentencia.executeUpdate();

            if (filasAfectadas != 1) {
                throw new IllegalStateException(
                        "No se pudo registrar la sala.");
            }

            try (ResultSet claves = sentencia.getGeneratedKeys()) {

                if (claves.next()) {
                    sala.setId(claves.getInt(1));
                } else {
                    throw new IllegalStateException(
                            "No se obtuvo el ID de la sala.");
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al registrar la sala en MySQL.", e
            );
        }
    }

    @Override
    public void actualizar(Sala sala) {

        String sql = """
                UPDATE sala
                SET codigo = ?,
                    nombre = ?,
                    tipo = ?,
                    capacidad = ?,
                    activa = ?
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setString(1, sala.getCodigo());
            sentencia.setString(2, sala.getNombre());
            sentencia.setString(3, sala.getTipo().name());
            sentencia.setInt(4, sala.getCapacidad());
            sentencia.setBoolean(5, sala.isActiva());
            sentencia.setInt(6, sala.getId());

            int filasAfectadas = sentencia.executeUpdate();

            if (filasAfectadas != 1) {
                throw new IllegalStateException(
                        "No se encontró la sala para actualizar.");
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al actualizar la sala en MySQL.", e
            );
        }
    }

    @Override
    public void eliminar(int id) {

        String sql = "DELETE FROM sala WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            int filasAfectadas = sentencia.executeUpdate();

            if (filasAfectadas != 1) {
                throw new IllegalStateException(
                        "No se encontró la sala para eliminar.");
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al eliminar la sala en MySQL.", e
            );
        }
    }
}
