package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.db.ConexionBD;
import cl.duoc.aulalab.model.Institucion;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.TallerQuimica;
import cl.duoc.aulalab.model.TallerRobotica;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaTallerMySqlDao implements ReservaTallerDao {

    @Override
    public List<ReservaTaller> listarTodas() throws SQLException {
        List<ReservaTaller> lista = new ArrayList<>();
        String sql = """
                SELECT r.codigo, r.tipo, r.descripcion, r.cantidad_sesiones, r.estado,
                    r.participantes, r.nivel, r.kit, r.modalidad,
                    i.codigo AS inst_codigo, i.nombre AS inst_nombre, i.correo AS inst_correo
                FROM reserva_taller r
                INNER JOIN institucion i ON r.codigo_institucion = i.codigo
                ORDER BY r.codigo
                """;

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(mapearReserva(rs));
            }
        } finally {
            ConexionBD.cerrarRecursos(conn, ps, rs);
        }
        return lista;
    }

    @Override
    public ReservaTaller buscarPorCodigo(String codigo) throws SQLException {
        String sql = """
                SELECT r.codigo, r.tipo, r.descripcion, r.cantidad_sesiones, r.estado,
                    r.participantes, r.nivel, r.kit, r.modalidad,
                    i.codigo AS inst_codigo, i.nombre AS inst_nombre, i.correo AS inst_correo
                FROM reserva_taller r
                INNER JOIN institucion i ON r.codigo_institucion = i.codigo
                WHERE r.codigo = ?
                """;

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, codigo);
            rs = ps.executeQuery();

            if (rs.next()) {
                return mapearReserva(rs);
            }
            return null;
        } finally {
            ConexionBD.cerrarRecursos(conn, ps, rs);
        }
    }

    @Override
    public boolean insertar(ReservaTaller reserva) throws SQLException {
        String sql = """
                INSERT INTO reserva_taller
                (codigo, tipo, descripcion, cantidad_sesiones, estado, codigo_institucion,
                participantes, nivel, kit, modalidad)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, reserva.getCodigo());
            ps.setString(2, reserva.getTipo());
            ps.setString(3, reserva.getDescripcion());
            ps.setInt(4, reserva.getCantidadSesiones());
            ps.setString(5, reserva.getEstado());
            ps.setString(6, reserva.getInstitucion().getCodigo());

            asignarParametrosSubtipo(ps, reserva, 7);

            return ps.executeUpdate() > 0;
        } finally {
            ConexionBD.cerrarRecursos(conn, ps);
        }
    }

    @Override
    public boolean actualizar(ReservaTaller reserva) throws SQLException {
        String sql = """
                UPDATE reserva_taller
                SET tipo = ?, descripcion = ?, cantidad_sesiones = ?, estado = ?,
                    codigo_institucion = ?, participantes = ?, nivel = ?, kit = ?, modalidad = ?
                WHERE codigo = ?
                """;

        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, reserva.getTipo());
            ps.setString(2, reserva.getDescripcion());
            ps.setInt(3, reserva.getCantidadSesiones());
            ps.setString(4, reserva.getEstado());
            ps.setString(5, reserva.getInstitucion().getCodigo());

            asignarParametrosSubtipo(ps, reserva, 6);
            ps.setString(10, reserva.getCodigo());

            return ps.executeUpdate() > 0;
        } finally {
            ConexionBD.cerrarRecursos(conn, ps);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM reserva_taller WHERE codigo = ?";

        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, codigo);

            return ps.executeUpdate() > 0;
        } finally {
            ConexionBD.cerrarRecursos(conn, ps);
        }
    }

    private void asignarParametrosSubtipo(PreparedStatement ps, ReservaTaller reserva, int inicio) throws SQLException {
        if (reserva instanceof TallerQuimica quimica) {
            ps.setInt(inicio, quimica.getParticipantes());
            ps.setString(inicio + 1, quimica.getNivel());
            ps.setNull(inicio + 2, Types.VARCHAR);
            ps.setNull(inicio + 3, Types.VARCHAR);
        } else if (reserva instanceof TallerRobotica robotica) {
            ps.setNull(inicio, Types.INTEGER);
            ps.setNull(inicio + 1, Types.VARCHAR);
            ps.setString(inicio + 2, robotica.getKit());
            ps.setString(inicio + 3, robotica.getModalidad());
        }
    }

    private ReservaTaller mapearReserva(ResultSet rs) throws SQLException {
        Institucion institucion = new Institucion(
                rs.getString("inst_codigo"),
                rs.getString("inst_nombre"),
                rs.getString("inst_correo")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String descripcion = rs.getString("descripcion");
        int sesiones = rs.getInt("cantidad_sesiones");
        String estado = rs.getString("estado");

        if ("TallerQuimica".equals(tipo)) {
            return new TallerQuimica(
                    codigo, descripcion, sesiones, estado, institucion,
                    rs.getInt("participantes"),
                    rs.getString("nivel")
            );
        } else {
            return new TallerRobotica(
                    codigo, descripcion, sesiones, estado, institucion,
                    rs.getString("kit"),
                    rs.getString("modalidad")
            );
        }
    }
}
