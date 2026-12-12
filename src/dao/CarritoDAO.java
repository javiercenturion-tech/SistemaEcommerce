package dao;

import java.sql.SQLException;
import exceptions.DatosInvalidosException;
import model.CarritoCompras;
import model.Usuario;

public interface CarritoDAO {

    CarritoCompras cargarCarritoPorUsuario(Usuario cliente) throws SQLException, DatosInvalidosException;

    void guardarOActualizarItem(int usuarioId, int productoId, int cantidad) throws SQLException;

    void eliminarItem(int usuarioId, int productoId) throws SQLException;

    void vaciarCarrito(int usuarioId) throws SQLException;

    void sincronizarCarrito(CarritoCompras carrito) throws SQLException;
}