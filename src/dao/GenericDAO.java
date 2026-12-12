package dao;

import java.sql.SQLException;
import java.util.List;
import exceptions.DatosInvalidosException;

public interface GenericDAO<T> {

    void guardar(T entidad) throws SQLException, DatosInvalidosException;

    void actualizar(T entidad) throws SQLException, DatosInvalidosException;

    T buscarPorId(int id) throws SQLException, DatosInvalidosException;

    List<T> listarTodos() throws SQLException, DatosInvalidosException;
}