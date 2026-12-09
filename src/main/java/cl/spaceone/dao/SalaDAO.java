package cl.spaceone.dao;

import cl.spaceone.model.Sala;
import java.util.List;

public interface SalaDAO {

    List<Sala> obtenerTodas();

    void insertar(Sala sala);

    void actualizar(Sala sala);

    void eliminar(int id);

}
