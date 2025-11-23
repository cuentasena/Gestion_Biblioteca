package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
 * Clase utilitaria para obtener conexiones JDBC.
 * Usa el patrón simple: método estático getConnection().
 */
public class Conexion {
    // Cambia estos valores a los tuyos
    private static final String DB_URL = "jdbc:mysql://localhost:3306/biblioteca?useSSL=false&serverTimezone=UTC";
    private static final String USER = "cuentasena";
    private static final String PASS = "123456";

    // método para obtener una conexión. Maneja SQLException y la propaga.
    public static Connection getConnection() throws SQLException {
        // DriverManager busca el driver por la URL y devuelve Connection
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }
}
