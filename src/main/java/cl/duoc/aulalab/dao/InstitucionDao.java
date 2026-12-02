package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.model.Institucion;
import java.sql.SQLException;
import java.util.List;

public interface InstitucionDao {
    List<Institucion> listarTodas() throws SQLException;
    Institucion buscarPorCodigo(String codigo) throws SQLException;
    boolean insertar(Institucion institucion) throws SQLException;
}
