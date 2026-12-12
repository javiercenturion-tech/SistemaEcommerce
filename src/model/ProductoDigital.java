package model;

import exceptions.DatosInvalidosException;

public class ProductoDigital extends Producto {

    private String formatoLicencia;

    public ProductoDigital(String codigo, String nombre, String descripcion, double precioBase,
                           Categoria categoria, int stock, String formatoLicencia)
            throws DatosInvalidosException {
        super(codigo, nombre, descripcion, precioBase, categoria, stock, 0.0);
        validarTexto(formatoLicencia, "El formato o licencia del producto digital es obligatorio.");
        this.formatoLicencia = formatoLicencia.trim();
    }

    public ProductoDigital(int id, String codigo, String nombre, String descripcion, double precioBase,
                           Categoria categoria, int stock, String estado,
                           double porcentajeDescuento, String formatoLicencia)
            throws DatosInvalidosException {
        super(id, codigo, nombre, descripcion, precioBase, categoria, stock, 0.0, estado, porcentajeDescuento);
        validarTexto(formatoLicencia, "El formato o licencia del producto digital es obligatorio.");
        this.formatoLicencia = formatoLicencia.trim();
    }

    public String getFormatoLicencia() {
        return formatoLicencia;
    }

    public void setFormatoLicencia(String formatoLicencia) throws DatosInvalidosException {
        validarTexto(formatoLicencia, "El formato o licencia del producto digital es obligatorio.");
        this.formatoLicencia = formatoLicencia.trim();
    }

    @Override
    public void setPeso(double peso) throws DatosInvalidosException {
        if (peso != 0) {
            throw new DatosInvalidosException("Un producto digital no puede tener peso físico.");
        }
        super.setPeso(0.0);
    }

    @Override
    public double calcularPrecioFinal() {
        return calcularPrecioConDescuento();
    }

    @Override
    public String getTipoProducto() {
        return "Digital";
    }

    @Override
    public String mostrarInformacion() {
        return super.mostrarInformacion() + " | Formato: " + formatoLicencia;
    }
}