package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import database.ConexionBD;
import exceptions.DatosInvalidosException;
import exceptions.StockInsuficienteException;
import model.CarritoCompras;
import model.ItemCarrito;
import model.Producto;
import model.Usuario;

public class CarritoDAOImpl implements CarritoDAO {

    private ProductoDAO productoDAO;

    public CarritoDAOImpl() {
        this.productoDAO = new ProductoDAOImpl();
    }

    @Override
    public CarritoCompras cargarCarritoPorUsuario(Usuario cliente) throws SQLException, DatosInvalidosException {
        CarritoCompras carrito = new CarritoCompras(cliente);
        String sql = "SELECT producto_id, cantidad FROM carrito_items WHERE usuario_id = ? ORDER BY id ASC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, cliente.getId());
            rs = ps.executeQuery();
            while (rs.next()) {
                int productoId = rs.getInt("producto_id");
                int cantidad = rs.getInt("cantidad");
                Producto producto = productoDAO.buscarPorId(productoId);
                if (producto != null) {
                    try {
                        carrito.agregarProducto(producto, cantidad);
                    } catch (StockInsuficienteException e) {
                        if (producto.getStock() > 0 && Producto.ESTADO_ACTIVO.equals(producto.getEstado())) {
                            try {
                                carrito.agregarProducto(producto, producto.getStock());
                            } catch (StockInsuficienteException ignorada) {
                                
                            }
                        }
                    }
                }
            }
            return carrito;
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
    public void guardarOActualizarItem(int usuarioId, int productoId, int cantidad) throws SQLException {
        Connection conn = ConexionBD.getInstancia().getConexion();
        if (existeItem(conn, usuarioId, productoId)) {
            String sqlUpdate = "UPDATE carrito_items SET cantidad = ? WHERE usuario_id = ? AND producto_id = ?";
            PreparedStatement ps = null;
            try {
                ps = conn.prepareStatement(sqlUpdate);
                ps.setInt(1, cantidad);
                ps.setInt(2, usuarioId);
                ps.setInt(3, productoId);
                ps.executeUpdate();
            } finally {
                if (ps != null) {
                    ps.close();
                }
            }
        } else {
            String sqlInsert = "INSERT INTO carrito_items (usuario_id, producto_id, cantidad) VALUES (?, ?, ?)";
            PreparedStatement ps = null;
            try {
                ps = conn.prepareStatement(sqlInsert);
                ps.setInt(1, usuarioId);
                ps.setInt(2, productoId);
                ps.setInt(3, cantidad);
                ps.executeUpdate();
            } finally {
                if (ps != null) {
                    ps.close();
                }
            }
        }
    }

    private boolean existeItem(Connection conn, int usuarioId, int productoId) throws SQLException {
        String sql = "SELECT id FROM carrito_items WHERE usuario_id = ? AND producto_id = ?";
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, usuarioId);
            ps.setInt(2, productoId);
            rs = ps.executeQuery();
            return rs.next();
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
    public void eliminarItem(int usuarioId, int productoId) throws SQLException {
        String sql = "DELETE FROM carrito_items WHERE usuario_id = ? AND producto_id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, usuarioId);
            ps.setInt(2, productoId);
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public void vaciarCarrito(int usuarioId) throws SQLException {
        String sql = "DELETE FROM carrito_items WHERE usuario_id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, usuarioId);
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public void sincronizarCarrito(CarritoCompras carrito) throws SQLException {
        int usuarioId = carrito.getCliente().getId();
        vaciarCarrito(usuarioId);
        for (ItemCarrito item : carrito.getItems()) {
            guardarOActualizarItem(usuarioId, item.getProducto().getId(), item.getCantidad());
        }
    }
}