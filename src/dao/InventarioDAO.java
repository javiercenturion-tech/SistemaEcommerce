package dao;

import java.sql.SQLException;
import java.util.List;
import exceptions.DatosInvalidosException;
import model.MovimientoInventario;

public interface InventarioDAO extends GenericDAO<MovimientoInventario> {

    List<MovimientoInventario> listarPorProducto(int productoId) throws SQLException, DatosInvalidosException;
}