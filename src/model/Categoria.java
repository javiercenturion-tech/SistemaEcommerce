package model;

import exceptions.DatosInvalidosException;
import interfaces.Mostrable;

public class Categoria implements Mostrable {

    private int id;
    private String nombre;
    private String descripcion;
    private boolean activa;

    //Alta nueva
    public Categoria(String nombre, String descripcion) throws DatosInvalidosException {
        this(0, nombre, descripcion, true);
    }

    //Reconstruccion desde SQL
    public Categoria(int id, String nombre, String descripcion, boolean activa)
            throws DatosInvalidosException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatosInvalidosException("El nombre de la categoría no puede estar vacío.");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new DatosInvalidosException("La descripción de la categoría no puede estar vacía.");
        }

        this.id = id;
        this.nombre = nombre.trim();
        this.descripcion = descripcion.trim();
        this.activa = activa;
    }

    public void activar() {
        this.activa = true;
    }

    public void desactivar() {
        this.activa = false;
    }
    

    public int getId() {
        return id;
    }

    public void setId(int id) throws DatosInvalidosException {
        if (this.id != 0) {
            throw new DatosInvalidosException("No se puede modificar el ID de un registro ya identificado.");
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
            throw new DatosInvalidosException("El nombre de la categoría no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }
    

    public String getDescripcion() {
        return descripcion;
    }
    

    public void setDescripcion(String descripcion) throws DatosInvalidosException {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new DatosInvalidosException("La descripción de la categoría no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }
    

    public boolean isActiva() {
        return activa;
    }
    

    @Override
    public String mostrarInformacion() {
        String estadoTexto = activa ? "ACTIVA" : "INACTIVA";
        return String.format("[ID: %d] %s - %s (%s)", id, nombre, descripcion, estadoTexto);
    }
    

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}