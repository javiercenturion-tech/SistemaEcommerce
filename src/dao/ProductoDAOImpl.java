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
import model.Categoria;
import model.Producto;
import model.ProductoDigital;
import model.ProductoFisico;
import model.ProductoImportado;

public class ProductoDAOImpl implements ProductoDAO {

    private static final String SELECT_BASE =
            "SELECT p.id, p.tipo_producto, p.codigo, p.nombre, p.descripcion, p.precio_base, "
            + "p.categoria_id, p.stock, p.peso, p.estado, p.porcentaje_descuento, "
            + "p.costo_embalaje, p.formato_licencia, p.impuesto_importacion, "
            + "c.nombre AS cat_nombre, c.descripcion AS cat_descripcion, c.activa AS cat_activa "
            + "FROM productos p "
            + "INNER JOIN categorias c ON p.categoria_id = c.id ";

    @Override
    public void guardar(Producto producto) throws SQLException, DatosInvalidosException {
        String sql = "INSERT INTO productos (tipo_producto, codigo, nombre, descripcion, precio_base, "
                + "categoria_id, stock, peso, estado, porcentaje_descuento, costo_embalaje, "
                + "formato_licencia, impuesto_importacion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            cargarParametrosProducto(ps, producto);
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                producto.setId(rs.getInt(1));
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
    public void actualizar(Producto producto) throws SQLException, DatosInvalidosException {
        String sql = "UPDATE productos SET tipo_producto = ?, codigo = ?, nombre = ?, descripcion = ?, "
                + "precio_base = ?, categoria_id = ?, stock = ?, peso = ?, estado = ?, "
                + "porcentaje_descuento = ?, costo_embalaje = ?, formato_licencia = ?, "
                + "impuesto_importacion = ? WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            cargarParametrosProducto(ps, producto);
            ps.setInt(14, producto.getId());
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public void actualizarStockYEstado(int productoId, int nuevoStock, String nuevoEstado) throws SQLException {
        String sql = "UPDATE productos SET stock = ?, estado = ? WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, nuevoStock);
            ps.setString(2, nuevoEstado);
            ps.setInt(3, productoId);
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public Producto buscarPorId(int id) throws SQLException, DatosInvalidosException {
        String sql = SELECT_BASE + "WHERE p.id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearProducto(rs);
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
    public Producto buscarPorCodigo(String codigo) throws SQLException, DatosInvalidosException {
        String sql = SELECT_BASE + "WHERE UPPER(p.codigo) = UPPER(?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, codigo != null ? codigo.trim() : "");
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearProducto(rs);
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
    public List<Producto> listarTodos() throws SQLException, DatosInvalidosException {
        String sql = SELECT_BASE + "ORDER BY p.id ASC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Producto> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearProducto(rs));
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
    public List<Producto> listarPorCategoria(int categoriaId) throws SQLException, DatosInvalidosException {
        String sql = SELECT_BASE + "WHERE p.categoria_id = ? ORDER BY p.nombre ASC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Producto> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, categoriaId);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearProducto(rs));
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
    public List<Producto> buscarPorNombre(String texto) throws SQLException, DatosInvalidosException {
        String sql = SELECT_BASE + "WHERE LOWER(p.nombre) LIKE LOWER(?) ORDER BY p.nombre ASC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Producto> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            String patron = "%" + (texto != null ? texto.trim() : "") + "%";
            ps.setString(1, patron);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearProducto(rs));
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
    public List<Producto> listarConStockBajo(int umbralMaximo) throws SQLException, DatosInvalidosException {
        String sql = SELECT_BASE + "WHERE p.stock <= ? ORDER BY p.stock ASC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Producto> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, umbralMaximo);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearProducto(rs));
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

    private void cargarParametrosProducto(PreparedStatement ps, Producto producto) throws SQLException {
        ps.setString(1, producto.getTipoProducto());
        ps.setString(2, producto.getCodigo());
        ps.setString(3, producto.getNombre());
        ps.setString(4, producto.getDescripcion());
        ps.setDouble(5, producto.getPrecioBase());
        ps.setInt(6, producto.getCategoria().getId());
        ps.setInt(7, producto.getStock());
        ps.setDouble(8, producto.getPeso());
        ps.setString(9, producto.getEstado());
        ps.setDouble(10, producto.getPorcentajeDescuento());

        if (producto instanceof ProductoFisico) {
            ProductoFisico pf = (ProductoFisico) producto;
            ps.setDouble(11, pf.getCostoEmbalaje());
            ps.setNull(12, Types.VARCHAR);
            ps.setDouble(13, 0.0);
        } else if (producto instanceof ProductoDigital) {
            ProductoDigital pd = (ProductoDigital) producto;
            ps.setDouble(11, 0.0);
            ps.setString(12, pd.getFormatoLicencia());
            ps.setDouble(13, 0.0);
        } else if (producto instanceof ProductoImportado) {
            ProductoImportado pi = (ProductoImportado) producto;
            ps.setDouble(11, 0.0);
            ps.setNull(12, Types.VARCHAR);
            ps.setDouble(13, pi.getImpuestoImportacion());
        } else {
            ps.setDouble(11, 0.0);
            ps.setNull(12, Types.VARCHAR);
            ps.setDouble(13, 0.0);
        }
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException, DatosInvalidosException {
        Categoria categoria = new Categoria(
                rs.getInt("categoria_id"),
                rs.getString("cat_nombre"),
                rs.getString("cat_descripcion"),
                rs.getInt("cat_activa") == 1
        );

        int id = rs.getInt("id");
        String tipo = rs.getString("tipo_producto");
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        String descripcion = rs.getString("descripcion");
        double precioBase = rs.getDouble("precio_base");
        int stock = rs.getInt("stock");
        double peso = rs.getDouble("peso");
        String estado = rs.getString("estado");
        double descuento = rs.getDouble("porcentaje_descuento");

        if ("Físico".equalsIgnoreCase(tipo) || "Fisico".equalsIgnoreCase(tipo)) {
            double costoEmbalaje = rs.getDouble("costo_embalaje");
            return new ProductoFisico(id, codigo, nombre, descripcion, precioBase,
                    categoria, stock, peso, estado, descuento, costoEmbalaje);
        }
        if ("Digital".equalsIgnoreCase(tipo)) {
            String formatoLicencia = rs.getString("formato_licencia");
            return new ProductoDigital(id, codigo, nombre, descripcion, precioBase,
                    categoria, stock, estado, descuento, formatoLicencia);
        }
        if ("Importado".equalsIgnoreCase(tipo)) {
            double impuestoImportacion = rs.getDouble("impuesto_importacion");
            return new ProductoImportado(id, codigo, nombre, descripcion, precioBase,
                    categoria, stock, peso, estado, descuento, impuestoImportacion);
        }
        throw new DatosInvalidosException("Tipo de producto no reconocido en la base de datos: " + tipo);
    }
}