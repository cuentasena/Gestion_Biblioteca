package crud;

import conexion.Conexion;
import model.Autor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AutorCRUD {

    public int crearAutor(Autor autor) throws SQLException {
        String sql = "INSERT INTO autores (nombre, nacionalidad) VALUES (?, ?)";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, autor.getNombre());
            ps.setString(2, autor.getNacionalidad());
            int affected = ps.executeUpdate(); 
            if (affected == 0) {
                throw new SQLException("Crear autor falló, no se insertó fila.");
            }
            // obtener llave generada (id autoincrement)
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    autor.setId(id);
                    return id;
                } else {
                    throw new SQLException("Crear autor falló, no se obtuvo ID.");
                }
            }
        }
    }

    // Buscar por id
    public Autor buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, nacionalidad FROM autores WHERE id = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Autor a = new Autor();
                    a.setId(rs.getInt("id"));
                    a.setNombre(rs.getString("nombre"));
                    a.setNacionalidad(rs.getString("nacionalidad"));
                    return a;
                } else {
                    return null;
                }
            }
        }
    }

    // Listar todos
    public List<Autor> listarTodos() throws SQLException {
        String sql = "SELECT id, nombre, nacionalidad FROM autores";
        List<Autor> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Autor(rs.getInt("id"), rs.getString("nombre"), rs.getString("nacionalidad")));
            }
        }
        return lista;
    }

    // Actualizar
    public boolean actualizar(Autor autor) throws SQLException {
        String sql = "UPDATE autores SET nombre = ?, nacionalidad = ? WHERE id = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, autor.getNombre());
            ps.setString(2, autor.getNacionalidad());
            ps.setInt(3, autor.getId());
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    // Eliminar
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM autores WHERE id = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }
}
