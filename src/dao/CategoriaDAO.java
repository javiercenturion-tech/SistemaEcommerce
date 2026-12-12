package dao;

import java.sql.SQLException;
import java.util.List;
import exceptions.DatosInvalidosException;
import model.Categoria;

public interface CategoriaDAO extends GenericDAO<Categoria> {

    Categoria buscarPorNombre(String nombre) throws SQLException, DatosInvalidosException;

    List<Categoria> listarActivas() throws SQLException, DatosInvalidosException;
}