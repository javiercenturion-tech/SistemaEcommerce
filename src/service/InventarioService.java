package service;

import java.sql.SQLException;
import java.util.List;
import dao.DAOFactory;
import dao.InventarioDAO;
import dao.ProductoDAO;
import database.ConexionBD;
import exceptions.DatosInvalidosException;
import exceptions.PermisoDenegadoException;
import exceptions.ProductoNoEncontradoException;
import exceptions.StockInsuficienteException;
import model.MovimientoInventario;
import model.Producto;
import model.Usuario;

public class InventarioService {

    private ProductoDAO productoDAO;
    private InventarioDAO inventarioDAO;

    public InventarioService() {
        DAOFactory factory = DAOFactory.getDAOFactory();
        this.productoDAO = factory.getProductoDAO();
        this.inventarioDAO = factory.getInventarioDAO();
    }

    public MovimientoInventario registrarIngreso(Usuario solicitante, String codigoProducto,
                                                 int cantidad, String motivo)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, ProductoNoEncontradoException {
        ControlPermisos.exigirGestionInventarioYLogistica(solicitante);
        if (cantidad <= 0) {
            throw new DatosInvalidosException("La cantidad a ingresar debe ser mayor a cero.");
        }

        Producto producto = buscarProductoPorCodigo(codigoProducto);
        int stockAnterior = producto.getStock();
        int stockNuevo = stockAnterior + cantidad;

        ConexionBD bd = ConexionBD.getInstancia();
        try {
            bd.iniciarTransaccion();
            producto.setStock(stockNuevo);
            productoDAO.actualizarStockYEstado(producto.getId(), producto.getStock(), producto.getEstado());

            MovimientoInventario movimiento = new MovimientoInventario(
                    producto,
                    MovimientoInventario.TIPO_INGRESO,
                    cantidad,
                    stockAnterior,
                    stockNuevo,
                    motivo
            );
            inventarioDAO.guardar(movimiento);

            bd.confirmarTransaccion();
            return movimiento;
        } catch (SQLException e) {
            bd.revertirTransaccion();
            throw e;
        } catch (DatosInvalidosException e) {
            bd.revertirTransaccion();
            throw e;
        }
    }

    public MovimientoInventario registrarEgreso(Usuario solicitante, String codigoProducto,
                                                int cantidad, String motivo)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException,
                   ProductoNoEncontradoException, StockInsuficienteException {
        ControlPermisos.exigirGestionInventarioYLogistica(solicitante);
        if (cantidad <= 0) {
            throw new DatosInvalidosException("La cantidad a descontar debe ser mayor a cero.");
        }

        Producto producto = buscarProductoPorCodigo(codigoProducto);
        if (producto.getStock() < cantidad) {
            throw new StockInsuficienteException("Stock insuficiente para realizar el egreso de "
                    + producto.getNombre() + " (stock actual: " + producto.getStock() + ").");
        }

        int stockAnterior = producto.getStock();
        int stockNuevo = stockAnterior - cantidad;

        ConexionBD bd = ConexionBD.getInstancia();
        try {
            bd.iniciarTransaccion();
            producto.setStock(stockNuevo);
            productoDAO.actualizarStockYEstado(producto.getId(), producto.getStock(), producto.getEstado());

            MovimientoInventario movimiento = new MovimientoInventario(
                    producto,
                    MovimientoInventario.TIPO_EGRESO,
                    cantidad,
                    stockAnterior,
                    stockNuevo,
                    motivo
            );
            inventarioDAO.guardar(movimiento);

            bd.confirmarTransaccion();
            return movimiento;
        } catch (SQLException e) {
            bd.revertirTransaccion();
            throw e;
        } catch (DatosInvalidosException e) {
            bd.revertirTransaccion();
            throw e;
        }
    }

    public MovimientoInventario registrarAjuste(Usuario solicitante, String codigoProducto,
                                                int nuevoStockFisico, String motivo)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, ProductoNoEncontradoException {
        ControlPermisos.exigirGestionInventarioYLogistica(solicitante);
        if (nuevoStockFisico < 0) {
            throw new DatosInvalidosException("El nuevo stock físico no puede ser negativo.");
        }

        Producto producto = buscarProductoPorCodigo(codigoProducto);
        int stockAnterior = producto.getStock();
        int diferencia = Math.abs(nuevoStockFisico - stockAnterior);

        ConexionBD bd = ConexionBD.getInstancia();
        try {
            bd.iniciarTransaccion();
            producto.setStock(nuevoStockFisico);
            productoDAO.actualizarStockYEstado(producto.getId(), producto.getStock(), producto.getEstado());

            MovimientoInventario movimiento = new MovimientoInventario(
                    producto,
                    MovimientoInventario.TIPO_AJUSTE,
                    diferencia,
                    stockAnterior,
                    nuevoStockFisico,
                    motivo
            );
            inventarioDAO.guardar(movimiento);

            bd.confirmarTransaccion();
            return movimiento;
        } catch (SQLException e) {
            bd.revertirTransaccion();
            throw e;
        } catch (DatosInvalidosException e) {
            bd.revertirTransaccion();
            throw e;
        }
    }

    public List<MovimientoInventario> listarTodosMovimientos(Usuario solicitante)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionInventarioYLogistica(solicitante);
        return inventarioDAO.listarTodos();
    }

    public List<MovimientoInventario> listarMovimientosPorProducto(Usuario solicitante, String codigoProducto)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, ProductoNoEncontradoException {
        ControlPermisos.exigirGestionInventarioYLogistica(solicitante);
        Producto producto = buscarProductoPorCodigo(codigoProducto);
        return inventarioDAO.listarPorProducto(producto.getId());
    }

    public List<Producto> listarProductosConStockBajo(Usuario solicitante, int umbralMaximo)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionInventarioYLogistica(solicitante);
        if (umbralMaximo < 0) {
            throw new DatosInvalidosException("El umbral de stock no puede ser negativo.");
        }
        return productoDAO.listarConStockBajo(umbralMaximo);
    }

    private Producto buscarProductoPorCodigo(String codigo)
            throws SQLException, DatosInvalidosException, ProductoNoEncontradoException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new DatosInvalidosException("Debe ingresar el código del producto.");
        }
        Producto producto = productoDAO.buscarPorCodigo(codigo.trim());
        if (producto == null) {
            throw new ProductoNoEncontradoException("No existe ningún producto con el código: " + codigo);
        }
        return producto;
    }
}