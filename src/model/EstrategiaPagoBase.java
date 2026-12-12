package model;

import exceptions.DatosInvalidosException;
import exceptions.PagoRechazadoException;
import interfaces.Mostrable;
import interfaces.ProcesadorPago;

public abstract class EstrategiaPagoBase implements ProcesadorPago, Mostrable {

    public static final String METODO_TARJETA_CREDITO = "Tarjeta de Crédito";
    public static final String METODO_TARJETA_DEBITO = "Tarjeta de Débito";
    public static final String METODO_TRANSFERENCIA = "Transferencia Bancaria";
    public static final String METODO_EFECTIVO = "Efectivo";
    public static final String METODO_BILLETERA_VIRTUAL = "Billetera Virtual";

    protected void validarMonto(double monto) throws PagoRechazadoException {
        if (monto <= 0) {
            throw new PagoRechazadoException("El monto a pagar debe ser mayor a cero.");
        }
    }

    protected void validarTextoRequerido(String valor, String mensaje) throws DatosInvalidosException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatosInvalidosException(mensaje);
        }
    }

    public abstract String getNombreMetodo();
}