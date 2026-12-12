package model;

import exceptions.DatosInvalidosException;
import exceptions.PagoRechazadoException;

public class PagoEfectivo extends EstrategiaPagoBase {

    private String puntoCobro;

    public PagoEfectivo(String puntoCobro) throws DatosInvalidosException {
        validarTextoRequerido(puntoCobro, "El punto de cobro o sucursal es obligatorio.");
        this.puntoCobro = puntoCobro.trim();
    }

    @Override
    public boolean procesarPago(double monto) throws PagoRechazadoException {
        validarMonto(monto);
        return true;
    }

    @Override
    public String getNombreMetodo() {
        return METODO_EFECTIVO;
    }

    public String getPuntoCobro() {
        return puntoCobro;
    }

    @Override
    public String mostrarInformacion() {
        return String.format("%s - Punto de cobro: %s", getNombreMetodo(), puntoCobro);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}