package model;

import java.time.LocalDate;
import exceptions.DatosInvalidosException;
import interfaces.Mostrable;

public class Devolucion implements Mostrable {

    public static final String ESTADO_SOLICITADA = "Solicitada";
    public static final String ESTADO_APROBADA = "Aprobada";
    public static final String ESTADO_RECHAZADA = "Rechazada";
    public static final String ESTADO_COMPLETADA = "Completada";

    private int id;
    private OrdenCompra orden;
    private Producto producto;
    private int cantidad;
    private String motivo;
    private String estado;
    private String fechaSolicitud;
    private double montoReembolso;

    //Solicitud nueva de devolucion
    public Devolucion(OrdenCompra orden, Producto producto, int cantidad, String motivo)
            throws DatosInvalidosException {
        this(0, orden, producto, cantidad, motivo, ESTADO_SOLICITADA,
                LocalDate.now().toString(), producto != null ? producto.calcularPrecioFinal() * cantidad : 0.0);
    }

    
    
    public Devolucion(int id, OrdenCompra orden, Producto producto, int cantidad, String motivo,
                      String estado, String fechaSolicitud, double montoReembolso)
            throws DatosInvalidosException {
        if (orden == null) {
            throw new DatosInvalidosException("La devolución debe estar asociada a una orden de compra.");
        }
        if (producto == null) {
            throw new DatosInvalidosException("El producto a devolver es obligatorio.");
        }
        if (cantidad <= 0) {
            throw new DatosInvalidosException("La cantidad a devolver debe ser mayor a cero.");
        }
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new DatosInvalidosException("El motivo de la devolución no puede estar vacío.");
        }
        if (!esEstadoValido(estado)) {
            throw new DatosInvalidosException("El estado de la devolución no es válido.");
        }
        if (montoReembolso < 0) {
            throw new DatosInvalidosException("El monto de reembolso no puede ser negativo.");
        }

        this.id = id;
        this.orden = orden;
        this.producto = producto;
        this.cantidad = cantidad;
        this.motivo = motivo.trim();
        this.estado = estado;
        this.fechaSolicitud = (fechaSolicitud == null || fechaSolicitud.trim().isEmpty())
                ? LocalDate.now().toString()
                : fechaSolicitud.trim();
        this.montoReembolso = montoReembolso;
    }

    public static boolean esEstadoValido(String estado) {
        if (estado == null) {
            return false;
        }
        return ESTADO_SOLICITADA.equals(estado)
                || ESTADO_APROBADA.equals(estado)
                || ESTADO_RECHAZADA.equals(estado)
                || ESTADO_COMPLETADA.equals(estado);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) throws DatosInvalidosException {
        if (this.id != 0) {
            throw new DatosInvalidosException("No se puede modificar el ID de una devolución ya registrada.");
        }
        if (id <= 0) {
            throw new DatosInvalidosException("El ID asignado debe ser mayor a cero.");
        }
        this.id = id;
    }

    public OrdenCompra getOrden() {
        return orden;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public String getMotivo() {
        return motivo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String nuevoEstado) throws DatosInvalidosException {
        if (!esEstadoValido(nuevoEstado)) {
            throw new DatosInvalidosException("El estado de la devolución no es válido.");
        }
        this.estado = nuevoEstado;
    }

    public String getFechaSolicitud() {
        return fechaSolicitud;
    }

    public double getMontoReembolso() {
        return montoReembolso;
    }

    @Override
    public String mostrarInformacion() {
        return String.format("[Devolución #%d] Orden #%d | Prod: %s | Cant: %d | Reembolso: $%.2f | Estado: %s | Motivo: %s",
                id, orden.getId(), producto.getNombre(), cantidad, montoReembolso, estado, motivo);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}