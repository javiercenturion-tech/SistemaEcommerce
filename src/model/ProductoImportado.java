package model;

import exceptions.DatosInvalidosException;

public class ProductoImportado extends Producto {

    private double impuestoImportacion;

    public ProductoImportado(String codigo, String nombre, String descripcion, double precioBase,
                             Categoria categoria, int stock, double peso, double impuestoImportacion)
            throws DatosInvalidosException {
        super(codigo, nombre, descripcion, precioBase, categoria, stock, peso);
        validarImpuesto(impuestoImportacion);
        this.impuestoImportacion = impuestoImportacion;
    }

    public ProductoImportado(int id, String codigo, String nombre, String descripcion, double precioBase,
                             Categoria categoria, int stock, double peso, String estado,
                             double porcentajeDescuento, double impuestoImportacion)
            throws DatosInvalidosException {
        super(id, codigo, nombre, descripcion, precioBase, categoria, stock, peso, estado, porcentajeDescuento);
        validarImpuesto(impuestoImportacion);
        this.impuestoImportacion = impuestoImportacion;
    }

    private void validarImpuesto(double impuesto) throws DatosInvalidosException {
        if (impuesto < 0 || impuesto > 100) {
            throw new DatosInvalidosException("El impuesto de importación debe estar entre 0% y 100%.");
        }
    }

    public double getImpuestoImportacion() {
        return impuestoImportacion;
    }

    public void setImpuestoImportacion(double impuestoImportacion) throws DatosInvalidosException {
        validarImpuesto(impuestoImportacion);
        this.impuestoImportacion = impuestoImportacion;
    }

    @Override
    public double calcularPrecioFinal() {
        double conDescuento = calcularPrecioConDescuento();
        return conDescuento + (conDescuento * impuestoImportacion / 100.0);
    }

    @Override
    public String getTipoProducto() {
        return "Importado";
    }

    @Override
    public String mostrarInformacion() {
        return super.mostrarInformacion() + String.format(" | Impuesto imp.: %.1f%%", impuestoImportacion);
    }
}