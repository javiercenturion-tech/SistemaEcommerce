package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import database.ConexionBD;
import exceptions.DatosInvalidosException;
import model.Calificacion;
import model.Devolucion;
import model.OrdenCompra;
import model.Producto;
import model.Reclamo;
import model.Usuario;

public class PostVentaDAOImpl implements PostVentaDAO {

    private UsuarioDAO usuarioDAO;
    private ProductoDAO productoDAO;
    private OrdenCompraDAO ordenCompraDAO;

    public PostVentaDAOImpl() {
        this.usuarioDAO = new UsuarioDAOImpl();
        this.productoDAO = new ProductoDAOImpl();
        this.ordenCompraDAO = new OrdenCompraDAOImpl();
    }

    @Override
    public void guardarDevolucion(Devolucion devolucion) throws SQLException, DatosInvalidosException {
        String sql = "INSERT INTO devoluciones (orden_id, producto_id, cantidad, motivo, estado, "
                + "fecha_solicitud, monto_reembolso) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, devolucion.getOrden().getId());
            ps.setInt(2, devolucion.getProducto().getId());
            ps.setInt(3, devolucion.getCantidad());
            ps.setString(4, devolucion.getMotivo());
            ps.setString(5, devolucion.getEstado());
            ps.setString(6, devolucion.getFechaSolicitud());
            ps.setDouble(7, devolucion.getMontoReembolso());
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                devolucion.setId(rs.getInt(1));
            }
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public void actualizarDevolucion(Devolucion devolucion) throws SQLException, DatosInvalidosException {
        String sql = "UPDATE devoluciones SET estado = ? WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, devolucion.getEstado());
            ps.setInt(2, devolucion.getId());
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public Devolucion buscarDevolucionPorId(int id) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, orden_id, producto_id, cantidad, motivo, estado, fecha_solicitud, monto_reembolso "
                + "FROM devoluciones WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearDevolucion(rs);
            }
            return null;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public List<Devolucion> listarDevoluciones() throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, orden_id, producto_id, cantidad, motivo, estado, fecha_solicitud, monto_reembolso "
                + "FROM devoluciones ORDER BY id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Devolucion> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearDevolucion(rs));
            }
            return lista;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public List<Devolucion> listarDevolucionesPorUsuario(int usuarioId) throws SQLException, DatosInvalidosException {
        String sql = "SELECT d.id, d.orden_id, d.producto_id, d.cantidad, d.motivo, d.estado, "
                + "d.fecha_solicitud, d.monto_reembolso "
                + "FROM devoluciones d "
                + "INNER JOIN ordenes_compra o ON d.orden_id = o.id "
                + "WHERE o.usuario_id = ? ORDER BY d.id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Devolucion> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, usuarioId);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearDevolucion(rs));
            }
            return lista;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public void guardarReclamo(Reclamo reclamo) throws SQLException, DatosInvalidosException {
        String sql = "INSERT INTO reclamos (usuario_id, orden_id, asunto, descripcion, respuesta, "
                + "estado, fecha_creacion) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, reclamo.getUsuario().getId());
            if (reclamo.getOrden() != null && reclamo.getOrden().getId() > 0) {
                ps.setInt(2, reclamo.getOrden().getId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, reclamo.getAsunto());
            ps.setString(4, reclamo.getDescripcion());
            ps.setString(5, reclamo.getRespuesta());
            ps.setString(6, reclamo.getEstado());
            ps.setString(7, reclamo.getFechaCreacion());
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                reclamo.setId(rs.getInt(1));
            }
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public void actualizarReclamo(Reclamo reclamo) throws SQLException, DatosInvalidosException {
        String sql = "UPDATE reclamos SET respuesta = ?, estado = ? WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, reclamo.getRespuesta());
            ps.setString(2, reclamo.getEstado());
            ps.setInt(3, reclamo.getId());
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public Reclamo buscarReclamoPorId(int id) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, usuario_id, orden_id, asunto, descripcion, respuesta, estado, fecha_creacion "
                + "FROM reclamos WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearReclamo(rs);
            }
            return null;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public List<Reclamo> listarReclamos() throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, usuario_id, orden_id, asunto, descripcion, respuesta, estado, fecha_creacion "
                + "FROM reclamos ORDER BY id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Reclamo> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearReclamo(rs));
            }
            return lista;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public List<Reclamo> listarReclamosPorUsuario(int usuarioId) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, usuario_id, orden_id, asunto, descripcion, respuesta, estado, fecha_creacion "
                + "FROM reclamos WHERE usuario_id = ? ORDER BY id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Reclamo> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, usuarioId);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearReclamo(rs));
            }
            return lista;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public void guardarCalificacion(Calificacion calificacion) throws SQLException, DatosInvalidosException {
        String sql = "INSERT INTO calificaciones (usuario_id, producto_id, puntuacion, comentario, fecha) "
                + "VALUES (?, ?, ?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, calificacion.getUsuario().getId());
            ps.setInt(2, calificacion.getProducto().getId());
            ps.setInt(3, calificacion.getPuntuacion());
            ps.setString(4, calificacion.getComentario());
            ps.setString(5, calificacion.getFecha());
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                calificacion.setId(rs.getInt(1));
            }
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public List<Calificacion> listarCalificacionesPorProducto(int productoId)
            throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, usuario_id, producto_id, puntuacion, comentario, fecha "
                + "FROM calificaciones WHERE producto_id = ? ORDER BY id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Calificacion> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, productoId);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearCalificacion(rs));
            }
            return lista;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public List<Calificacion> listarTodasCalificaciones() throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, usuario_id, producto_id, puntuacion, comentario, fecha "
                + "FROM calificaciones ORDER BY id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Calificacion> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearCalificacion(rs));
            }
            return lista;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    private Devolucion mapearDevolucion(ResultSet rs) throws SQLException, DatosInvalidosException {
        int id = rs.getInt("id");
        int ordenId = rs.getInt("orden_id");
        int productoId = rs.getInt("producto_id");
        int cantidad = rs.getInt("cantidad");
        String motivo = rs.getString("motivo");
        String estado = rs.getString("estado");
        String fechaSolicitud = rs.getString("fecha_solicitud");
        double montoReembolso = rs.getDouble("monto_reembolso");

        OrdenCompra orden = ordenCompraDAO.buscarPorId(ordenId);
        Producto producto = productoDAO.buscarPorId(productoId);
        return new Devolucion(id, orden, producto, cantidad, motivo, estado, fechaSolicitud, montoReembolso);
    }

    private Reclamo mapearReclamo(ResultSet rs) throws SQLException, DatosInvalidosException {
        int id = rs.getInt("id");
        int usuarioId = rs.getInt("usuario_id");
        int ordenId = rs.getInt("orden_id");
        boolean sinOrden = rs.wasNull();
        String asunto = rs.getString("asunto");
        String descripcion = rs.getString("descripcion");
        String respuesta = rs.getString("respuesta");
        String estado = rs.getString("estado");
        String fechaCreacion = rs.getString("fecha_creacion");

        Usuario usuario = usuarioDAO.buscarPorId(usuarioId);
        OrdenCompra orden = sinOrden ? null : ordenCompraDAO.buscarPorId(ordenId);
        return new Reclamo(id, usuario, orden, asunto, descripcion, respuesta, estado, fechaCreacion);
    }

    private Calificacion mapearCalificacion(ResultSet rs) throws SQLException, DatosInvalidosException {
        int id = rs.getInt("id");
        int usuarioId = rs.getInt("usuario_id");
        int productoId = rs.getInt("producto_id");
        int puntuacion = rs.getInt("puntuacion");
        String comentario = rs.getString("comentario");
        String fecha = rs.getString("fecha");

        Usuario usuario = usuarioDAO.buscarPorId(usuarioId);
        Producto producto = productoDAO.buscarPorId(productoId);
        return new Calificacion(id, usuario, producto, puntuacion, comentario, fecha);
    }
}