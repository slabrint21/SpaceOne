package cl.spaceone.repository;

import cl.spaceone.dao.*;
import cl.spaceone.model.*;

import java.time.LocalTime;
import java.util.List;

public class SpaceOneRepository {

    private final EmpresaDAO empresaDAO;
    private final SalaDAO salaDAO;
    private final ReservaDAO reservaDAO;

    public SpaceOneRepository() {
        this.empresaDAO = new EmpresaMysqlDAO();
        this.salaDAO = new SalaMysqlDAO();
        this.reservaDAO = new ReservaMysqlDAO();
    }

    // ===================================
    // EMPRESAS
    // ===================================

    public List<Empresa> obtenerEmpresas() {
        return empresaDAO.obtenerTodas();
    }

    public void registrarEmpresa(Empresa empresa) {
        empresaDAO.insertar(empresa);
    }

    public void actualizarEmpresa(Empresa empresa) {
        empresaDAO.actualizar(empresa);
    }

    public void eliminarEmpresa(int id) {
        empresaDAO.eliminar(id);
    }

    // ===================================
    // SALAS
    // ===================================

    public List<Sala> obtenerSalas() {
        return salaDAO.obtenerTodas();
    }

    public void registrarSala(Sala sala) {
        salaDAO.insertar(sala);
    }

    public void actualizarSala(Sala sala) {
        salaDAO.actualizar(sala);
    }

    public void eliminarSala(int id) {
        salaDAO.eliminar(id);
    }

    // ===================================
    // RESERVAS
    // ===================================

    public List<Reserva> obtenerReservas() {
        return reservaDAO.obtenerTodas();
    }

    public void registrarReserva(Reserva reserva) {
        validarReserva(reserva);
        reservaDAO.insertar(reserva);
    }

    public void actualizarReserva(Reserva reserva) {

        if (reserva == null) {
            throw new IllegalArgumentException(
                    "La reserva es obligatoria.");
        }

        if (reserva.getId() <= 0) {
            throw new IllegalArgumentException(
                    "La reserva debe estar registrada.");
        }

        validarReserva(reserva);
        reservaDAO.actualizar(reserva);
    }

    public void eliminarReserva(int id) {
        reservaDAO.eliminar(id);
    }

    // ===================================
    // VALIDACIONES DEL NEGOCIO
    // ===================================

    private void validarReserva(Reserva reserva) {

        if (reserva == null) {
            throw new IllegalArgumentException(
                    "La reserva es obligatoria.");
        }

        if (reserva.getEmpresa().getId() <= 0) {
            throw new IllegalArgumentException(
                    "La empresa debe estar registrada.");
        }

        if (reserva.getSala().getId() <= 0) {
            throw new IllegalArgumentException(
                    "La sala debe estar registrada.");
        }

        if (!reserva.getSala().isActiva()) {
            throw new IllegalArgumentException(
                    "No se puede reservar una sala desactivada.");
        }

        if (reserva.getAsistentes() >
                reserva.getSala().getCapacidad()) {
            throw new IllegalArgumentException(
                    "La cantidad de asistentes supera la capacidad.");
        }

        List<Reserva> existentes =
                reservaDAO.obtenerTodas();

        int reservasActivas = 0;

        for (Reserva existente : existentes) {

            // Ignorar la propia reserva al editarla
            if (reserva.getId() > 0 &&
                    existente.getId() == reserva.getId()) {
                continue;
            }

            // Contar reservas activas de la empresa
            if (existente.getEmpresa().getId() ==
                    reserva.getEmpresa().getId()
                    && esActiva(existente.getEstado())) {

                reservasActivas++;
            }

            // Comprobar conflictos de horario
            if (reserva.getEstado() != EstadoReserva.CANCELADA
                    && existente.getEstado()
                    != EstadoReserva.CANCELADA
                    && existente.getSala().getId()
                    == reserva.getSala().getId()
                    && existente.getFecha().equals(
                    reserva.getFecha())) {

                LocalTime inicioNuevo =
                        reserva.getHoraInicio();

                LocalTime finNuevo =
                        reserva.getHoraFin();

                LocalTime inicioExistente =
                        existente.getHoraInicio();

                LocalTime finExistente =
                        existente.getHoraFin();

                boolean conflicto =
                        inicioNuevo.isBefore(finExistente)
                                && inicioExistente.isBefore(finNuevo);

                if (conflicto) {
                    throw new IllegalArgumentException(
                            "La sala ya está reservada en ese horario.");
                }
            }
        }

        // Máximo tres reservas activas por empresa
        if (esActiva(reserva.getEstado())
                && reservasActivas >= 3) {

            throw new IllegalArgumentException(
                    "La empresa ya tiene 3 reservas activas.");
        }
    }

    private boolean esActiva(EstadoReserva estado) {

        return estado == EstadoReserva.PENDIENTE
                || estado == EstadoReserva.CONFIRMADA
                || estado == EstadoReserva.EN_CURSO;
    }
}
