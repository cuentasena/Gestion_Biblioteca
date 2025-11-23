package crud;

import conexion.Conexion;
import model.Prestamo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrestamoCRUD {

    private LibroCRUD libroCRUD = new LibroCRUD();


    public boolean prestarLibro(Prestamo p) throws SQLException {

        boolean ok = libroCRUD.descontarDisponibilidad(p.getLibroIsbn());
        if (!ok)
            return false;

        String sql = "INSERT INTO prestamos (libro_isbn, socio_id, fecha_prestamo, fecha_devolucion_prevista, estado) VALUES (?, ?, ?, ?, 'PRESTADO')";
        try (Connection conn = Conexion.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getLibroIsbn());
            ps.setInt(2, p.getSocioId());
            ps.setDate(3, p.getFechaPrestamo());
            ps.setDate(4, p.getFechaDevolucionPrevista());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                libroCRUD.aumentarDisponibilidad(p.getLibroIsbn());
                return false;
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next())
                    p.setId(rs.getInt(1));
            }
            return true;
        }
    }


    public boolean devolverLibro(int prestamoId, Date fechaDevolucionReal) throws SQLException {
        String selectSql = "SELECT libro_isbn, estado FROM prestamos WHERE id = ?";
        String updateSql = "UPDATE prestamos SET fecha_devolucion_real = ?, estado = 'DEVUELTO' WHERE id = ?";

        try (Connection conn = Conexion.getConnection();
                PreparedStatement select = conn.prepareStatement(selectSql)) {
            select.setInt(1, prestamoId);
            try (ResultSet rs = select.executeQuery()) {
                if (!rs.next())
                    return false; 
                String estado = rs.getString("estado");
                if ("DEVUELTO".equals(estado))
                    return false;
                String isbn = rs.getString("libro_isbn");

                try (PreparedStatement update = conn.prepareStatement(updateSql)) {
                    update.setDate(1, fechaDevolucionReal);
                    update.setInt(2, prestamoId);
                    int filas = update.executeUpdate();
                    if (filas > 0) {
                        libroCRUD.aumentarDisponibilidad(isbn);
                        return true;
                    } else
                        return false;
                }
            }
        }
    }

    public List<Prestamo> listarActivos() throws SQLException {
        String sql = "SELECT id, libro_isbn, socio_id, fecha_prestamo, fecha_devolucion_prevista FROM prestamos WHERE estado = 'PRESTADO'";
        List<Prestamo> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Prestamo p = new Prestamo();
                p.setId(rs.getInt("id"));
                p.setLibroIsbn(rs.getString("libro_isbn"));
                p.setSocioId(rs.getInt("socio_id"));
                p.setFechaPrestamo(rs.getDate("fecha_prestamo"));
                p.setFechaDevolucionPrevista(rs.getDate("fecha_devolucion_prevista"));
                p.setEstado("PRESTADO");
                lista.add(p);
            }
        }
        return lista;
    }

    public List<Prestamo> listarPorSocio(int socioId) throws SQLException {
        String sql = "SELECT id, libro_isbn, socio_id, fecha_prestamo, fecha_devolucion_prevista, fecha_devolucion_real, estado FROM prestamos WHERE socio_id = ?";
        List<Prestamo> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, socioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Prestamo p = new Prestamo();
                    p.setId(rs.getInt("id"));
                    p.setLibroIsbn(rs.getString("libro_isbn"));
                    p.setSocioId(rs.getInt("socio_id"));
                    p.setFechaPrestamo(rs.getDate("fecha_prestamo"));
                    p.setFechaDevolucionPrevista(rs.getDate("fecha_devolucion_prevista"));
                    p.setFechaDevolucionReal(rs.getDate("fecha_devolucion_real"));
                    p.setEstado(rs.getString("estado"));
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    public List<String> librosPrestadosConSocio() throws SQLException {
        String sql = "SELECT p.libro_isbn, l.titulo, s.nombre, s.apellido, p.fecha_prestamo FROM prestamos p " +
                "JOIN libros l ON p.libro_isbn = l.isbn " +
                "JOIN socios s ON p.socio_id = s.id " +
                "WHERE p.estado = 'PRESTADO'";
        List<String> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String line = String.format("ISBN: %s - %s | Prestado a: %s %s | Fecha: %s",
                        rs.getString("libro_isbn"),
                        rs.getString("titulo"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getDate("fecha_prestamo").toString());
                lista.add(line);
            }
        }
        return lista;
    }
}
