package dao;

import java.sql.SQLException;
import java.util.List;
import exceptions.DatosInvalidosException;
import model.Rol;
import model.Usuario;

public interface UsuarioDAO extends GenericDAO<Usuario> {

    Usuario buscarPorEmail(String email) throws SQLException, DatosInvalidosException;

    Rol buscarRolPorId(int id) throws SQLException, DatosInvalidosException;

    Rol buscarRolPorNombre(String nombre) throws SQLException, DatosInvalidosException;

    List<Rol> listarRoles() throws SQLException, DatosInvalidosException;
}