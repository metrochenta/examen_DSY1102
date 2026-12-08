package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.model.ReservaTaller;
import java.sql.SQLException;
import java.util.List;

public interface ReservaTallerDao {
    List<ReservaTaller> listarTodas() throws SQLException;
    ReservaTaller buscarPorCodigo(String codigo) throws SQLException;
    boolean insertar(ReservaTaller reserva) throws SQLException;
    boolean actualizar(ReservaTaller reserva) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;


    boolean insertarConInstitucionNueva(ReservaTaller reserva) throws SQLException;

    boolean actualizarConInstitucionNueva(ReservaTaller reserva) throws SQLException;
}
