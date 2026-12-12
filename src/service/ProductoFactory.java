package service;

import exceptions.DatosInvalidosException;
import model.Categoria;
import model.Producto;
import model.ProductoDigital;
import model.ProductoFisico;
import model.ProductoImportado;

public class ProductoFactory {

    public static final String TIPO_FISICO = "FISICO";
    public static final String TIPO_DIGITAL = "DIGITAL";
    public static final String TIPO_IMPORTADO = "IMPORTADO";

    public static Producto crearProducto(String tipo, String codigo, String nombre, String descripcion,
                                         double precioBase, Categoria categoria, int stock, double peso,
                                         double adicionalNumerico, String formatoLicencia)
            throws DatosInvalidosException {
        if (tipo == null || tipo.trim().isEmpty()) {
            throw new DatosInvalidosException("Debe especificar el tipo de producto a crear.");
        }

        String tipoNormalizado = tipo.trim().toUpperCase();
        if (TIPO_FISICO.equals(tipoNormalizado) || "FÍSICO".equals(tipoNormalizado)) {
            return crearProductoFisico(codigo, nombre, descripcion, precioBase,
                    categoria, stock, peso, adicionalNumerico);
        }
        if (TIPO_DIGITAL.equals(tipoNormalizado)) {
            return crearProductoDigital(codigo, nombre, descripcion, precioBase,
                    categoria, stock, formatoLicencia);
        }
        if (TIPO_IMPORTADO.equals(tipoNormalizado)) {
            return crearProductoImportado(codigo, nombre, descripcion, precioBase,
                    categoria, stock, peso, adicionalNumerico);
        }
        throw new DatosInvalidosException("Tipo de producto no válido: " + tipo);
    }

    public static ProductoFisico crearProductoFisico(String codigo, String nombre, String descripcion,
                                                     double precioBase, Categoria categoria, int stock,
                                                     double peso, double costoEmbalaje)
            throws DatosInvalidosException {
        return new ProductoFisico(codigo, nombre, descripcion, precioBase, categoria, stock, peso, costoEmbalaje);
    }

    public static ProductoDigital crearProductoDigital(String codigo, String nombre, String descripcion,
                                                       double precioBase, Categoria categoria, int stock,
                                                       String formatoLicencia)
            throws DatosInvalidosException {
        return new ProductoDigital(codigo, nombre, descripcion, precioBase, categoria, stock, formatoLicencia);
    }

    public static ProductoImportado crearProductoImportado(String codigo, String nombre, String descripcion,
                                                           double precioBase, Categoria categoria, int stock,
                                                           double peso, double impuestoImportacion)
            throws DatosInvalidosException {
        return new ProductoImportado(codigo, nombre, descripcion, precioBase,
                categoria, stock, peso, impuestoImportacion);
    }
}