package interfaces;

import exceptions.DatosInvalidosException;

public interface Descontable {
    void aplicarDescuento(double porcentaje) throws DatosInvalidosException;
    double calcularPrecioFinal();
}