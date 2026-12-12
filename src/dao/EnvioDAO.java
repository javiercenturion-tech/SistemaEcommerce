package dao;

import java.sql.SQLException;
import java.util.List;
import exceptions.DatosInvalidosException;
import model.Envio;

public interface EnvioDAO extends GenericDAO<Envio> {

    Envio buscarPorCodigoSeguimiento(String codigoSeguimiento) throws SQLException, DatosInvalidosException;

    List<Envio> listarPorEstado(String estado) throws SQLException, DatosInvalidosException;
}