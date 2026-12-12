package model;

import exceptions.DatosInvalidosException;
import exceptions.PagoRechazadoException;

public class PagoTarjetaDebito extends EstrategiaPagoBase {

    private String titular;
    private String ultimosCuatroDigitos;

    public PagoTarjetaDebito(String titular, String ultimosCuatroDigitos) throws DatosInvalidosException {
        validarTextoRequerido(titular, "El titular de la tarjeta de débito es obligatorio.");
        if (ultimosCuatroDigitos == null || ultimosCuatroDigitos.trim().length() != 4) {
            throw new DatosInvalidosException("Debe ingresar los últimos 4 dígitos de la tarjeta.");
        }
        this.titular = titular.trim();
        this.ultimosCuatroDigitos = ultimosCuatroDigitos.trim();
    }

    @Override
    public boolean procesarPago(double monto) throws PagoRechazadoException {
        validarMonto(monto);
        if (monto > 3000000.0) {
            throw new PagoRechazadoException("El monto supera el tope diario de tarjeta de débito.");
        }
        return true;
    }

    @Override
    public String getNombreMetodo() {
        return METODO_TARJETA_DEBITO;
    }

    public String getTitular() {
        return titular;
    }

    public String getUltimosCuatroDigitos() {
        return ultimosCuatroDigitos;
    }

    @Override
    public String mostrarInformacion() {
        return String.format("%s (**** %s) - Titular: %s",
                getNombreMetodo(), ultimosCuatroDigitos, titular);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}