package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import exceptions.CarritoVacioException;
import exceptions.DatosInvalidosException;
import interfaces.Mostrable;

public class OrdenCompra implements Mostrable {

    public static final String ESTADO_PENDIENTE_PAGO = "Pendiente de pago";
    public static final String ESTADO_PAGADA = "Pagada";
    public static final String ESTADO_EN_PREPARACION = "En preparación";
    public static final String ESTADO_ENVIADA = "Enviada";
    public static final String ESTADO_ENTREGADA = "Entregada";
    public static final String ESTADO_CANCELADA = "Cancelada";

    private int id;
    private Usuario cliente;
    private List<ItemCarrito> items;
    private Envio envio;
    private Pago pago;
    private String fechaCreacion;
    private String estado;
    private double subtotal;
    private double total;

    //Crea una orden nueva
    public OrdenCompra(Usuario cliente, CarritoCompras carrito, Envio envio)
            throws DatosInvalidosException, CarritoVacioException {
        if (cliente == null) {
            throw new DatosInvalidosException("La orden debe estar asociada a un cliente.");
        }
        if (carrito == null) {
            throw new DatosInvalidosException("El carrito no puede ser nulo.");
        }
        carrito.validarNoVacio();
        if (envio == null) {
            throw new DatosInvalidosException("El envío de la orden es obligatorio.");
        }

        this.id = 0;
        this.cliente = cliente;
        this.items = new ArrayList<>();
        for (ItemCarrito item : carrito.getItems()) {
            this.items.add(new ItemCarrito(item.getProducto(), item.getCantidad(), item.getPrecioUnitario()));
        }
        this.envio = envio;
        this.pago = null;
        this.fechaCreacion = LocalDate.now().toString();
        this.estado = ESTADO_PENDIENTE_PAGO;
        recalcularTotales();
    }


    public OrdenCompra(int id, Usuario cliente, List<ItemCarrito> items, Envio envio, Pago pago,
                       String fechaCreacion, String estado, double subtotal, double total)
            throws DatosInvalidosException {
        if (cliente == null) {
            throw new DatosInvalidosException("La orden debe estar asociada a un cliente.");
        }
        if (items == null || items.isEmpty()) {
            throw new DatosInvalidosException("Una orden debe tener al menos un ítem.");
        }
        if (envio == null) {
            throw new DatosInvalidosException("El envío de la orden es obligatorio.");
        }
        if (!esEstadoValido(estado)) {
            throw new DatosInvalidosException("El estado de la orden no es válido.");
        }
        if (subtotal < 0 || total < 0) {
            throw new DatosInvalidosException("Los importes de la orden no pueden ser negativos.");
        }

        this.id = id;
        this.cliente = cliente;
        this.items = new ArrayList<>(items);
        this.envio = envio;
        this.pago = pago;
        this.fechaCreacion = (fechaCreacion == null || fechaCreacion.trim().isEmpty())
                ? LocalDate.now().toString()
                : fechaCreacion.trim();
        this.estado = estado;
        this.subtotal = subtotal;
        this.total = total;
    }

    public static boolean esEstadoValido(String estado) {
        if (estado == null) {
            return false;
        }
        return ESTADO_PENDIENTE_PAGO.equals(estado)
                || ESTADO_PAGADA.equals(estado)
                || ESTADO_EN_PREPARACION.equals(estado)
                || ESTADO_ENVIADA.equals(estado)
                || ESTADO_ENTREGADA.equals(estado)
                || ESTADO_CANCELADA.equals(estado);
    }

    public void recalcularTotales() {
        double sumaItems = 0.0;
        for (ItemCarrito item : items) {
            sumaItems += item.getSubtotal();
        }
        this.subtotal = sumaItems;
        this.total = this.subtotal + envio.getCostoEnvio();
    }

    public double calcularPesoTotal() {
        double pesoTotal = 0.0;
        for (ItemCarrito item : items) {
            pesoTotal += item.getProducto().getPeso() * item.getCantidad();
        }
        return pesoTotal;
    }

    public void asociarPago(Pago pago) throws DatosInvalidosException {
        if (pago == null) {
            throw new DatosInvalidosException("El pago asociado no puede ser nulo.");
        }
        this.pago = pago;
        if (Pago.ESTADO_APROBADO.equals(pago.getEstado()) && ESTADO_PENDIENTE_PAGO.equals(this.estado)) {
            this.estado = ESTADO_PAGADA;
        }
    }

    public void cancelar() throws DatosInvalidosException {
        if (ESTADO_ENTREGADA.equals(this.estado)) {
            throw new DatosInvalidosException("No se puede cancelar una orden ya entregada.");
        }
        if (ESTADO_CANCELADA.equals(this.estado)) {
            throw new DatosInvalidosException("La orden ya se encuentra cancelada.");
        }
        this.estado = ESTADO_CANCELADA;
        this.envio.setEstado(Envio.ESTADO_CANCELADO);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) throws DatosInvalidosException {
        if (this.id != 0) {
            throw new DatosInvalidosException("No se puede modificar el ID de una orden ya registrada.");
        }
        if (id <= 0) {
            throw new DatosInvalidosException("El ID asignado debe ser mayor a cero.");
        }
        this.id = id;
    }

    public Usuario getCliente() {
        return cliente;
    }

    public List<ItemCarrito> getItems() {
        return new ArrayList<>(items);
    }

    public Envio getEnvio() {
        return envio;
    }

    public Pago getPago() {
        return pago;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String nuevoEstado) throws DatosInvalidosException {
        if (!esEstadoValido(nuevoEstado)) {
            throw new DatosInvalidosException("El estado de la orden no es válido.");
        }
        if (ESTADO_CANCELADA.equals(this.estado) && !ESTADO_CANCELADA.equals(nuevoEstado)) {
            throw new DatosInvalidosException("Una orden cancelada no puede cambiar a otro estado.");
        }
        this.estado = nuevoEstado;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getTotal() {
        return total;
    }

    @Override
    public String mostrarInformacion() {
        String estadoPago = (pago != null) ? pago.getEstado() : "Sin pago";
        return String.format("[Orden #%d] Fecha: %s | Cliente: %s %s | Estado: %s | Pago: %s | Subtotal: $%.2f | Envío: $%.2f | Total: $%.2f",
                id, fechaCreacion, cliente.getNombre(), cliente.getApellido(),
                estado, estadoPago, subtotal, envio.getCostoEnvio(), total);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}