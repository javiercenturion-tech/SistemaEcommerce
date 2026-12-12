package model;

import exceptions.DatosInvalidosException;
import exceptions.StockInsuficienteException;
import interfaces.Mostrable;

public class ItemCarrito implements Mostrable {

    private Producto producto;
    private int cantidad;
    private double precioUnitario;
    private double subtotal;

    //Alta de item en carrito
    public ItemCarrito(Producto producto, int cantidad)
            throws DatosInvalidosException, StockInsuficienteException {
        if (producto == null) {
            throw new DatosInvalidosException("El producto del ítem no puede ser nulo.");
        }
        if (cantidad <= 0) {
            throw new DatosInvalidosException("La cantidad debe ser mayor a cero.");
        }
        if (!producto.validarDisponibilidad(cantidad)) {
            throw new StockInsuficienteException("Stock insuficiente o producto no disponible para: "
                    + producto.getNombre() + " (stock actual: " + producto.getStock() + ").");
        }

        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.calcularPrecioFinal();
        this.subtotal = this.precioUnitario * this.cantidad;
    }

    //Reconstruccion de detalle desde SQL
    public ItemCarrito(Producto producto, int cantidad, double precioUnitario) throws DatosInvalidosException {
        if (producto == null) {
            throw new DatosInvalidosException("El producto del ítem no puede ser nulo.");
        }
        if (cantidad <= 0) {
            throw new DatosInvalidosException("La cantidad debe ser mayor a cero.");
        }
        if (precioUnitario <= 0) {
            throw new DatosInvalidosException("El precio unitario debe ser mayor a cero.");
        }

        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = this.precioUnitario * this.cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int nuevaCantidad) throws DatosInvalidosException, StockInsuficienteException {
        if (nuevaCantidad <= 0) {
            throw new DatosInvalidosException("La cantidad debe ser mayor a cero.");
        }
        if (!producto.validarDisponibilidad(nuevaCantidad)) {
            throw new StockInsuficienteException("Stock insuficiente para " + producto.getNombre()
                    + " (stock actual: " + producto.getStock() + ").");
        }

        this.cantidad = nuevaCantidad;
        this.precioUnitario = producto.calcularPrecioFinal();
        this.subtotal = this.precioUnitario * this.cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public double getSubtotal() {
        return subtotal;
    }

    @Override
    public String mostrarInformacion() {
        return String.format("%s (%s) | Cant: %d | Unit: $%.2f | Subtotal: $%.2f",
                producto.getNombre(), producto.getCodigo(), cantidad, precioUnitario, subtotal);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}