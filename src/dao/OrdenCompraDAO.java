package dao;

import java.sql.SQLException;
import java.util.List;
import exceptions.DatosInvalidosException;
import model.OrdenCompra;

public interface OrdenCompraDAO extends GenericDAO<OrdenCompra> {

    List<OrdenCompra> listarPorUsuario(int usuarioId) throws SQLException, DatosInvalidosException;

    List<OrdenCompra> listarPorEstado(String estado) throws SQLException, DatosInvalidosException;

    OrdenCompra buscarPorEnvioId(int envioId) throws SQLException, DatosInvalidosException;
}