package crud;

import conexion.Conexion;
import model.Socio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SocioCRUD {

    public boolean crearSocio(Socio s) throws SQLException {
        String sql = "INSERT INTO socios (nombre, apellido, dni, telefono) VALUES (?, ?, ?, ?)";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getNombre());
            ps.setString(2, s.getApellido());
            ps.setString(3, s.getDni());
            ps.setString(4, s.getTelefono());
            int filas = ps.executeUpdate();
            if (filas == 0) return false;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) s.setId(rs.getInt(1));
            }
            return true;
        }
    }

    public Socio buscarPorDni(String dni) throws SQLException {
        String sql = "SELECT id, nombre, apellido, dni, telefono FROM socios WHERE dni = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Socio s = new Socio();
                    s.setId(rs.getInt("id"));
                    s.setNombre(rs.getString("nombre"));
                    s.setApellido(rs.getString("apellido"));
                    s.setDni(rs.getString("dni"));
                    s.setTelefono(rs.getString("telefono"));
                    return s;
                } else return null;
            }
        }
    }

    public List<Socio> listarTodos() throws SQLException {
        List<Socio> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, dni, telefono FROM socios";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Socio s = new Socio();
                s.setId(rs.getInt("id"));
                s.setNombre(rs.getString("nombre"));
                s.setApellido(rs.getString("apellido"));
                s.setDni(rs.getString("dni"));
                s.setTelefono(rs.getString("telefono"));
                lista.add(s);
            }
        }
        return lista;
    }

    public boolean actualizar(Socio s) throws SQLException {
        String sql = "UPDATE socios SET nombre = ?, apellido = ?, dni = ?, telefono = ? WHERE id = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getNombre());
            ps.setString(2, s.getApellido());
            ps.setString(3, s.getDni());
            ps.setString(4, s.getTelefono());
            ps.setInt(5, s.getId());
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }


    public boolean darBajaSiSinPendientes(int socioId) throws SQLException {
        String checkSql = "SELECT COUNT(*) AS c FROM prestamos WHERE socio_id = ? AND estado = 'PRESTADO'";
        String delSql = "DELETE FROM socios WHERE id = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement check = conn.prepareStatement(checkSql)) {
            check.setInt(1, socioId);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next() && rs.getInt("c") > 0) return false;
            }
            try (PreparedStatement del = conn.prepareStatement(delSql)) {
                del.setInt(1, socioId);
                int filas = del.executeUpdate();
                return filas > 0;
            }
        }
    }
}
