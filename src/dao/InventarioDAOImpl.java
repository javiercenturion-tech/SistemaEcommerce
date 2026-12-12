package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import database.ConexionBD;
import exceptions.DatosInvalidosException;
import model.MovimientoInventario;
import model.Producto;

public class InventarioDAOImpl implements InventarioDAO {

    private ProductoDAO productoDAO;

    public InventarioDAOImpl() {
        this.productoDAO = new ProductoDAOImpl();
    }

    @Override
    public void guardar(MovimientoInventario movimiento) throws SQLException, DatosInvalidosException {
        String sql = "INSERT INTO movimientos_inventario (producto_id, tipo_movimiento, cantidad, "
                + "stock_anterior, stock_nuevo, motivo, fecha) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, movimiento.getProducto().getId());
            ps.setString(2, movimiento.getTipoMovimiento());
            ps.setInt(3, movimiento.getCantidad());
            ps.setInt(4, movimiento.getStockAnterior());
            ps.setInt(5, movimiento.getStockNuevo());
            ps.setString(6, movimiento.getMotivo());
            ps.setString(7, movimiento.getFecha());
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                movimiento.setId(rs.getInt(1));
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
    public void actualizar(MovimientoInventario movimiento) throws SQLException, DatosInvalidosException {
        String sql = "UPDATE movimientos_inventario SET motivo = ? WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, movimiento.getMotivo());
            ps.setInt(2, movimiento.getId());
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public MovimientoInventario buscarPorId(int id) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, producto_id, tipo_movimiento, cantidad, stock_anterior, "
                + "stock_nuevo, motivo, fecha FROM movimientos_inventario WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearMovimiento(rs);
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
    public List<MovimientoInventario> listarTodos() throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, producto_id, tipo_movimiento, cantidad, stock_anterior, "
                + "stock_nuevo, motivo, fecha FROM movimientos_inventario ORDER BY id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<MovimientoInventario> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearMovimiento(rs));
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
    public List<MovimientoInventario> listarPorProducto(int productoId) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, producto_id, tipo_movimiento, cantidad, stock_anterior, "
                + "stock_nuevo, motivo, fecha FROM movimientos_inventario "
                + "WHERE producto_id = ? ORDER BY id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<MovimientoInventario> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, productoId);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearMovimiento(rs));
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

    private MovimientoInventario mapearMovimiento(ResultSet rs) throws SQLException, DatosInvalidosException {
        int movId = rs.getInt("id");
        int prodId = rs.getInt("producto_id");
        String tipo = rs.getString("tipo_movimiento");
        int cantidad = rs.getInt("cantidad");
        int stockAnterior = rs.getInt("stock_anterior");
        int stockNuevo = rs.getInt("stock_nuevo");
        String motivo = rs.getString("motivo");
        String fecha = rs.getString("fecha");

        Producto producto = productoDAO.buscarPorId(prodId);
        return new MovimientoInventario(movId, producto, tipo, cantidad, stockAnterior, stockNuevo, motivo, fecha);
    }
}