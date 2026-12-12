package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {

    private static final String URL = "jdbc:sqlite:ecommerce.db";
    private static ConexionBD instancia;
    private Connection conexion;

    private ConexionBD() throws SQLException {
        conectar();
    }

    private void conectar() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
            this.conexion = DriverManager.getConnection(URL);
            activarClavesForaneas();
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver SQLite JDBC en el proyecto.", e);
        }
    }

    private void activarClavesForaneas() throws SQLException {
        Statement stmt = null;
        try {
            stmt = this.conexion.createStatement();
            stmt.execute("PRAGMA foreign_keys = ON;");
        } finally {
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    public static synchronized ConexionBD getInstancia() throws SQLException {
        if (instancia == null) {
            instancia = new ConexionBD();
        } else if (instancia.conexion == null || instancia.conexion.isClosed()) {
            instancia.conectar();
        }
        return instancia;
    }

    public Connection getConexion() throws SQLException {
        if (this.conexion == null || this.conexion.isClosed()) {
            conectar();
        }
        return this.conexion;
    }

    public void iniciarTransaccion() throws SQLException {
        Connection conn = getConexion();
        if (conn.getAutoCommit()) {
            conn.setAutoCommit(false);
        }
    }

    public void confirmarTransaccion() throws SQLException {
        if (this.conexion != null && !this.conexion.isClosed() && !this.conexion.getAutoCommit()) {
            this.conexion.commit();
            this.conexion.setAutoCommit(true);
        }
    }

    public void revertirTransaccion() {
        try {
            if (this.conexion != null && !this.conexion.isClosed() && !this.conexion.getAutoCommit()) {
                this.conexion.rollback();
                this.conexion.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error al revertir la transacción: " + e.getMessage());
        }
    }

    public void cerrarConexion() {
        try {
            if (this.conexion != null && !this.conexion.isClosed()) {
                this.conexion.close();
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar la conexión con SQLite: " + e.getMessage());
        }
    }
}