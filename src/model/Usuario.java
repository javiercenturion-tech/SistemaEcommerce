package model;

import java.time.LocalDate;
import exceptions.DatosInvalidosException;
import interfaces.Mostrable;

public class Usuario implements Mostrable {

    private int id;
    private String nombre;
    private String apellido;
    private String email;
    private String contrasena;
    private String fechaAlta;
    private boolean activo;
    private Rol rol;

    //Alta de nuevo usuario desde el sistema
    public Usuario(String nombre, String apellido, String email, String contrasena, Rol rol)
            throws DatosInvalidosException {
        this(0, nombre, apellido, email, contrasena, LocalDate.now().toString(), true, rol);
    }

    //Alta desde SQLite
    public Usuario(int id, String nombre, String apellido, String email, String contrasena,
                   String fechaAlta, boolean activo, Rol rol) throws DatosInvalidosException {
        validarTexto(nombre, "El nombre no puede estar vacío.");
        validarTexto(apellido, "El apellido no puede estar vacío.");
        validarEmail(email);
        validarTexto(contrasena, "La contraseña no puede estar vacía.");
        if (rol == null) {
            throw new DatosInvalidosException("El rol del usuario es obligatorio.");
        }

        this.id = id;
        this.nombre = nombre.trim();
        this.apellido = apellido.trim();
        this.email = email.trim().toLowerCase();
        this.contrasena = contrasena;
        this.fechaAlta = (fechaAlta == null || fechaAlta.trim().isEmpty())
                ? LocalDate.now().toString()
                : fechaAlta;
        this.activo = activo;
        this.rol = rol;
    }

    private void validarTexto(String valor, String mensajeError) throws DatosInvalidosException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatosInvalidosException(mensajeError);
        }
    }

    private void validarEmail(String email) throws DatosInvalidosException {
        if (email == null || email.trim().isEmpty() || !email.contains("@") || !email.contains(".")) {
            throw new DatosInvalidosException("El email ingresado no tiene un formato válido.");
        }
    }

    public void activar() {
        this.activo = true;
    }

    public void desactivar() {
        this.activo = false;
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
        validarTexto(nombre, "El nombre no puede estar vacío.");
        this.nombre = nombre.trim();
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) throws DatosInvalidosException {
        validarTexto(apellido, "El apellido no puede estar vacío.");
        this.apellido = apellido.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws DatosInvalidosException {
        validarEmail(email);
        this.email = email.trim().toLowerCase();
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) throws DatosInvalidosException {
        validarTexto(contrasena, "La contraseña no puede estar vacía.");
        this.contrasena = contrasena;
    }

    public String getFechaAlta() {
        return fechaAlta;
    }

    public boolean isActivo() {
        return activo;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) throws DatosInvalidosException {
        if (rol == null) {
            throw new DatosInvalidosException("El rol del usuario es obligatorio.");
        }
        this.rol = rol;
    }

    @Override
    public String mostrarInformacion() {
        String estadoTexto = activo ? "ACTIVO" : "INACTIVO";
        return String.format("[ID: %d] %s %s | Email: %s | Rol: %s | Alta: %s | Estado: %s",
                id, nombre, apellido, email, rol.getNombre(), fechaAlta, estadoTexto);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}