package interfaces;

import exceptions.PagoRechazadoException;

public interface ProcesadorPago {
    boolean procesarPago(double monto) throws PagoRechazadoException;
}