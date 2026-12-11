package cl.duoc.tecnofix.dao;

import cl.duoc.tecnofix.model.OrdenReparacion;
import java.util.List;

public interface OrdenReparacionDAO {

    List<OrdenReparacion> obtenerTodos() throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    void insertar(OrdenReparacion orden) throws PersistenciaException;

    void actualizar(OrdenReparacion orden) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
