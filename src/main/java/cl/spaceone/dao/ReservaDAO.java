package cl.spaceone.dao;

import cl.spaceone.model.Reserva;
import java.util.List;

public interface ReservaDAO {

    List<Reserva> obtenerTodas();

    void insertar(Reserva reserva);

    void actualizar(Reserva reserva);

    void eliminar(int id);

}
