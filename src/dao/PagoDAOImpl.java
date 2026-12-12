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
import model.EstrategiaPagoBase;
import model.Pago;
import model.PagoBilleteraVirtual;
import model.PagoEfectivo;
import model.PagoTarjetaCredito;
import model.PagoTarjetaDebito;
import model.PagoTransferenciaBancaria;

public class PagoDAOImpl implements PagoDAO {

    @Override
    public void guardar(Pago pago) throws SQLException, DatosInvalidosException {
        String sql = "INSERT INTO pagos (monto, fecha_pago, estado, metodo_pago, dato_principal, "
                + "dato_secundario, cuotas, referencia_transaccion) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            EstrategiaPagoBase estrategia = pago.getEstrategiaPago();
            String datoPrincipal = extraerDatoPrincipal(estrategia);
            String datoSecundario = extraerDatoSecundario(estrategia);
            int cuotas = extraerCuotas(estrategia);

            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setDouble(1, pago.getMonto());
            ps.setString(2, pago.getFechaPago());
            ps.setString(3, pago.getEstado());
            ps.setString(4, estrategia.getNombreMetodo());
            ps.setString(5, datoPrincipal);
            ps.setString(6, datoSecundario);
            ps.setInt(7, cuotas);
            ps.setString(8, pago.getReferenciaTransaccion());
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                pago.setId(rs.getInt(1));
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
    public void actualizar(Pago pago) throws SQLException, DatosInvalidosException {
        String sql = "UPDATE pagos SET estado = ?, fecha_pago = ? WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, pago.getEstado());
            ps.setString(2, pago.getFechaPago());
            ps.setInt(3, pago.getId());
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                ps.close();
            }
        }
    }

    @Override
    public Pago buscarPorId(int id) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, monto, fecha_pago, estado, metodo_pago, dato_principal, "
                + "dato_secundario, cuotas, referencia_transaccion FROM pagos WHERE id = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearPago(rs);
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
    public Pago buscarPorReferencia(String referencia) throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, monto, fecha_pago, estado, metodo_pago, dato_principal, "
                + "dato_secundario, cuotas, referencia_transaccion FROM pagos "
                + "WHERE UPPER(referencia_transaccion) = UPPER(?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, referencia != null ? referencia.trim() : "");
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearPago(rs);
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
    public List<Pago> listarTodos() throws SQLException, DatosInvalidosException {
        String sql = "SELECT id, monto, fecha_pago, estado, metodo_pago, dato_principal, "
                + "dato_secundario, cuotas, referencia_transaccion FROM pagos ORDER BY id DESC";
        Connection conn = ConexionBD.getInstancia().getConexion();
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Pago> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearPago(rs));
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

    private String extraerDatoPrincipal(EstrategiaPagoBase estrategia) {
        if (estrategia instanceof PagoTarjetaCredito) {
            return ((PagoTarjetaCredito) estrategia).getTitular();
        }
        if (estrategia instanceof PagoTarjetaDebito) {
            return ((PagoTarjetaDebito) estrategia).getTitular();
        }
        if (estrategia instanceof PagoTransferenciaBancaria) {
            return ((PagoTransferenciaBancaria) estrategia).getBancoOrigen();
        }
        if (estrategia instanceof PagoEfectivo) {
            return ((PagoEfectivo) estrategia).getPuntoCobro();
        }
        if (estrategia instanceof PagoBilleteraVirtual) {
            return ((PagoBilleteraVirtual) estrategia).getProveedor();
        }
        return "Sin especificar";
    }

    private String extraerDatoSecundario(EstrategiaPagoBase estrategia) {
        if (estrategia instanceof PagoTarjetaCredito) {
            return ((PagoTarjetaCredito) estrategia).getUltimosCuatroDigitos();
        }
        if (estrategia instanceof PagoTarjetaDebito) {
            return ((PagoTarjetaDebito) estrategia).getUltimosCuatroDigitos();
        }
        if (estrategia instanceof PagoTransferenciaBancaria) {
            return ((PagoTransferenciaBancaria) estrategia).getCbuOCvu();
        }
        if (estrategia instanceof PagoBilleteraVirtual) {
            return ((PagoBilleteraVirtual) estrategia).getIdentificadorCuenta();
        }
        return "";
    }

    private int extraerCuotas(EstrategiaPagoBase estrategia) {
        if (estrategia instanceof PagoTarjetaCredito) {
            return ((PagoTarjetaCredito) estrategia).getCuotas();
        }
        return 1;
    }

    private Pago mapearPago(ResultSet rs) throws SQLException, DatosInvalidosException {
        int id = rs.getInt("id");
        double monto = rs.getDouble("monto");
        String fechaPago = rs.getString("fecha_pago");
        String estado = rs.getString("estado");
        String metodo = rs.getString("metodo_pago");
        String datoPrincipal = rs.getString("dato_principal");
        String datoSecundario = rs.getString("dato_secundario");
        int cuotas = rs.getInt("cuotas");
        String referencia = rs.getString("referencia_transaccion");

        EstrategiaPagoBase estrategia = reconstruirEstrategia(metodo, datoPrincipal, datoSecundario, cuotas);
        return new Pago(id, monto, fechaPago, estado, estrategia, referencia);
    }

    private EstrategiaPagoBase reconstruirEstrategia(String metodo, String datoPrincipal,
                                                     String datoSecundario, int cuotas)
            throws DatosInvalidosException {
        if (EstrategiaPagoBase.METODO_TARJETA_CREDITO.equalsIgnoreCase(metodo)) {
            return new PagoTarjetaCredito(datoPrincipal, datoSecundario, cuotas);
        }
        if (EstrategiaPagoBase.METODO_TARJETA_DEBITO.equalsIgnoreCase(metodo)) {
            return new PagoTarjetaDebito(datoPrincipal, datoSecundario);
        }
        if (EstrategiaPagoBase.METODO_TRANSFERENCIA.equalsIgnoreCase(metodo)) {
            return new PagoTransferenciaBancaria(datoPrincipal, datoSecundario);
        }
        if (EstrategiaPagoBase.METODO_EFECTIVO.equalsIgnoreCase(metodo)) {
            return new PagoEfectivo(datoPrincipal);
        }
        if (EstrategiaPagoBase.METODO_BILLETERA_VIRTUAL.equalsIgnoreCase(metodo)) {
            return new PagoBilleteraVirtual(datoPrincipal, datoSecundario);
        }
        throw new DatosInvalidosException("Método de pago desconocido en la base de datos: " + metodo);
    }
}