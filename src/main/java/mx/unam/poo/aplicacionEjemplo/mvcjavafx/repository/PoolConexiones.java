package mx.unam.poo.aplicacionEjemplo.mvcjavafx.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class PoolConexiones {

    private static final String URL_BD = "jdbc:mariadb://localhost:3306/puntoVenta?serverTimezone=America/Mexico_City";
    private static final String USUARIO = "root";
    private static final String CONTRASENIA = "12345";
    private static final int TAMANO_POOL = 10;
    private static final BlockingQueue<Connection> pool;

    static {
        pool = new ArrayBlockingQueue<>(TAMANO_POOL);
        for (int i = 0; i < TAMANO_POOL; i++) {
            try {
                pool.add(DriverManager.getConnection(URL_BD, USUARIO, CONTRASENIA));
            } catch (SQLException e) {
                break;
            }
        }
    }

    public static Connection obtenerConexion() throws SQLException {
        Connection conn = pool.poll();
        if (conn == null || conn.isClosed()) {
            return DriverManager.getConnection(URL_BD, USUARIO, CONTRASENIA);
        }
        return conn;
    }

    public static void liberarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    if (!pool.offer(conn)) {
                        conn.close();
                    }
                }
            } catch (SQLException e) {
            }
        }
    }
}
