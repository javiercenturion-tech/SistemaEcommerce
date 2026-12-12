package dao;

import java.sql.SQLException;
import exceptions.DatosInvalidosException;
import model.Pago;

public interface PagoDAO extends GenericDAO<Pago> {

    Pago buscarPorReferencia(String referencia) throws SQLException, DatosInvalidosException;
}