package model;

import exceptions.DatosInvalidosException;
import exceptions.PagoRechazadoException;

public class PagoTarjetaCredito extends EstrategiaPagoBase {

    private String titular;
    private String ultimosCuatroDigitos;
    private int cuotas;

    public PagoTarjetaCredito(String titular, String ultimosCuatroDigitos, int cuotas)
            throws DatosInvalidosException {
        validarTextoRequerido(titular, "El titular de la tarjeta de crédito es obligatorio.");
        if (ultimosCuatroDigitos == null || ultimosCuatroDigitos.trim().length() != 4) {
            throw new DatosInvalidosException("Debe ingresar los últimos 4 dígitos de la tarjeta.");
        }
        if (cuotas < 1 || cuotas > 12) {
            throw new DatosInvalidosException("La cantidad de cuotas debe estar entre 1 y 12.");
        }
        this.titular = titular.trim();
        this.ultimosCuatroDigitos = ultimosCuatroDigitos.trim();
        this.cuotas = cuotas;
    }

    @Override
    public boolean procesarPago(double monto) throws PagoRechazadoException {
        validarMonto(monto);
        if (monto > 5000000.0) {
            throw new PagoRechazadoException("El monto excede el límite autorizado para tarjeta de crédito.");
        }
        return true;
    }

    @Override
    public String getNombreMetodo() {
        return METODO_TARJETA_CREDITO;
    }

    public String getTitular() {
        return titular;
    }

    public String getUltimosCuatroDigitos() {
        return ultimosCuatroDigitos;
    }

    public int getCuotas() {
        return cuotas;
    }

    @Override
    public String mostrarInformacion() {
        return String.format("%s (**** %s) - %d cuota(s) - Titular: %s",
                getNombreMetodo(), ultimosCuatroDigitos, cuotas, titular);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}