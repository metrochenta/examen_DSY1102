package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.db.ConexionBD;
import cl.duoc.aulalab.model.Institucion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstitucionMySqlDao implements InstitucionDao {

    @Override
    public List<Institucion> listarTodas() throws SQLException {
        List<Institucion> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre, correo FROM institucion ORDER BY codigo";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new Institucion(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                ));
            }
        } finally {
            ConexionBD.cerrarRecursos(conn, ps, rs);
        }
        return lista;
    }

    @Override
    public Institucion buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT codigo, nombre, correo FROM institucion WHERE codigo = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, codigo);
            rs = ps.executeQuery();

            if (rs.next()) {
                return new Institucion(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                );
            }
            return null;
        } finally {
            ConexionBD.cerrarRecursos(conn, ps, rs);
        }
    }

    @Override
    public boolean insertar(Institucion institucion) throws SQLException {
        String sql = "INSERT INTO institucion (codigo, nombre, correo) VALUES (?, ?, ?)";

        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, institucion.getCodigo());
            ps.setString(2, institucion.getNombre());
            ps.setString(3, institucion.getCorreo());

            return ps.executeUpdate() > 0;
        } finally {
            ConexionBD.cerrarRecursos(conn, ps);
        }
    }
}
