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
import model.Envio;

public class EnvioDAOImpl implements EnvioDAO {

    @Override
    public void guardar(Envio envio) throws SQLException, DatosInvalidosException {
        String sql = "INSERT INTO envios (tipo_envio, direccion_destino, costo_envio, estado, "
                + "fecha_creacion, codigo_seguimiento) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, envio.getTipoEnvio());
            ps.setString(2, envio.getDireccionDestino());
            ps.setDouble(3, envio.getCostoEnvio());
            ps.setString(4, envio.getEstado());
            ps.setString(5, envio.getFechaCreacion());
            ps.setString(6, envio.getCodigoSeguimiento());
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                envio.setId(rs.getInt(1));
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
    public void actualizar(Envio envio) throws SQLException, DatosInvalidosException {
        String sql = "UPDATE envios SET tipo_envio = ?, direccion_destino = ?, costo_envio = ?, "
                + "estado = ? WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, envio.getTipoEnvio());
            ps.setString(2, envio.getDireccionDestino());
            ps.setDouble(3, envio.getCostoEnvio());
            ps.setString(4, envio.getEstado());
            ps.setInt(5, envio.getId());
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public Envio buscarPorId(int id) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, tipo_envio, direccion_destino, costo_envio, estado, "
                + "fecha_creacion, codigo_seguimiento FROM envios WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearEnvio(rs);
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
    public Envio buscarPorCodigoSeguimiento(String codigoSeguimiento) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, tipo_envio, direccion_destino, costo_envio, estado, "
                + "fecha_creacion, codigo_seguimiento FROM envios WHERE UPPER(codigo_seguimiento) = UPPER(?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, codigoSeguimiento != null ? codigoSeguimiento.trim() : "");
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearEnvio(rs);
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
    public List<Envio> listarTodos() throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, tipo_envio, direccion_destino, costo_envio, estado, "
                + "fecha_creacion, codigo_seguimiento FROM envios ORDER BY id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Envio> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearEnvio(rs));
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
    public List<Envio> listarPorEstado(String estado) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, tipo_envio, direccion_destino, costo_envio, estado, "
                + "fecha_creacion, codigo_seguimiento FROM envios WHERE estado = ? ORDER BY id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Envio> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, estado);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearEnvio(rs));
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

    private Envio mapearEnvio(ResultSet rs) throws SQLException, DatosInvalidosException {
        return new Envio(
                rs.getInt("id"),
                rs.getString("tipo_envio"),
                rs.getString("direccion_destino"),
                rs.getDouble("costo_envio"),
                rs.getString("estado"),
                rs.getString("fecha_creacion"),
                rs.getString("codigo_seguimiento")
        );
    }
}