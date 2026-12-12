package model;

import java.time.LocalDate;
import exceptions.DatosInvalidosException;
import interfaces.Mostrable;

public class Calificacion implements Mostrable {

    public static final int PUNTAJE_MINIMO = 1;
    public static final int PUNTAJE_MAXIMO = 5;

    private int id;
    private Usuario usuario;
    private Producto producto;
    private int puntuacion;
    private String comentario;
    private String fecha;

    //Calificacion nueva
    public Calificacion(Usuario usuario, Producto producto, int puntuacion, String comentario)
            throws DatosInvalidosException {
        this(0, usuario, producto, puntuacion, comentario, LocalDate.now().toString());
    }


    public Calificacion(int id, Usuario usuario, Producto producto, int puntuacion,
                        String comentario, String fecha) throws DatosInvalidosException {
        if (usuario == null) {
            throw new DatosInvalidosException("La calificación debe estar asociada a un usuario.");
        }
        if (producto == null) {
            throw new DatosInvalidosException("La calificación debe estar asociada a un producto.");
        }
        if (puntuacion < PUNTAJE_MINIMO || puntuacion > PUNTAJE_MAXIMO) {
            throw new DatosInvalidosException("La puntuación debe estar entre " + PUNTAJE_MINIMO + " y " + PUNTAJE_MAXIMO + ".");
        }
        if (comentario == null || comentario.trim().isEmpty()) {
            throw new DatosInvalidosException("El comentario de la calificación no puede estar vacío.");
        }

        this.id = id;
        this.usuario = usuario;
        this.producto = producto;
        this.puntuacion = puntuacion;
        this.comentario = comentario.trim();
        this.fecha = (fecha == null || fecha.trim().isEmpty())
                ? LocalDate.now().toString()
                : fecha.trim();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) throws DatosInvalidosException {
        if (this.id != 0) {
            throw new DatosInvalidosException("No se puede modificar el ID de una calificación ya registrada.");
        }
        if (id <= 0) {
            throw new DatosInvalidosException("El ID asignado debe ser mayor a cero.");
        }
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(int puntuacion) throws DatosInvalidosException {
        if (puntuacion < PUNTAJE_MINIMO || puntuacion > PUNTAJE_MAXIMO) {
            throw new DatosInvalidosException("La puntuación debe estar entre " + PUNTAJE_MINIMO + " y " + PUNTAJE_MAXIMO + ".");
        }
        this.puntuacion = puntuacion;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) throws DatosInvalidosException {
        if (comentario == null || comentario.trim().isEmpty()) {
            throw new DatosInvalidosException("El comentario de la calificación no puede estar vacío.");
        }
        this.comentario = comentario.trim();
    }

    public String getFecha() {
        return fecha;
    }

    @Override
    public String mostrarInformacion() {
        return String.format("[Calificación #%d] Prod: %s | %d/%d estrellas | Usuario: %s | \"%s\" (%s)",
                id, producto.getNombre(), puntuacion, PUNTAJE_MAXIMO,
                usuario.getNombre(), comentario, fecha);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}