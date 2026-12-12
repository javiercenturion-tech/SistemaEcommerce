package service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import dao.DAOFactory;
import dao.UsuarioDAO;
import exceptions.DatosInvalidosException;
import exceptions.PermisoDenegadoException;
import exceptions.UsuarioNoEncontradoException;
import model.Rol;
import model.Usuario;

public class UsuarioService {

    private UsuarioDAO usuarioDAO;

    public UsuarioService() {
        this.usuarioDAO = DAOFactory.getDAOFactory().getUsuarioDAO();
    }

    public Usuario iniciarSesion(String email, String contrasena)
            throws SQLException, DatosInvalidosException, UsuarioNoEncontradoException, PermisoDenegadoException {
        if (email == null || email.trim().isEmpty()) {
            throw new DatosInvalidosException("Debe ingresar un email.");
        }
        if (contrasena == null || contrasena.trim().isEmpty()) {
            throw new DatosInvalidosException("Debe ingresar una contraseña.");
        }

        Usuario usuario = usuarioDAO.buscarPorEmail(email.trim());
        if (usuario == null) {
            throw new UsuarioNoEncontradoException("No existe un usuario registrado con el email: " + email);
        }
        if (!usuario.isActivo()) {
            throw new PermisoDenegadoException("La cuenta del usuario se encuentra desactivada.");
        }
        if (!usuario.getContrasena().equals(contrasena)) {
            throw new DatosInvalidosException("La contraseña ingresada es incorrecta.");
        }
        return usuario;
    }

    public Usuario registrarCliente(String nombre, String apellido, String email, String contrasena)
            throws SQLException, DatosInvalidosException {
        validarEmailDisponible(email);
        Rol rolCliente = usuarioDAO.buscarRolPorNombre(Rol.CLIENTE);
        if (rolCliente == null) {
            throw new DatosInvalidosException("No se encontró el rol Cliente en la base de datos.");
        }

        Usuario nuevoCliente = new Usuario(
                0,
                nombre,
                apellido,
                email,
                contrasena,
                LocalDate.now().toString(),
                true,
                rolCliente
        );
        usuarioDAO.guardar(nuevoCliente);
        return nuevoCliente;
    }

    public Usuario registrarUsuarioPorAdmin(Usuario solicitante, String nombre, String apellido,
                                            String email, String contrasena, String nombreRol)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirAdministrador(solicitante);
        validarEmailDisponible(email);

        if (nombreRol == null || nombreRol.trim().isEmpty()) {
            throw new DatosInvalidosException("Debe indicar el nombre del rol.");
        }
        Rol rol = usuarioDAO.buscarRolPorNombre(nombreRol.trim());
        if (rol == null) {
            throw new DatosInvalidosException("El rol indicado no existe: " + nombreRol);
        }

        Usuario nuevoUsuario = new Usuario(
                0,
                nombre,
                apellido,
                email,
                contrasena,
                LocalDate.now().toString(),
                true,
                rol
        );
        usuarioDAO.guardar(nuevoUsuario);
        return nuevoUsuario;
    }

    public Usuario cambiarRolUsuario(Usuario solicitante, int usuarioId, String nuevoNombreRol)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, UsuarioNoEncontradoException {
        ControlPermisos.exigirAdministrador(solicitante);
        Usuario actual = buscarPorId(usuarioId);

        if (nuevoNombreRol == null || nuevoNombreRol.trim().isEmpty()) {
            throw new DatosInvalidosException("Debe especificar el nuevo rol.");
        }
        Rol nuevoRol = usuarioDAO.buscarRolPorNombre(nuevoNombreRol.trim());
        if (nuevoRol == null) {
            throw new DatosInvalidosException("El rol especificado no existe: " + nuevoNombreRol);
        }

        Usuario actualizado = new Usuario(
                actual.getId(),
                actual.getNombre(),
                actual.getApellido(),
                actual.getEmail(),
                actual.getContrasena(),
                actual.getFechaAlta(),
                actual.isActivo(),
                nuevoRol
        );
        usuarioDAO.actualizar(actualizado);
        return actualizado;
    }

    public Usuario cambiarEstadoUsuario(Usuario solicitante, int usuarioId, boolean activar)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, UsuarioNoEncontradoException {
        ControlPermisos.exigirAdministrador(solicitante);
        if (solicitante.getId() == usuarioId && !activar) {
            throw new DatosInvalidosException("No puede desactivar su propio usuario con sesión activa.");
        }

        Usuario actual = buscarPorId(usuarioId);
        Usuario actualizado = new Usuario(
                actual.getId(),
                actual.getNombre(),
                actual.getApellido(),
                actual.getEmail(),
                actual.getContrasena(),
                actual.getFechaAlta(),
                activar,
                actual.getRol()
        );
        usuarioDAO.actualizar(actualizado);
        return actualizado;
    }

    public Usuario buscarPorId(int id)
            throws SQLException, DatosInvalidosException, UsuarioNoEncontradoException {
        Usuario usuario = usuarioDAO.buscarPorId(id);
        if (usuario == null) {
            throw new UsuarioNoEncontradoException("No se encontró el usuario con ID: " + id);
        }
        return usuario;
    }

    public List<Usuario> listarUsuarios(Usuario solicitante)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirAdministrador(solicitante);
        return usuarioDAO.listarTodos();
    }

    public List<Rol> listarRoles() throws SQLException, DatosInvalidosException {
        return usuarioDAO.listarRoles();
    }

    private void validarEmailDisponible(String email) throws SQLException, DatosInvalidosException {
        if (email == null || email.trim().isEmpty()) {
            throw new DatosInvalidosException("El email no puede estar vacío.");
        }
        Usuario existente = usuarioDAO.buscarPorEmail(email.trim());
        if (existente != null) {
            throw new DatosInvalidosException("Ya existe un usuario registrado con el email: " + email.trim());
        }
    }
}