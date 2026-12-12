package model;

import java.time.LocalDate;
import exceptions.DatosInvalidosException;
import interfaces.Mostrable;

public class Reclamo implements Mostrable {

    public static final String ESTADO_ABIERTO = "Abierto";
    public static final String ESTADO_EN_REVISION = "En revisión";
    public static final String ESTADO_RESUELTO = "Resuelto";
    public static final String ESTADO_CERRADO = "Cerrado";

    private int id;
    private Usuario usuario;
    private OrdenCompra orden;
    private String asunto;
    private String descripcion;
    private String respuesta;
    private String estado;
    private String fechaCreacion;

    //Reclamo nuevo
    public Reclamo(Usuario usuario, OrdenCompra orden, String asunto, String descripcion)
            throws DatosInvalidosException {
        this(0, usuario, orden, asunto, descripcion, "", ESTADO_ABIERTO, LocalDate.now().toString());
    }


    
    public Reclamo(int id, Usuario usuario, OrdenCompra orden, String asunto, String descripcion,
                   String respuesta, String estado, String fechaCreacion)
            throws DatosInvalidosException {
        if (usuario == null) {
            throw new DatosInvalidosException("El reclamo debe estar asociado a un usuario.");
        }
        if (asunto == null || asunto.trim().isEmpty()) {
            throw new DatosInvalidosException("El asunto del reclamo no puede estar vacío.");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new DatosInvalidosException("La descripción del reclamo no puede estar vacía.");
        }
        if (!esEstadoValido(estado)) {
            throw new DatosInvalidosException("El estado del reclamo no es válido.");
        }

        this.id = id;
        this.usuario = usuario;
        this.orden = orden;
        this.asunto = asunto.trim();
        this.descripcion = descripcion.trim();
        this.respuesta = (respuesta == null) ? "" : respuesta.trim();
        this.estado = estado;
        this.fechaCreacion = (fechaCreacion == null || fechaCreacion.trim().isEmpty())
                ? LocalDate.now().toString()
                : fechaCreacion.trim();
    }

    public static boolean esEstadoValido(String estado) {
        if (estado == null) {
            return false;
        }
        return ESTADO_ABIERTO.equals(estado)
                || ESTADO_EN_REVISION.equals(estado)
                || ESTADO_RESUELTO.equals(estado)
                || ESTADO_CERRADO.equals(estado);
    }

    public void responder(String textoRespuesta) throws DatosInvalidosException {
        if (textoRespuesta == null || textoRespuesta.trim().isEmpty()) {
            throw new DatosInvalidosException("La respuesta del reclamo no puede estar vacía.");
        }
        this.respuesta = textoRespuesta.trim();
        this.estado = ESTADO_RESUELTO;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) throws DatosInvalidosException {
        if (this.id != 0) {
            throw new DatosInvalidosException("No se puede modificar el ID de un reclamo ya registrado.");
        }
        if (id <= 0) {
            throw new DatosInvalidosException("El ID asignado debe ser mayor a cero.");
        }
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public OrdenCompra getOrden() {
        return orden;
    }

    public String getAsunto() {
        return asunto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String nuevoEstado) throws DatosInvalidosException {
        if (!esEstadoValido(nuevoEstado)) {
            throw new DatosInvalidosException("El estado del reclamo no es válido.");
        }
        this.estado = nuevoEstado;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    @Override
    public String mostrarInformacion() {
        String ordenTexto = (orden != null) ? ("Orden #" + orden.getId()) : "General";
        return String.format("[Reclamo #%d] %s | %s | Asunto: %s | Estado: %s | Fecha: %s",
                id, usuario.getEmail(), ordenTexto, asunto, estado, fechaCreacion);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}