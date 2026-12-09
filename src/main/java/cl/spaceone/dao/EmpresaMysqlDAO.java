package cl.spaceone.dao;

import cl.spaceone.conexion.ConexionBD;
import cl.spaceone.model.Empresa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EmpresaMysqlDAO implements EmpresaDAO {

    @Override
    public List<Empresa> obtenerTodas() {

        List<Empresa> empresas = new ArrayList<>();

        String sql = """
                SELECT id, rut, razon_social, correo, telefono
                FROM empresa
                ORDER BY id
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {

            while (filas.next()) {

                Empresa empresa = new Empresa(
                        filas.getString("rut"),
                        filas.getString("razon_social"),
                        filas.getString("correo"),
                        filas.getString("telefono")
                );

                empresa.setId(filas.getInt("id"));

                empresas.add(empresa);
            }

            return empresas;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al obtener las empresas desde MySQL.", e
            );
        }
    }

    @Override
    public void insertar(Empresa empresa) {

        String sql = """
                INSERT INTO empresa
                (rut, razon_social, correo, telefono)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             sql, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, empresa.getRut());
            sentencia.setString(2, empresa.getRazonSocial());
            sentencia.setString(3, empresa.getCorreo());
            sentencia.setString(4, empresa.getTelefono());

            int filasAfectadas = sentencia.executeUpdate();

            if (filasAfectadas != 1) {
                throw new IllegalStateException(
                        "No se pudo registrar la empresa.");
            }

            try (ResultSet claves = sentencia.getGeneratedKeys()) {

                if (claves.next()) {
                    empresa.setId(claves.getInt(1));
                } else {
                    throw new IllegalStateException(
                            "No se obtuvo el ID de la empresa.");
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al registrar la empresa en MySQL.", e
            );
        }
    }

    @Override
    public void actualizar(Empresa empresa) {

        String sql = """
                UPDATE empresa
                SET rut = ?,
                    razon_social = ?,
                    correo = ?,
                    telefono = ?
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setString(1, empresa.getRut());
            sentencia.setString(2, empresa.getRazonSocial());
            sentencia.setString(3, empresa.getCorreo());
            sentencia.setString(4, empresa.getTelefono());
            sentencia.setInt(5, empresa.getId());

            int filasAfectadas = sentencia.executeUpdate();

            if (filasAfectadas != 1) {
                throw new IllegalStateException(
                        "No se encontró la empresa para actualizar.");
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al actualizar la empresa en MySQL.", e
            );
        }
    }

    @Override
    public void eliminar(int id) {

        String sql = "DELETE FROM empresa WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            int filasAfectadas = sentencia.executeUpdate();

            if (filasAfectadas != 1) {
                throw new IllegalStateException(
                        "No se encontró la empresa para eliminar.");
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al eliminar la empresa en MySQL.", e
            );
        }
    }
}
