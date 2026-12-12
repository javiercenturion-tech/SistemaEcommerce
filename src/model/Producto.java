package model;

import exceptions.DatosInvalidosException;
import interfaces.Descontable;
import interfaces.Mostrable;

public abstract class Producto implements Mostrable, Descontable {

    public static final String ESTADO_ACTIVO = "Activo";
    public static final String ESTADO_INACTIVO = "Inactivo";
    public static final String ESTADO_SIN_STOCK = "Sin stock";
    public static final String ESTADO_SUSPENDIDO = "Suspendido";

    private int id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private double precioBase;
    private Categoria categoria;
    private int stock;
    private double peso;
    private String estado;
    private double porcentajeDescuento;

    //Alta de producto nuevo desde el sistema
    protected Producto(String codigo, String nombre, String descripcion, double precioBase,
                       Categoria categoria, int stock, double peso) throws DatosInvalidosException {
        this(0, codigo, nombre, descripcion, precioBase, categoria, stock, peso, ESTADO_ACTIVO, 0.0);
    }

    //Alta desde SQLite
    protected Producto(int id, String codigo, String nombre, String descripcion, double precioBase,
                       Categoria categoria, int stock, double peso, String estado,
                       double porcentajeDescuento) throws DatosInvalidosException {
        validarTexto(codigo, "El código del producto no puede estar vacío.");
        validarTexto(nombre, "El nombre del producto no puede estar vacío.");
        validarTexto(descripcion, "La descripción del producto no puede estar vacía.");
        if (precioBase <= 0) {
            throw new DatosInvalidosException("El precio del producto debe ser mayor a cero.");
        }
        if (categoria == null) {
            throw new DatosInvalidosException("La categoría del producto es obligatoria.");
        }
        if (stock < 0) {
            throw new DatosInvalidosException("El stock del producto no puede ser negativo.");
        }
        if (peso < 0) {
            throw new DatosInvalidosException("El peso del producto no puede ser negativo.");
        }
        if (!esEstadoValido(estado)) {
            throw new DatosInvalidosException("El estado del producto no es válido.");
        }
        if (porcentajeDescuento < 0 || porcentajeDescuento >= 100) {
            throw new DatosInvalidosException("El descuento debe estar entre 0% y menos de 100%.");
        }

        this.id = id;
        this.codigo = codigo.trim().toUpperCase();
        this.nombre = nombre.trim();
        this.descripcion = descripcion.trim();
        this.precioBase = precioBase;
        this.categoria = categoria;
        this.stock = stock;
        this.peso = peso;
        this.estado = estado;
        this.porcentajeDescuento = porcentajeDescuento;
        actualizarEstadoSegunStock();
    }

    public static boolean esEstadoValido(String estado) {
        if (estado == null) {
            return false;
        }
        return ESTADO_ACTIVO.equals(estado)
                || ESTADO_INACTIVO.equals(estado)
                || ESTADO_SIN_STOCK.equals(estado)
                || ESTADO_SUSPENDIDO.equals(estado);
    }

    protected void validarTexto(String valor, String mensajeError) throws DatosInvalidosException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatosInvalidosException(mensajeError);
        }
    }

    protected void actualizarEstadoSegunStock() {
        if (ESTADO_SUSPENDIDO.equals(this.estado) || ESTADO_INACTIVO.equals(this.estado)) {
            return;
        }
        if (this.stock == 0) {
            this.estado = ESTADO_SIN_STOCK;
        } else if (ESTADO_SIN_STOCK.equals(this.estado)) {
            this.estado = ESTADO_ACTIVO;
        }
    }

    public boolean validarDisponibilidad(int cantidadSolicitada) {
        if (cantidadSolicitada <= 0) {
            return false;
        }
        if (!ESTADO_ACTIVO.equals(this.estado)) {
            return false;
        }
        return this.stock >= cantidadSolicitada;
    }

    @Override
    public void aplicarDescuento(double porcentaje) throws DatosInvalidosException {
        if (porcentaje < 0 || porcentaje >= 100) {
            throw new DatosInvalidosException("El descuento debe estar entre 0% y menos de 100%.");
        }
        this.porcentajeDescuento = porcentaje;
    }

    protected double calcularPrecioConDescuento() {
        return precioBase - (precioBase * porcentajeDescuento / 100.0);
    }

    //Metodos abstractos
    @Override
    public abstract double calcularPrecioFinal();

    public abstract String getTipoProducto();

    //Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) throws DatosInvalidosException {
        if (this.id != 0) {
            throw new DatosInvalidosException("No se puede modificar el ID de un producto ya identificado.");
        }
        if (id <= 0) {
            throw new DatosInvalidosException("El ID asignado debe ser mayor a cero.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws DatosInvalidosException {
        validarTexto(nombre, "El nombre del producto no puede estar vacío.");
        this.nombre = nombre.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws DatosInvalidosException {
        validarTexto(descripcion, "La descripción del producto no puede estar vacía.");
        this.descripcion = descripcion.trim();
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) throws DatosInvalidosException {
        if (precioBase <= 0) {
            throw new DatosInvalidosException("El precio del producto debe ser mayor a cero.");
        }
        this.precioBase = precioBase;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) throws DatosInvalidosException {
        if (categoria == null) {
            throw new DatosInvalidosException("La categoría del producto es obligatoria.");
        }
        this.categoria = categoria;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) throws DatosInvalidosException {
        if (stock < 0) {
            throw new DatosInvalidosException("El stock del producto no puede ser negativo.");
        }
        this.stock = stock;
        actualizarEstadoSegunStock();
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) throws DatosInvalidosException {
        if (peso < 0) {
            throw new DatosInvalidosException("El peso del producto no puede ser negativo.");
        }
        this.peso = peso;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) throws DatosInvalidosException {
        if (!esEstadoValido(estado)) {
            throw new DatosInvalidosException("El estado del producto no es válido.");
        }
        this.estado = estado;
        actualizarEstadoSegunStock();
    }

    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    @Override
    public String mostrarInformacion() {
        return String.format("[%s] Cod: %s | %s | Cat: %s | Base: $%.2f | Final: $%.2f | Stock: %d | Peso: %.2fkg | Estado: %s",
                getTipoProducto(), codigo, nombre, categoria.getNombre(),
                precioBase, calcularPrecioFinal(), stock, peso, estado);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}