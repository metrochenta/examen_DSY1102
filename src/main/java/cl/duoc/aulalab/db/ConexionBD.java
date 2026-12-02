package cl.duoc.aulalab.db;

import java.sql.*;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/aulalab_db?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true";
    private static final String USER = "aulalab_user";
    private static final String PASSWORD = "aulalab123"; // <-- Pon aquí tu clave de MySQL Workbench

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void cerrarRecursos(Connection conn, PreparedStatement ps, ResultSet rs) {
        try {
            if (rs != null) rs.close();
        } catch (SQLException ignored) {}
        try {
            if (ps != null) ps.close();
        } catch (SQLException ignored) {}
        try {
            if (conn != null) conn.close();
        } catch (SQLException ignored) {}
    }

    public static void cerrarRecursos(Connection conn, PreparedStatement ps) {
        cerrarRecursos(conn, ps, null);
    }
}
