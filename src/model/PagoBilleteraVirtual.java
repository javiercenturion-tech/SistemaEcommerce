package model;

import exceptions.DatosInvalidosException;
import exceptions.PagoRechazadoException;

public class PagoBilleteraVirtual extends EstrategiaPagoBase {

    private String proveedor;
    private String identificadorCuenta;

    public PagoBilleteraVirtual(String proveedor, String identificadorCuenta) throws DatosInvalidosException {
        validarTextoRequerido(proveedor, "El nombre de la billetera virtual es obligatorio.");
        validarTextoRequerido(identificadorCuenta, "El email, alias o cuenta de la billetera es obligatorio.");
        this.proveedor = proveedor.trim();
        this.identificadorCuenta = identificadorCuenta.trim();
    }

    @Override
    public boolean procesarPago(double monto) throws PagoRechazadoException {
        validarMonto(monto);
        return true;
    }

    @Override
    public String getNombreMetodo() {
        return METODO_BILLETERA_VIRTUAL;
    }

    public String getProveedor() {
        return proveedor;
    }

    public String getIdentificadorCuenta() {
        return identificadorCuenta;
    }

    @Override
    public String mostrarInformacion() {
        return String.format("%s (%s) - Cuenta: %s", getNombreMetodo(), proveedor, identificadorCuenta);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}