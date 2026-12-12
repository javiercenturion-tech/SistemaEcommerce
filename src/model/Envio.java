package model;

import java.time.LocalDate;
import exceptions.DatosInvalidosException;
import interfaces.Mostrable;

public class Envio implements Mostrable {

    public static final String TIPO_RETIRO_SUCURSAL = "Retiro en sucursal";
    public static final String TIPO_DOMICILIO_ESTANDAR = "Envío a domicilio estándar";
    public static final String TIPO_DOMICILIO_EXPRESS = "Envío a domicilio express";

    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_EN_PREPARACION = "En preparación";
    public static final String ESTADO_DESPACHADO = "Despachado";
    public static final String ESTADO_ENTREGADO = "Entregado";
    public static final String ESTADO_CANCELADO = "Cancelado";

    private int id;
    private String tipoEnvio;
    private String direccionDestino;
    private double costoEnvio;
    private String estado;
    private String fechaCreacion;
    private String codigoSeguimiento;

    //Alta de envio nuevo
    public Envio(String tipoEnvio, String direccionDestino, double pesoTotalKg)
            throws DatosInvalidosException {
        this(0, tipoEnvio, direccionDestino, calcularCostoPorPeso(tipoEnvio, pesoTotalKg),
                ESTADO_PENDIENTE, LocalDate.now().toString(), generarCodigoSeguimiento(tipoEnvio));
    }


    public Envio(int id, String tipoEnvio, String direccionDestino, double costoEnvio,
                 String estado, String fechaCreacion, String codigoSeguimiento)
            throws DatosInvalidosException {
        if (!esTipoValido(tipoEnvio)) {
            throw new DatosInvalidosException("El tipo de envío no es válido.");
        }
        if (TIPO_RETIRO_SUCURSAL.equals(tipoEnvio)) {
            if (direccionDestino == null || direccionDestino.trim().isEmpty()) {
                direccionDestino = "Sucursal Central";
            }
        } else {
            if (direccionDestino == null || direccionDestino.trim().isEmpty()) {
                throw new DatosInvalidosException("La dirección de destino es obligatoria para envíos a domicilio.");
            }
        }
        if (costoEnvio < 0) {
            throw new DatosInvalidosException("El costo de envío no puede ser negativo.");
        }
        if (!esEstadoValido(estado)) {
            throw new DatosInvalidosException("El estado del envío no es válido.");
        }
        if (codigoSeguimiento == null || codigoSeguimiento.trim().isEmpty()) {
            throw new DatosInvalidosException("El código de seguimiento no puede estar vacío.");
        }

        this.id = id;
        this.tipoEnvio = tipoEnvio;
        this.direccionDestino = direccionDestino.trim();
        this.costoEnvio = costoEnvio;
        this.estado = estado;
        this.fechaCreacion = (fechaCreacion == null || fechaCreacion.trim().isEmpty())
                ? LocalDate.now().toString()
                : fechaCreacion.trim();
        this.codigoSeguimiento = codigoSeguimiento.trim().toUpperCase();
    }

    public static boolean esTipoValido(String tipo) {
        if (tipo == null) {
            return false;
        }
        return TIPO_RETIRO_SUCURSAL.equals(tipo)
                || TIPO_DOMICILIO_ESTANDAR.equals(tipo)
                || TIPO_DOMICILIO_EXPRESS.equals(tipo);
    }

    public static boolean esEstadoValido(String estado) {
        if (estado == null) {
            return false;
        }
        return ESTADO_PENDIENTE.equals(estado)
                || ESTADO_EN_PREPARACION.equals(estado)
                || ESTADO_DESPACHADO.equals(estado)
                || ESTADO_ENTREGADO.equals(estado)
                || ESTADO_CANCELADO.equals(estado);
    }

    public static double calcularCostoPorPeso(String tipoEnvio, double pesoTotalKg)
            throws DatosInvalidosException {
        if (!esTipoValido(tipoEnvio)) {
            throw new DatosInvalidosException("El tipo de envío no es válido.");
        }
        if (pesoTotalKg < 0) {
            throw new DatosInvalidosException("El peso total no puede ser negativo.");
        }
        if (TIPO_RETIRO_SUCURSAL.equals(tipoEnvio)) {
            return 0.0;
        }
        if (TIPO_DOMICILIO_ESTANDAR.equals(tipoEnvio)) {
            return 1500.0 + (pesoTotalKg * 250.0);
        }
        return 3000.0 + (pesoTotalKg * 500.0);
    }

    private static String generarCodigoSeguimiento(String tipoEnvio) {
        String prefijo = TIPO_RETIRO_SUCURSAL.equals(tipoEnvio) ? "RET-" : "ENV-";
        long sufijo = System.currentTimeMillis() % 1000000L;
        return prefijo + sufijo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) throws DatosInvalidosException {
        if (this.id != 0) {
            throw new DatosInvalidosException("No se puede modificar el ID de un envío ya registrado.");
        }
        if (id <= 0) {
            throw new DatosInvalidosException("El ID asignado debe ser mayor a cero.");
        }
        this.id = id;
    }

    public String getTipoEnvio() {
        return tipoEnvio;
    }

    public String getDireccionDestino() {
        return direccionDestino;
    }

    public void setDireccionDestino(String direccionDestino) throws DatosInvalidosException {
        if (!TIPO_RETIRO_SUCURSAL.equals(this.tipoEnvio)
                && (direccionDestino == null || direccionDestino.trim().isEmpty())) {
            throw new DatosInvalidosException("La dirección de destino no puede estar vacía.");
        }
        this.direccionDestino = (direccionDestino == null || direccionDestino.trim().isEmpty())
                ? "Sucursal Central"
                : direccionDestino.trim();
    }

    public double getCostoEnvio() {
        return costoEnvio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String nuevoEstado) throws DatosInvalidosException {
        if (!esEstadoValido(nuevoEstado)) {
            throw new DatosInvalidosException("El estado del envío no es válido.");
        }
        if (ESTADO_ENTREGADO.equals(this.estado) && !ESTADO_ENTREGADO.equals(nuevoEstado)) {
            throw new DatosInvalidosException("Un envío ya entregado no puede cambiar a otro estado.");
        }
        if (ESTADO_CANCELADO.equals(this.estado) && !ESTADO_CANCELADO.equals(nuevoEstado)) {
            throw new DatosInvalidosException("Un envío cancelado no puede reactivarse.");
        }
        this.estado = nuevoEstado;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public String getCodigoSeguimiento() {
        return codigoSeguimiento;
    }

    @Override
    public String mostrarInformacion() {
        return String.format("[Envío ID: %d] Guía: %s | %s | Destino: %s | Costo: $%.2f | Estado: %s | Fecha: %s",
                id, codigoSeguimiento, tipoEnvio, direccionDestino, costoEnvio, estado, fechaCreacion);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}