package model;

import exceptions.DatosInvalidosException;
import exceptions.PagoRechazadoException;

public class PagoTransferenciaBancaria extends EstrategiaPagoBase {

    private String bancoOrigen;
    private String cbuOCvu;

    public PagoTransferenciaBancaria(String bancoOrigen, String cbuOCvu) throws DatosInvalidosException {
        validarTextoRequerido(bancoOrigen, "El banco o entidad de origen es obligatorio.");
        validarTextoRequerido(cbuOCvu, "El CBU, CVU o alias de referencia es obligatorio.");
        this.bancoOrigen = bancoOrigen.trim();
        this.cbuOCvu = cbuOCvu.trim();
    }

    @Override
    public boolean procesarPago(double monto) throws PagoRechazadoException {
        validarMonto(monto);
        return true;
    }

    @Override
    public String getNombreMetodo() {
        return METODO_TRANSFERENCIA;
    }

    public String getBancoOrigen() {
        return bancoOrigen;
    }

    public String getCbuOCvu() {
        return cbuOCvu;
    }

    @Override
    public String mostrarInformacion() {
        return String.format("%s - Origen: %s (%s)", getNombreMetodo(), bancoOrigen, cbuOCvu);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}