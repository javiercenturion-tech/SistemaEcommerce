package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import database.ConexionBD;
import exceptions.DatosInvalidosException;
import model.Rol;
import model.Usuario;

public class UsuarioDAOImpl implements UsuarioDAO {

    private static final String SELECT_BASE =
            "SELECT u.id, u.nombre, u.apellido, u.email, u.contrasena, u.fecha_alta, u.activo, "
            + "r.id AS rol_id, r.nombre AS rol_nombre, r.descripcion AS rol_descripcion "
            + "FROM usuarios u "
            + "INNER JOIN roles r ON u.rol_id = r.id ";

    @Override
    public void guardar(Usuario usuario) throws SQLException, DatosInvalidosException {
        int rolId = resolverRolId(usuario.getRol());
        String sql = "INSERT INTO usuarios (nombre, apellido, email, contrasena, fecha_alta, activo, rol_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getApellido());
            ps.setString(3, usuario.getEmail());
            ps.setString(4, usuario.getContrasena());
            ps.setString(5, usuario.getFechaAlta());
            ps.setInt(6, usuario.isActivo() ? 1 : 0);
            ps.setInt(7, rolId);
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                usuario.setId(rs.getInt(1));
            }
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public void actualizar(Usuario usuario) throws SQLException, DatosInvalidosException {
        int rolId = resolverRolId(usuario.getRol());
        String sql = "UPDATE usuarios SET nombre = ?, apellido = ?, email = ?, contrasena = ?, "
                + "activo = ?, rol_id = ? WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getApellido());
            ps.setString(3, usuario.getEmail());
            ps.setString(4, usuario.getContrasena());
            ps.setInt(5, usuario.isActivo() ? 1 : 0);
            ps.setInt(6, rolId);
            ps.setInt(7, usuario.getId());
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public Usuario buscarPorId(int id) throws SQLException, DatosInvalidosException {
        String sql = SELECT_BASE + "WHERE u.id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearUsuario(rs);
            }
            return null;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public Usuario buscarPorEmail(String email) throws SQLException, DatosInvalidosException {
        String sql = SELECT_BASE + "WHERE LOWER(u.email) = LOWER(?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, email != null ? email.trim() : "");
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearUsuario(rs);
            }
            return null;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public List<Usuario> listarTodos() throws SQLException, DatosInvalidosException {
        String sql = SELECT_BASE + "ORDER BY u.id ASC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Usuario> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
            return lista;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public Rol buscarRolPorId(int id) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, nombre, descripcion FROM roles WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return new Rol(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion"));
            }
            return null;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public Rol buscarRolPorNombre(String nombre) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, nombre, descripcion FROM roles WHERE LOWER(nombre) = LOWER(?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, nombre != null ? nombre.trim() : "");
            rs = ps.executeQuery();
            if (rs.next()) {
                return new Rol(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion"));
            }
            return null;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public List<Rol> listarRoles() throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, nombre, descripcion FROM roles ORDER BY id ASC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Rol> roles = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                roles.add(new Rol(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion")));
            }
            return roles;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (ps != null) {
                ps.close();
            }
        }
    }

    private int resolverRolId(Rol rol) throws SQLException, DatosInvalidosException {
        if (rol.getId() > 0) {
            return rol.getId();
        }
        Rol rolPersistido = buscarRolPorNombre(rol.getNombre());
        if (rolPersistido == null) {
            throw new DatosInvalidosException("El rol especificado no existe en la base de datos: " + rol.getNombre());
        }
        rol.setId(rolPersistido.getId());
        return rolPersistido.getId();
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException, DatosInvalidosException {
        Rol rol = new Rol(
                rs.getInt("rol_id"),
                rs.getString("rol_nombre"),
                rs.getString("rol_descripcion")
        );
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getString("email"),
                rs.getString("contrasena"),
                rs.getString("fecha_alta"),
                rs.getInt("activo") == 1,
                rol
        );
    }
}