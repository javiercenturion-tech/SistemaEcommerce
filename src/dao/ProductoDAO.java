package dao;

import java.sql.SQLException;
import java.util.List;
import exceptions.DatosInvalidosException;
import model.Producto;

public interface ProductoDAO extends GenericDAO<Producto> {

    Producto buscarPorCodigo(String codigo) throws SQLException, DatosInvalidosException;

    List<Producto> listarPorCategoria(int categoriaId) throws SQLException, DatosInvalidosException;

    List<Producto> buscarPorNombre(String texto) throws SQLException, DatosInvalidosException;

    List<Producto> listarConStockBajo(int umbralMaximo) throws SQLException, DatosInvalidosException;

    void actualizarStockYEstado(int productoId, int nuevoStock, String nuevoEstado) throws SQLException;
}