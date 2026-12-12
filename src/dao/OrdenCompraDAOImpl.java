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
import model.Envio;
import model.ItemCarrito;
import model.OrdenCompra;
import model.Pago;
import model.Producto;
import model.Usuario;

public class OrdenCompraDAOImpl implements OrdenCompraDAO {

    private UsuarioDAO usuarioDAO;
    private ProductoDAO productoDAO;
    private EnvioDAO envioDAO;
    private PagoDAO pagoDAO;

    public OrdenCompraDAOImpl() {
        this.usuarioDAO = new UsuarioDAOImpl();
        this.productoDAO = new ProductoDAOImpl();
        this.envioDAO = new EnvioDAOImpl();
        this.pagoDAO = new PagoDAOImpl();
    }

    @Override
    public void guardar(OrdenCompra orden) throws SQLException, DatosInvalidosException {
        if (orden.getEnvio().getId() == 0) {
            envioDAO.guardar(orden.getEnvio());
        }
        if (orden.getPago() != null && orden.getPago().getId() == 0) {
            pagoDAO.guardar(orden.getPago());
        }

        String sqlOrden = "INSERT INTO ordenes_compra (usuario_id, envio_id, pago_id, fecha_creacion, "
                + "estado, subtotal, total) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sqlOrden, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, orden.getCliente().getId());
            ps.setInt(2, orden.getEnvio().getId());
            if (orden.getPago() != null) {
                ps.setInt(3, orden.getPago().getId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, orden.getFechaCreacion());
            ps.setString(5, orden.getEstado());
            ps.setDouble(6, orden.getSubtotal());
            ps.setDouble(7, orden.getTotal());
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                orden.setId(rs.getInt(1));
            }
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }

        guardarItemsDeOrden(conn, orden.getId(), orden.getItems());
    }

    private void guardarItemsDeOrden(Connection conn, int ordenId, List<ItemCarrito> items) throws SQLException {
        String sqlItem = "INSERT INTO orden_items (orden_id, producto_id, cantidad, precio_unitario, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sqlItem);
            for (ItemCarrito item : items) {
                ps.setInt(1, ordenId);
                ps.setInt(2, item.getProducto().getId());
                ps.setInt(3, item.getCantidad());
                ps.setDouble(4, item.getPrecioUnitario());
                ps.setDouble(5, item.getSubtotal());
                ps.executeUpdate();
            }
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public void actualizar(OrdenCompra orden) throws SQLException, DatosInvalidosException {
        if (orden.getPago() != null && orden.getPago().getId() == 0) {
            pagoDAO.guardar(orden.getPago());
        }

        String sql = "UPDATE ordenes_compra SET pago_id = ?, estado = ?, subtotal = ?, total = ? WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            if (orden.getPago() != null) {
                ps.setInt(1, orden.getPago().getId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, orden.getEstado());
            ps.setDouble(3, orden.getSubtotal());
            ps.setDouble(4, orden.getTotal());
            ps.setInt(5, orden.getId());
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public OrdenCompra buscarPorId(int id) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, usuario_id, envio_id, pago_id, fecha_creacion, estado, subtotal, total "
                + "FROM ordenes_compra WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearOrden(rs);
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
    public OrdenCompra buscarPorEnvioId(int envioId) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, usuario_id, envio_id, pago_id, fecha_creacion, estado, subtotal, total "
                + "FROM ordenes_compra WHERE envio_id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, envioId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearOrden(rs);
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
    public List<OrdenCompra> listarTodos() throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, usuario_id, envio_id, pago_id, fecha_creacion, estado, subtotal, total "
                + "FROM ordenes_compra ORDER BY id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<OrdenCompra> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearOrden(rs));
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
    public List<OrdenCompra> listarPorUsuario(int usuarioId) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, usuario_id, envio_id, pago_id, fecha_creacion, estado, subtotal, total "
                + "FROM ordenes_compra WHERE usuario_id = ? ORDER BY id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<OrdenCompra> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, usuarioId);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearOrden(rs));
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
    public List<OrdenCompra> listarPorEstado(String estado) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, usuario_id, envio_id, pago_id, fecha_creacion, estado, subtotal, total "
                + "FROM ordenes_compra WHERE estado = ? ORDER BY id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<OrdenCompra> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, estado);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearOrden(rs));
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

    private OrdenCompra mapearOrden(ResultSet rs) throws SQLException, DatosInvalidosException {
        int ordenId = rs.getInt("id");
        int usuarioId = rs.getInt("usuario_id");
        int envioId = rs.getInt("envio_id");
        int pagoId = rs.getInt("pago_id");
        boolean sinPago = rs.wasNull();
        String fechaCreacion = rs.getString("fecha_creacion");
        String estado = rs.getString("estado");
        double subtotal = rs.getDouble("subtotal");
        double total = rs.getDouble("total");

        Usuario cliente = usuarioDAO.buscarPorId(usuarioId);
        Envio envio = envioDAO.buscarPorId(envioId);
        Pago pago = sinPago ? null : pagoDAO.buscarPorId(pagoId);
        List<ItemCarrito> items = cargarItemsDeOrden(ordenId);

        return new OrdenCompra(ordenId, cliente, items, envio, pago, fechaCreacion, estado, subtotal, total);
    }

    private List<ItemCarrito> cargarItemsDeOrden(int ordenId) throws SQLException, DatosInvalidosException {
        String sql = "SELECT producto_id, cantidad, precio_unitario FROM orden_items WHERE orden_id = ? ORDER BY id ASC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<ItemCarrito> items = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, ordenId);
            rs = ps.executeQuery();
            while (rs.next()) {
                int productoId = rs.getInt("producto_id");
                int cantidad = rs.getInt("cantidad");
                double precioUnitario = rs.getDouble("precio_unitario");
                Producto producto = productoDAO.buscarPorId(productoId);
                items.add(new ItemCarrito(producto, cantidad, precioUnitario));
            }
            return items;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }
}