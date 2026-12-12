package model;

import java.util.ArrayList;
import java.util.List;
import exceptions.CarritoVacioException;
import exceptions.DatosInvalidosException;
import exceptions.ProductoNoEncontradoException;
import exceptions.StockInsuficienteException;
import interfaces.Mostrable;

public class CarritoCompras implements Mostrable {

    private Usuario cliente;
    private List<ItemCarrito> items;

    public CarritoCompras(Usuario cliente) throws DatosInvalidosException {
        if (cliente == null) {
            throw new DatosInvalidosException("El carrito debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
        this.items = new ArrayList<>();
    }

    private ItemCarrito buscarItemPorCodigo(String codigoProducto) {
        if (codigoProducto == null) {
            return null;
        }
        String codigoBuscado = codigoProducto.trim();
        for (ItemCarrito item : items) {
            if (item.getProducto().getCodigo().equalsIgnoreCase(codigoBuscado)) {
                return item;
            }
        }
        return null;
    }

    public void agregarProducto(Producto producto, int cantidad)
            throws DatosInvalidosException, StockInsuficienteException {
        if (producto == null) {
            throw new DatosInvalidosException("El producto a agregar no puede ser nulo.");
        }
        if (cantidad <= 0) {
            throw new DatosInvalidosException("La cantidad a agregar debe ser mayor a cero.");
        }

        ItemCarrito existente = buscarItemPorCodigo(producto.getCodigo());
        if (existente != null) {
            int nuevaCantidad = existente.getCantidad() + cantidad;
            existente.setCantidad(nuevaCantidad);
        } else {
            ItemCarrito nuevoItem = new ItemCarrito(producto, cantidad);
            items.add(nuevoItem);
        }
    }

    public void modificarCantidad(String codigoProducto, int nuevaCantidad)
            throws DatosInvalidosException, ProductoNoEncontradoException, StockInsuficienteException {
        if (codigoProducto == null || codigoProducto.trim().isEmpty()) {
            throw new DatosInvalidosException("El código del producto no puede estar vacío.");
        }

        ItemCarrito item = buscarItemPorCodigo(codigoProducto);
        if (item == null) {
            throw new ProductoNoEncontradoException("El producto con código " + codigoProducto + " no está en el carrito.");
        }
        item.setCantidad(nuevaCantidad);
    }

    public void eliminarProducto(String codigoProducto)
            throws DatosInvalidosException, ProductoNoEncontradoException {
        if (codigoProducto == null || codigoProducto.trim().isEmpty()) {
            throw new DatosInvalidosException("El código del producto no puede estar vacío.");
        }

        String codigoBuscado = codigoProducto.trim();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProducto().getCodigo().equalsIgnoreCase(codigoBuscado)) {
                items.remove(i);
                return;
            }
        }
        throw new ProductoNoEncontradoException("El producto con código " + codigoProducto + " no está en el carrito.");
    }

    public void vaciarCarrito() {
        items.clear();
    }

    public boolean estaVacio() {
        return items.isEmpty();
    }

    public void validarNoVacio() throws CarritoVacioException {
        if (items.isEmpty()) {
            throw new CarritoVacioException("El carrito de compras está vacío.");
        }
    }

    public double calcularSubtotal() {
        double subtotal = 0.0;
        for (ItemCarrito item : items) {
            subtotal += item.getSubtotal();
        }
        return subtotal;
    }

    public double calcularTotal() {
        return calcularSubtotal();
    }

    public double calcularTotal(double costoEnvio) throws DatosInvalidosException {
        if (costoEnvio < 0) {
            throw new DatosInvalidosException("El costo de envío no puede ser negativo.");
        }
        return calcularSubtotal() + costoEnvio;
    }

    public Usuario getCliente() {
        return cliente;
    }

    public List<ItemCarrito> getItems() {
        return new ArrayList<>(items);
    }

    @Override
    public String mostrarInformacion() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Carrito de ").append(cliente.getNombre()).append(" ").append(cliente.getApellido()).append(" ===\n");
        if (items.isEmpty()) {
            sb.append("(El carrito se encuentra vacío)");
            return sb.toString();
        }
        for (ItemCarrito item : items) {
            sb.append("- ").append(item.mostrarInformacion()).append("\n");
        }
        sb.append(String.format("Subtotal: $%.2f | Total: $%.2f", calcularSubtotal(), calcularTotal()));
        return sb.toString();
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}