package cl.spaceone.dao;

import cl.spaceone.model.Empresa;
import java.util.List;

public interface EmpresaDAO {

    List<Empresa> obtenerTodas();

    void insertar(Empresa empresa);

    void actualizar(Empresa empresa);

    void eliminar(int id);

}
