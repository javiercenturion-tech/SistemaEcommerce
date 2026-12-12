package model;

import exceptions.DatosInvalidosException;

public class ProductoFisico extends Producto {

    private double costoEmbalaje;

    public ProductoFisico(String codigo, String nombre, String descripcion, double precioBase,
                          Categoria categoria, int stock, double peso, double costoEmbalaje)
            throws DatosInvalidosException {
        super(codigo, nombre, descripcion, precioBase, categoria, stock, peso);
        validarCostoEmbalaje(costoEmbalaje);
        this.costoEmbalaje = costoEmbalaje;
    }

    public ProductoFisico(int id, String codigo, String nombre, String descripcion, double precioBase,
                          Categoria categoria, int stock, double peso, String estado,
                          double porcentajeDescuento, double costoEmbalaje)
            throws DatosInvalidosException {
        super(id, codigo, nombre, descripcion, precioBase, categoria, stock, peso, estado, porcentajeDescuento);
        validarCostoEmbalaje(costoEmbalaje);
        this.costoEmbalaje = costoEmbalaje;
    }

    private void validarCostoEmbalaje(double costo) throws DatosInvalidosException {
        if (costo < 0) {
            throw new DatosInvalidosException("El costo de embalaje no puede ser negativo.");
        }
    }

    public double getCostoEmbalaje() {
        return costoEmbalaje;
    }

    public void setCostoEmbalaje(double costoEmbalaje) throws DatosInvalidosException {
        validarCostoEmbalaje(costoEmbalaje);
        this.costoEmbalaje = costoEmbalaje;
    }

    @Override
    public double calcularPrecioFinal() {
        return calcularPrecioConDescuento() + costoEmbalaje;
    }

    @Override
    public String getTipoProducto() {
        return "Físico";
    }

    @Override
    public String mostrarInformacion() {
        return super.mostrarInformacion() + String.format(" | Embalaje: $%.2f", costoEmbalaje);
    }
}