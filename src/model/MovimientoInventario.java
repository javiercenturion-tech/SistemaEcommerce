package model;

import java.time.LocalDate;
import exceptions.DatosInvalidosException;
import interfaces.Mostrable;

public class MovimientoInventario implements Mostrable {

    public static final String TIPO_INGRESO = "INGRESO";
    public static final String TIPO_EGRESO = "EGRESO";
    public static final String TIPO_AJUSTE = "AJUSTE";

    private int id;
    private Producto producto;
    private String tipoMovimiento;
    private int cantidad;
    private int stockAnterior;
    private int stockNuevo;
    private String motivo;
    private String fecha;

    //Registro de movimiento
    public MovimientoInventario(Producto producto, String tipoMovimiento, int cantidad,
                                int stockAnterior, int stockNuevo, String motivo)
            throws DatosInvalidosException {
        this(0, producto, tipoMovimiento, cantidad, stockAnterior, stockNuevo, motivo, LocalDate.now().toString());
    }

    //Reconstruccion desde SQL
    public MovimientoInventario(int id, Producto producto, String tipoMovimiento, int cantidad,
                                int stockAnterior, int stockNuevo, String motivo, String fecha)
            throws DatosInvalidosException {
        if (producto == null) {
            throw new DatosInvalidosException("El producto del movimiento es obligatorio.");
        }
        if (!esTipoValido(tipoMovimiento)) {
            throw new DatosInvalidosException("El tipo de movimiento no es válido.");
        }
        if ((TIPO_INGRESO.equals(tipoMovimiento) || TIPO_EGRESO.equals(tipoMovimiento)) && cantidad <= 0) {
            throw new DatosInvalidosException("La cantidad del movimiento debe ser mayor a cero.");
        }
        if (TIPO_AJUSTE.equals(tipoMovimiento) && cantidad < 0) {
            throw new DatosInvalidosException("La cantidad de ajuste no puede ser negativa.");
        }
        if (stockAnterior < 0 || stockNuevo < 0) {
            throw new DatosInvalidosException("El stock no puede ser negativo.");
        }
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new DatosInvalidosException("El motivo del movimiento no puede estar vacío.");
        }

        this.id = id;
        this.producto = producto;
        this.tipoMovimiento = tipoMovimiento;
        this.cantidad = cantidad;
        this.stockAnterior = stockAnterior;
        this.stockNuevo = stockNuevo;
        this.motivo = motivo.trim();
        this.fecha = (fecha == null || fecha.trim().isEmpty())
                ? LocalDate.now().toString()
                : fecha.trim();
    }

    public static boolean esTipoValido(String tipo) {
        if (tipo == null) {
            return false;
        }
        return TIPO_INGRESO.equals(tipo)
                || TIPO_EGRESO.equals(tipo)
                || TIPO_AJUSTE.equals(tipo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) throws DatosInvalidosException {
        if (this.id != 0) {
            throw new DatosInvalidosException("No se puede modificar el ID de un movimiento ya registrado.");
        }
        if (id <= 0) {
            throw new DatosInvalidosException("El ID asignado debe ser mayor a cero.");
        }
        this.id = id;
    }

    public Producto getProducto() {
        return producto;
    }

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getStockAnterior() {
        return stockAnterior;
    }

    public int getStockNuevo() {
        return stockNuevo;
    }

    public String getMotivo() {
        return motivo;
    }

    public String getFecha() {
        return fecha;
    }

    @Override
    public String mostrarInformacion() {
        return String.format("[Mov ID: %d] %s | %s | Prod: %s (%s) | Cant: %d | Stock: %d -> %d | Motivo: %s",
                id, fecha, tipoMovimiento, producto.getNombre(), producto.getCodigo(),
                cantidad, stockAnterior, stockNuevo, motivo);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}