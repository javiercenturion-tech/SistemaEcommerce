package model;

import exceptions.DatosInvalidosException;
import interfaces.Mostrable;

public class Rol implements Mostrable {

    public static final String CLIENTE = "Cliente";
    public static final String ADMINISTRADOR = "Administrador";
    public static final String OPERADOR_VENTAS = "Operador de Ventas";
    public static final String RESPONSABLE_LOGISTICA = "Responsable de Logística";

    private int id;
    private String nombre;
    private String descripcion;

    //Alta de rol desde el sistema
    public Rol(String nombre, String descripcion) throws DatosInvalidosException {
        this(0, nombre, descripcion);
    }

    //Alta desde SQLite
    public Rol(int id, String nombre, String descripcion) throws DatosInvalidosException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatosInvalidosException("El nombre del rol no puede estar vacío.");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new DatosInvalidosException("La descripción de permisos del rol no puede estar vacía.");
        }

        this.id = id;
        this.nombre = nombre.trim();
        this.descripcion = descripcion.trim();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) throws DatosInvalidosException {
        if (this.id != 0) {
            throw new DatosInvalidosException("No se puede modificar el ID de un rol ya identificado.");
        }
        if (id <= 0) {
            throw new DatosInvalidosException("El ID asignado debe ser mayor a cero.");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws DatosInvalidosException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatosInvalidosException("El nombre del rol no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws DatosInvalidosException {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new DatosInvalidosException("La descripción de permisos del rol no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    @Override
    public String mostrarInformacion() {
        return String.format("[ID: %d] Rol: %s | Permisos: %s", id, nombre, descripcion);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}