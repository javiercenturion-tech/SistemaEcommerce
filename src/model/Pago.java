package model;

import java.time.LocalDate;
import exceptions.DatosInvalidosException;
import exceptions.PagoRechazadoException;
import interfaces.Mostrable;

public class Pago implements Mostrable {

    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_APROBADO = "Aprobado";
    public static final String ESTADO_RECHAZADO = "Rechazado";
    public static final String ESTADO_REEMBOLSADO = "Reembolsado";

    private int id;
    private double monto;
    private String fechaPago;
    private String estado;
    private EstrategiaPagoBase estrategiaPago;
    private String referenciaTransaccion;

    //Pago nuevo
    public Pago(double monto, EstrategiaPagoBase estrategiaPago) throws DatosInvalidosException {
        this(0, monto, LocalDate.now().toString(), ESTADO_PENDIENTE, estrategiaPago, generarReferencia());
    }

    
    public Pago(int id, double monto, String fechaPago, String estado,
                EstrategiaPagoBase estrategiaPago, String referenciaTransaccion)
            throws DatosInvalidosException {
        if (monto <= 0) {
            throw new DatosInvalidosException("El monto del pago debe ser mayor a cero.");
        }
        if (!esEstadoValido(estado)) {
            throw new DatosInvalidosException("El estado del pago no es válido.");
        }
        if (estrategiaPago == null) {
            throw new DatosInvalidosException("La estrategia o medio de pago es obligatorio.");
        }
        if (referenciaTransaccion == null || referenciaTransaccion.trim().isEmpty()) {
            throw new DatosInvalidosException("La referencia de transacción no puede estar vacía.");
        }

        this.id = id;
        this.monto = monto;
        this.fechaPago = (fechaPago == null || fechaPago.trim().isEmpty())
                ? LocalDate.now().toString()
                : fechaPago.trim();
        this.estado = estado;
        this.estrategiaPago = estrategiaPago;
        this.referenciaTransaccion = referenciaTransaccion.trim().toUpperCase();
    }

    public static boolean esEstadoValido(String estado) {
        if (estado == null) {
            return false;
        }
        return ESTADO_PENDIENTE.equals(estado)
                || ESTADO_APROBADO.equals(estado)
                || ESTADO_RECHAZADO.equals(estado)
                || ESTADO_REEMBOLSADO.equals(estado);
    }

    private static String generarReferencia() {
        long codigo = System.currentTimeMillis() % 10000000L;
        return "PAY-" + codigo;
    }

    public boolean ejecutarPago() throws PagoRechazadoException {
        try {
            boolean aprobado = estrategiaPago.procesarPago(this.monto);
            if (aprobado) {
                this.estado = ESTADO_APROBADO;
                this.fechaPago = LocalDate.now().toString();
                return true;
            }
            this.estado = ESTADO_RECHAZADO;
            throw new PagoRechazadoException("El pago fue rechazado por el procesador.");
        } catch (PagoRechazadoException e) {
            this.estado = ESTADO_RECHAZADO;
            throw e;
        }
    }

    public void reembolsar() throws DatosInvalidosException {
        if (!ESTADO_APROBADO.equals(this.estado)) {
            throw new DatosInvalidosException("Solo se puede reembolsar un pago aprobado.");
        }
        this.estado = ESTADO_REEMBOLSADO;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) throws DatosInvalidosException {
        if (this.id != 0) {
            throw new DatosInvalidosException("No se puede modificar el ID de un pago ya registrado.");
        }
        if (id <= 0) {
            throw new DatosInvalidosException("El ID asignado debe ser mayor a cero.");
        }
        this.id = id;
    }

    public double getMonto() {
        return monto;
    }

    public String getFechaPago() {
        return fechaPago;
    }

    public String getEstado() {
        return estado;
    }

    public EstrategiaPagoBase getEstrategiaPago() {
        return estrategiaPago;
    }

    public String getReferenciaTransaccion() {
        return referenciaTransaccion;
    }

    @Override
    public String mostrarInformacion() {
        return String.format("[Pago ID: %d] Ref: %s | Monto: $%.2f | Medio: %s | Estado: %s | Fecha: %s",
                id, referenciaTransaccion, monto, estrategiaPago.getNombreMetodo(), estado, fechaPago);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}