package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import model.Rol;

public class InicializadorBD {

    public static void inicializarBaseDatos() throws SQLException {
        Connection conn = ConexionBD.getInstancia().getConexion();
        crearTablas(conn);
        cargarRolesIniciales(conn);
        cargarUsuariosIniciales(conn);
        cargarCategoriasIniciales(conn);
    }

    private static void crearTablas(Connection conn) throws SQLException {
        Statement stmt = null;
        try {
            stmt = conn.createStatement();

            stmt.execute("CREATE TABLE IF NOT EXISTS roles ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nombre TEXT NOT NULL UNIQUE, "
                    + "descripcion TEXT NOT NULL"
                    + ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS usuarios ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nombre TEXT NOT NULL, "
                    + "apellido TEXT NOT NULL, "
                    + "email TEXT NOT NULL UNIQUE, "
                    + "contrasena TEXT NOT NULL, "
                    + "fecha_alta TEXT NOT NULL, "
                    + "activo INTEGER NOT NULL DEFAULT 1, "
                    + "rol_id INTEGER NOT NULL, "
                    + "FOREIGN KEY (rol_id) REFERENCES roles(id)"
                    + ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS categorias ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nombre TEXT NOT NULL UNIQUE, "
                    + "descripcion TEXT NOT NULL, "
                    + "activa INTEGER NOT NULL DEFAULT 1"
                    + ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS productos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "tipo_producto TEXT NOT NULL, "
                    + "codigo TEXT NOT NULL UNIQUE, "
                    + "nombre TEXT NOT NULL, "
                    + "descripcion TEXT NOT NULL, "
                    + "precio_base REAL NOT NULL, "
                    + "categoria_id INTEGER NOT NULL, "
                    + "stock INTEGER NOT NULL, "
                    + "peso REAL NOT NULL DEFAULT 0, "
                    + "estado TEXT NOT NULL, "
                    + "porcentaje_descuento REAL NOT NULL DEFAULT 0, "
                    + "costo_embalaje REAL DEFAULT 0, "
                    + "formato_licencia TEXT, "
                    + "impuesto_importacion REAL DEFAULT 0, "
                    + "FOREIGN KEY (categoria_id) REFERENCES categorias(id)"
                    + ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS movimientos_inventario ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "producto_id INTEGER NOT NULL, "
                    + "tipo_movimiento TEXT NOT NULL, "
                    + "cantidad INTEGER NOT NULL, "
                    + "stock_anterior INTEGER NOT NULL, "
                    + "stock_nuevo INTEGER NOT NULL, "
                    + "motivo TEXT NOT NULL, "
                    + "fecha TEXT NOT NULL, "
                    + "FOREIGN KEY (producto_id) REFERENCES productos(id)"
                    + ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS carrito_items ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "usuario_id INTEGER NOT NULL, "
                    + "producto_id INTEGER NOT NULL, "
                    + "cantidad INTEGER NOT NULL, "
                    + "UNIQUE (usuario_id, producto_id), "
                    + "FOREIGN KEY (usuario_id) REFERENCES usuarios(id), "
                    + "FOREIGN KEY (producto_id) REFERENCES productos(id)"
                    + ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS envios ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "tipo_envio TEXT NOT NULL, "
                    + "direccion_destino TEXT NOT NULL, "
                    + "costo_envio REAL NOT NULL, "
                    + "estado TEXT NOT NULL, "
                    + "fecha_creacion TEXT NOT NULL, "
                    + "codigo_seguimiento TEXT NOT NULL UNIQUE"
                    + ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS pagos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "monto REAL NOT NULL, "
                    + "fecha_pago TEXT NOT NULL, "
                    + "estado TEXT NOT NULL, "
                    + "metodo_pago TEXT NOT NULL, "
                    + "dato_principal TEXT NOT NULL, "
                    + "dato_secundario TEXT, "
                    + "cuotas INTEGER NOT NULL DEFAULT 1, "
                    + "referencia_transaccion TEXT NOT NULL UNIQUE"
                    + ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS ordenes_compra ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "usuario_id INTEGER NOT NULL, "
                    + "envio_id INTEGER NOT NULL, "
                    + "pago_id INTEGER, "
                    + "fecha_creacion TEXT NOT NULL, "
                    + "estado TEXT NOT NULL, "
                    + "subtotal REAL NOT NULL, "
                    + "total REAL NOT NULL, "
                    + "FOREIGN KEY (usuario_id) REFERENCES usuarios(id), "
                    + "FOREIGN KEY (envio_id) REFERENCES envios(id), "
                    + "FOREIGN KEY (pago_id) REFERENCES pagos(id)"
                    + ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS orden_items ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "orden_id INTEGER NOT NULL, "
                    + "producto_id INTEGER NOT NULL, "
                    + "cantidad INTEGER NOT NULL, "
                    + "precio_unitario REAL NOT NULL, "
                    + "subtotal REAL NOT NULL, "
                    + "FOREIGN KEY (orden_id) REFERENCES ordenes_compra(id), "
                    + "FOREIGN KEY (producto_id) REFERENCES productos(id)"
                    + ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS devoluciones ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "orden_id INTEGER NOT NULL, "
                    + "producto_id INTEGER NOT NULL, "
                    + "cantidad INTEGER NOT NULL, "
                    + "motivo TEXT NOT NULL, "
                    + "estado TEXT NOT NULL, "
                    + "fecha_solicitud TEXT NOT NULL, "
                    + "monto_reembolso REAL NOT NULL, "
                    + "FOREIGN KEY (orden_id) REFERENCES ordenes_compra(id), "
                    + "FOREIGN KEY (producto_id) REFERENCES productos(id)"
                    + ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS reclamos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "usuario_id INTEGER NOT NULL, "
                    + "orden_id INTEGER, "
                    + "asunto TEXT NOT NULL, "
                    + "descripcion TEXT NOT NULL, "
                    + "respuesta TEXT, "
                    + "estado TEXT NOT NULL, "
                    + "fecha_creacion TEXT NOT NULL, "
                    + "FOREIGN KEY (usuario_id) REFERENCES usuarios(id), "
                    + "FOREIGN KEY (orden_id) REFERENCES ordenes_compra(id)"
                    + ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS calificaciones ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "usuario_id INTEGER NOT NULL, "
                    + "producto_id INTEGER NOT NULL, "
                    + "puntuacion INTEGER NOT NULL, "
                    + "comentario TEXT NOT NULL, "
                    + "fecha TEXT NOT NULL, "
                    + "FOREIGN KEY (usuario_id) REFERENCES usuarios(id), "
                    + "FOREIGN KEY (producto_id) REFERENCES productos(id)"
                    + ");");

        } finally {
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    private static boolean tablaVacia(Connection conn, String nombreTabla) throws SQLException {
        Statement stmt = null;
        ResultSet rs = null;
        try {
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT COUNT(*) FROM " + nombreTabla);
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
            return true;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    private static void cargarRolesIniciales(Connection conn) throws SQLException {
        if (!tablaVacia(conn, "roles")) {
            return;
        }

        String sql = "INSERT INTO roles (nombre, descripcion) VALUES (?, ?)";
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);

            insertarRol(ps, Rol.ADMINISTRADOR, "Acceso total a usuarios, catálogo, inventario, ventas y reportes");
            insertarRol(ps, Rol.CLIENTE, "Compra de productos, gestión de carrito, devoluciones, reclamos y calificaciones");
            insertarRol(ps, Rol.OPERADOR_VENTAS, "Gestión comercial de productos, órdenes, pagos, devoluciones y reclamos");
            insertarRol(ps, Rol.RESPONSABLE_LOGISTICA, "Control de inventario, movimientos de stock y seguimiento de envíos");
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    private static void insertarRol(PreparedStatement ps, String nombre, String descripcion) throws SQLException {
        ps.setString(1, nombre);
        ps.setString(2, descripcion);
        ps.executeUpdate();
    }

    private static int obtenerIdRolPorNombre(Connection conn, String nombreRol) throws SQLException {
        String sql = "SELECT id FROM roles WHERE nombre = ?";
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, nombreRol);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
            throw new SQLException("No se encontró el rol inicial: " + nombreRol);
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    private static void cargarUsuariosIniciales(Connection conn) throws SQLException {
        if (!tablaVacia(conn, "usuarios")) {
            return;
        }

        int idAdmin = obtenerIdRolPorNombre(conn, Rol.ADMINISTRADOR);
        int idCliente = obtenerIdRolPorNombre(conn, Rol.CLIENTE);
        int idVentas = obtenerIdRolPorNombre(conn, Rol.OPERADOR_VENTAS);
        int idLogistica = obtenerIdRolPorNombre(conn, Rol.RESPONSABLE_LOGISTICA);

        String hoy = LocalDate.now().toString();
        String sql = "INSERT INTO usuarios (nombre, apellido, email, contrasena, fecha_alta, activo, rol_id) "
                + "VALUES (?, ?, ?, ?, ?, 1, ?)";

        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);

            insertarUsuarioInicial(ps, "Admin", "General", "admin@ecommerce.com", "admin123", hoy, idAdmin);
            insertarUsuarioInicial(ps, "Laura", "Gomez", "ventas@ecommerce.com", "ventas123", hoy, idVentas);
            insertarUsuarioInicial(ps, "Marcos", "Diaz", "logistica@ecommerce.com", "logistica123", hoy, idLogistica);
            insertarUsuarioInicial(ps, "Juan", "Perez", "cliente@ecommerce.com", "cliente123", hoy, idCliente);
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    private static void insertarUsuarioInicial(PreparedStatement ps, String nombre, String apellido,
                                               String email, String contrasena, String fechaAlta, int rolId)
            throws SQLException {
        ps.setString(1, nombre);
        ps.setString(2, apellido);
        ps.setString(3, email);
        ps.setString(4, contrasena);
        ps.setString(5, fechaAlta);
        ps.setInt(6, rolId);
        ps.executeUpdate();
    }

    private static void cargarCategoriasIniciales(Connection conn) throws SQLException {
        if (!tablaVacia(conn, "categorias")) {
            return;
        }

        String sql = "INSERT INTO categorias (nombre, descripcion, activa) VALUES (?, ?, 1)";
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);

            insertarCategoriaInicial(ps, "Tecnología", "Equipos informáticos, periféricos y hardware");
            insertarCategoriaInicial(ps, "Software Digital", "Licencias, suscripciones y descargas digitales");
            insertarCategoriaInicial(ps, "Importados", "Artículos internacionales con arancel de importación");
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    private static void insertarCategoriaInicial(PreparedStatement ps, String nombre, String descripcion)
            throws SQLException {
        ps.setString(1, nombre);
        ps.setString(2, descripcion);
        ps.executeUpdate();
    }
}