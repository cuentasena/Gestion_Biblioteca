package crud;

import conexion.Conexion;
import model.Libro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LibroCRUD {

    public boolean agregarLibro(Libro libro) throws SQLException {
        String sql = "INSERT INTO libros (isbn, titulo, autor_id, ano_publicacion, cantidad_total, cantidad_disponible) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, libro.getIsbn());
            ps.setString(2, libro.getTitulo());
            if (libro.getAutorId() != null) ps.setInt(3, libro.getAutorId()); else ps.setNull(3, Types.INTEGER);
            if (libro.getAnoPublicacion() != null) ps.setInt(4, libro.getAnoPublicacion()); else ps.setNull(4, Types.INTEGER);
            ps.setInt(5, libro.getCantidadTotal());
            ps.setInt(6, libro.getCantidadDisponible());
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    public Libro buscarPorIsbn(String isbn) throws SQLException {
        String sql = "SELECT isbn, titulo, autor_id, ano_publicacion, cantidad_total, cantidad_disponible FROM libros WHERE isbn = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Libro l = new Libro();
                    l.setIsbn(rs.getString("isbn"));
                    l.setTitulo(rs.getString("titulo"));
                    int aId = rs.getInt("autor_id");
                    if (!rs.wasNull()) l.setAutorId(aId);
                    int year = rs.getInt("ano_publicacion");
                    if (!rs.wasNull()) l.setAnoPublicacion(year);
                    l.setCantidadTotal(rs.getInt("cantidad_total"));
                    l.setCantidadDisponible(rs.getInt("cantidad_disponible"));
                    return l;
                } else return null;
            }
        }
    }

    public List<Libro> buscarPorTitulo(String titulo) throws SQLException {
        String sql = "SELECT isbn, titulo, autor_id, ano_publicacion, cantidad_total, cantidad_disponible FROM libros WHERE titulo LIKE ?";
        List<Libro> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + titulo + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Libro l = new Libro();
                    l.setIsbn(rs.getString("isbn"));
                    l.setTitulo(rs.getString("titulo"));
                    int aId = rs.getInt("autor_id");
                    if (!rs.wasNull()) l.setAutorId(aId);
                    int year = rs.getInt("ano_publicacion");
                    if (!rs.wasNull()) l.setAnoPublicacion(year);
                    l.setCantidadTotal(rs.getInt("cantidad_total"));
                    l.setCantidadDisponible(rs.getInt("cantidad_disponible"));
                    lista.add(l);
                }
            }
        }
        return lista;
    }

    public List<Libro> listarTodos() throws SQLException {
        String sql = "SELECT isbn, titulo, autor_id, ano_publicacion, cantidad_total, cantidad_disponible FROM libros";
        List<Libro> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Libro l = new Libro();
                l.setIsbn(rs.getString("isbn"));
                l.setTitulo(rs.getString("titulo"));
                int aId = rs.getInt("autor_id");
                if (!rs.wasNull()) l.setAutorId(aId);
                int year = rs.getInt("ano_publicacion");
                if (!rs.wasNull()) l.setAnoPublicacion(year);
                l.setCantidadTotal(rs.getInt("cantidad_total"));
                l.setCantidadDisponible(rs.getInt("cantidad_disponible"));
                lista.add(l);
            }
        }
        return lista;
    }

    public boolean actualizar(Libro libro) throws SQLException {
        String sql = "UPDATE libros SET titulo = ?, autor_id = ?, ano_publicacion = ?, cantidad_total = ?, cantidad_disponible = ? WHERE isbn = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, libro.getTitulo());
            if (libro.getAutorId() != null) ps.setInt(2, libro.getAutorId()); else ps.setNull(2, Types.INTEGER);
            if (libro.getAnoPublicacion() != null) ps.setInt(3, libro.getAnoPublicacion()); else ps.setNull(3, Types.INTEGER);
            ps.setInt(4, libro.getCantidadTotal());
            ps.setInt(5, libro.getCantidadDisponible());
            ps.setString(6, libro.getIsbn());
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    public boolean eliminarSiSinPrestamos(String isbn) throws SQLException {
        String checkSql = "SELECT COUNT(*) AS c FROM prestamos WHERE libro_isbn = ? AND estado = 'PRESTADO'";
        String delSql = "DELETE FROM libros WHERE isbn = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement check = conn.prepareStatement(checkSql)) {
            check.setString(1, isbn);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next() && rs.getInt("c") > 0) {
                    return false;
                }
            }

            try (PreparedStatement del = conn.prepareStatement(delSql)) {
                del.setString(1, isbn);
                int filas = del.executeUpdate();
                return filas > 0;
            }
        }
    }

    public boolean descontarDisponibilidad(String isbn) throws SQLException {
        String sql = "UPDATE libros SET cantidad_disponible = cantidad_disponible - 1 WHERE isbn = ? AND cantidad_disponible > 0";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    public boolean aumentarDisponibilidad(String isbn) throws SQLException {
        String sql = "UPDATE libros SET cantidad_disponible = cantidad_disponible + 1 WHERE isbn = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }
}
