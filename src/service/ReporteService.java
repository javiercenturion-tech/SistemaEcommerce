package service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import dao.DAOFactory;
import dao.OrdenCompraDAO;
import dao.PagoDAO;
import dao.PostVentaDAO;
import dao.ProductoDAO;
import exceptions.DatosInvalidosException;
import exceptions.PermisoDenegadoException;
import model.Calificacion;
import model.Devolucion;
import model.ItemCarrito;
import model.OrdenCompra;
import model.Pago;
import model.Producto;
import model.Reclamo;
import model.Usuario;

public class ReporteService {

    private OrdenCompraDAO ordenCompraDAO;
    private PagoDAO pagoDAO;
    private ProductoDAO productoDAO;
    private PostVentaDAO postVentaDAO;

    public ReporteService() {
        DAOFactory factory = DAOFactory.getDAOFactory();
        this.ordenCompraDAO = factory.getOrdenCompraDAO();
        this.pagoDAO = factory.getPagoDAO();
        this.productoDAO = factory.getProductoDAO();
        this.postVentaDAO = factory.getPostVentaDAO();
    }

    public String generarReporteVentasGeneral(Usuario solicitante)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionVentas(solicitante);
        List<OrdenCompra> ordenes = ordenCompraDAO.listarTodos();

        int ordenesConfirmadas = 0;
        int ordenesCanceladas = 0;
        double facturacionTotal = 0.0;
        double recaudacionEnvios = 0.0;
        Map<String, Integer> conteoPorEstado = new HashMap<>();

        for (OrdenCompra orden : ordenes) {
            String estado = orden.getEstado();
            if (conteoPorEstado.containsKey(estado)) {
                conteoPorEstado.put(estado, conteoPorEstado.get(estado) + 1);
            } else {
                conteoPorEstado.put(estado, 1);
            }

            if (OrdenCompra.ESTADO_CANCELADA.equals(estado)) {
                ordenesCanceladas++;
            } else if (!OrdenCompra.ESTADO_PENDIENTE_PAGO.equals(estado)) {
                ordenesConfirmadas++;
                facturacionTotal += orden.getTotal();
                recaudacionEnvios += orden.getEnvio().getCostoEnvio();
            }
        }

        double ticketPromedio = (ordenesConfirmadas > 0) ? (facturacionTotal / ordenesConfirmadas) : 0.0;

        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORTE GENERAL DE VENTAS ===\n");
        sb.append("Total de órdenes registradas: ").append(ordenes.size()).append("\n");
        sb.append("Órdenes confirmadas/activas:  ").append(ordenesConfirmadas).append("\n");
        sb.append("Órdenes canceladas:           ").append(ordenesCanceladas).append("\n");
        sb.append(String.format("Facturación total acumulada:  $%.2f%n", facturacionTotal));
        sb.append(String.format("Total correspondiente a envío:$%.2f%n", recaudacionEnvios));
        sb.append(String.format("Ticket promedio por compra:   $%.2f%n", ticketPromedio));
        sb.append("--- Desglose por Estado ---\n");
        if (conteoPorEstado.isEmpty()) {
            sb.append("(Sin órdenes registradas)\n");
        } else {
            for (Map.Entry<String, Integer> entry : conteoPorEstado.entrySet()) {
                sb.append(" - ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            }
        }
        return sb.toString();
    }

    public String generarReporteVentasPorMetodoPago(Usuario solicitante)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionVentas(solicitante);
        List<Pago> pagos = pagoDAO.listarTodos();

        Map<String, Integer> cantidadPorMetodo = new HashMap<>();
        Map<String, Double> montoPorMetodo = new HashMap<>();
        int pagosAprobados = 0;
        int pagosReembolsados = 0;
        int pagosRechazados = 0;

        for (Pago pago : pagos) {
            if (Pago.ESTADO_APROBADO.equals(pago.getEstado())) {
                pagosAprobados++;
                String metodo = pago.getEstrategiaPago().getNombreMetodo();
                int cantActual = cantidadPorMetodo.containsKey(metodo) ? cantidadPorMetodo.get(metodo) : 0;
                double montoActual = montoPorMetodo.containsKey(metodo) ? montoPorMetodo.get(metodo) : 0.0;

                cantidadPorMetodo.put(metodo, cantActual + 1);
                montoPorMetodo.put(metodo, montoActual + pago.getMonto());
            } else if (Pago.ESTADO_REEMBOLSADO.equals(pago.getEstado())) {
                pagosReembolsados++;
            } else if (Pago.ESTADO_RECHAZADO.equals(pago.getEstado())) {
                pagosRechazados++;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORTE DE PAGOS POR MEDIO DE PAGO ===\n");
        sb.append("Pagos aprobados:    ").append(pagosAprobados).append("\n");
        sb.append("Pagos reembolsados: ").append(pagosReembolsados).append("\n");
        sb.append("Pagos rechazados:   ").append(pagosRechazados).append("\n");
        sb.append("--- Recaudación Aprobada por Estrategia ---\n");
        if (cantidadPorMetodo.isEmpty()) {
            sb.append("(No hay pagos aprobados registrados)\n");
        } else {
            for (Map.Entry<String, Integer> entry : cantidadPorMetodo.entrySet()) {
                String metodo = entry.getKey();
                int cantidad = entry.getValue();
                double monto = montoPorMetodo.get(metodo);
                sb.append(String.format(" - %s: %d operación(es) | Total: $%.2f%n", metodo, cantidad, monto));
            }
        }
        return sb.toString();
    }

    public String generarReporteProductosMasVendidos(Usuario solicitante, int limiteTop)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionVentas(solicitante);
        if (limiteTop <= 0) {
            throw new DatosInvalidosException("El límite del ranking debe ser mayor a cero.");
        }

        List<OrdenCompra> ordenes = ordenCompraDAO.listarTodos();
        Map<String, Integer> unidadesPorCodigo = new HashMap<>();
        Map<String, Double> ingresosPorCodigo = new HashMap<>();
        Map<String, String> nombresPorCodigo = new HashMap<>();

        for (OrdenCompra orden : ordenes) {
            if (!OrdenCompra.ESTADO_CANCELADA.equals(orden.getEstado())
                    && !OrdenCompra.ESTADO_PENDIENTE_PAGO.equals(orden.getEstado())) {
                for (ItemCarrito item : orden.getItems()) {
                    String codigo = item.getProducto().getCodigo();
                    nombresPorCodigo.put(codigo, item.getProducto().getNombre());

                    int unidadesActuales = unidadesPorCodigo.containsKey(codigo)
                            ? unidadesPorCodigo.get(codigo) : 0;
                    double ingresoActual = ingresosPorCodigo.containsKey(codigo)
                            ? ingresosPorCodigo.get(codigo) : 0.0;

                    unidadesPorCodigo.put(codigo, unidadesActuales + item.getCantidad());
                    ingresosPorCodigo.put(codigo, ingresoActual + item.getSubtotal());
                }
            }
        }

        List<String> codigosOrdenados = new ArrayList<>(unidadesPorCodigo.keySet());
        for (int i = 0; i < codigosOrdenados.size() - 1; i++) {
            for (int j = i + 1; j < codigosOrdenados.size(); j++) {
                String codI = codigosOrdenados.get(i);
                String codJ = codigosOrdenados.get(j);
                if (unidadesPorCodigo.get(codJ) > unidadesPorCodigo.get(codI)) {
                    codigosOrdenados.set(i, codJ);
                    codigosOrdenados.set(j, codI);
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== RANKING DE PRODUCTOS MÁS VENDIDOS (TOP ").append(limiteTop).append(") ===\n");
        if (codigosOrdenados.isEmpty()) {
            sb.append("(Todavía no se registran ventas confirmadas)\n");
        } else {
            int tope = Math.min(limiteTop, codigosOrdenados.size());
            for (int i = 0; i < tope; i++) {
                String cod = codigosOrdenados.get(i);
                sb.append(String.format("%d) [%s] %s | Unidades: %d | Ingresos: $%.2f%n",
                        (i + 1), cod, nombresPorCodigo.get(cod),
                        unidadesPorCodigo.get(cod), ingresosPorCodigo.get(cod)));
            }
        }
        return sb.toString();
    }

    public String generarReporteEstadoInventario(Usuario solicitante, int umbralStockBajo)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.validarSesionActiva(solicitante);
        if (!ControlPermisos.esAdministrador(solicitante)
                && !ControlPermisos.esResponsableLogistica(solicitante)
                && !ControlPermisos.esOperadorVentas(solicitante)) {
            throw new PermisoDenegadoException("No tiene permisos para consultar reportes de inventario.");
        }
        if (umbralStockBajo < 0) {
            throw new DatosInvalidosException("El umbral de stock bajo no puede ser negativo.");
        }

        List<Producto> productos = productoDAO.listarTodos();
        int unidadesTotales = 0;
        double valorizacionTotal = 0.0;
        Map<String, Integer> conteoPorTipo = new HashMap<>();
        List<Producto> criticos = new ArrayList<>();

        for (Producto p : productos) {
            unidadesTotales += p.getStock();
            valorizacionTotal += p.getStock() * p.calcularPrecioFinal();

            String tipo = p.getTipoProducto();
            int actual = conteoPorTipo.containsKey(tipo) ? conteoPorTipo.get(tipo) : 0;
            conteoPorTipo.put(tipo, actual + 1);

            if (p.getStock() <= umbralStockBajo) {
                criticos.add(p);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORTE DE ESTADO DE INVENTARIO ===\n");
        sb.append("Productos registrados en catálogo: ").append(productos.size()).append("\n");
        sb.append("Unidades totales disponibles:      ").append(unidadesTotales).append("\n");
        sb.append(String.format("Valorización estimada de stock:    $%.2f%n", valorizacionTotal));
        sb.append("--- Distribución por Tipo de Producto ---\n");
        for (Map.Entry<String, Integer> entry : conteoPorTipo.entrySet()) {
            sb.append(" - ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        sb.append("--- Alertas de Stock Bajo (<= ").append(umbralStockBajo).append(" unidades) ---\n");
        if (criticos.isEmpty()) {
            sb.append("(No hay productos con stock crítico)\n");
        } else {
            for (Producto critico : criticos) {
                sb.append(String.format(" - [%s] %s | Stock: %d | Estado: %s%n",
                        critico.getCodigo(), critico.getNombre(), critico.getStock(), critico.getEstado()));
            }
        }
        return sb.toString();
    }

    public String generarReportePostVentaYCalificaciones(Usuario solicitante)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionVentas(solicitante);
        List<Devolucion> devoluciones = postVentaDAO.listarDevoluciones();
        List<Reclamo> reclamos = postVentaDAO.listarReclamos();
        List<Calificacion> calificaciones = postVentaDAO.listarTodasCalificaciones();

        double totalReembolsado = 0.0;
        Map<String, Integer> devPorEstado = new HashMap<>();
        for (Devolucion d : devoluciones) {
            String est = d.getEstado();
            devPorEstado.put(est, devPorEstado.containsKey(est) ? devPorEstado.get(est) + 1 : 1);
            if (Devolucion.ESTADO_COMPLETADA.equals(est) || Devolucion.ESTADO_APROBADA.equals(est)) {
                totalReembolsado += d.getMontoReembolso();
            }
        }

        Map<String, Integer> recPorEstado = new HashMap<>();
        for (Reclamo r : reclamos) {
            String est = r.getEstado();
            recPorEstado.put(est, recPorEstado.containsKey(est) ? recPorEstado.get(est) + 1 : 1);
        }

        Map<String, Integer> sumaPuntosProd = new HashMap<>();
        Map<String, Integer> cantPuntosProd = new HashMap<>();
        for (Calificacion c : calificaciones) {
            String clave = "[" + c.getProducto().getCodigo() + "] " + c.getProducto().getNombre();
            int sumaActual = sumaPuntosProd.containsKey(clave) ? sumaPuntosProd.get(clave) : 0;
            int cantActual = cantPuntosProd.containsKey(clave) ? cantPuntosProd.get(clave) : 0;
            sumaPuntosProd.put(clave, sumaActual + c.getPuntuacion());
            cantPuntosProd.put(clave, cantActual + 1);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORTE DE POST-VENTA Y CALIFICACIONES ===\n");
        sb.append("Total devoluciones registradas: ").append(devoluciones.size()).append("\n");
        sb.append(String.format("Monto aprobado/completado dev.: $%.2f%n", totalReembolsado));
        for (Map.Entry<String, Integer> entry : devPorEstado.entrySet()) {
            sb.append("   * Devoluciones ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }

        sb.append("Total reclamos registrados:     ").append(reclamos.size()).append("\n");
        for (Map.Entry<String, Integer> entry : recPorEstado.entrySet()) {
            sb.append("   * Reclamos ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }

        sb.append("--- Promedio de Calificaciones por Producto ---\n");
        if (cantPuntosProd.isEmpty()) {
            sb.append("(Sin calificaciones registradas)\n");
        } else {
            for (Map.Entry<String, Integer> entry : cantPuntosProd.entrySet()) {
                String prod = entry.getKey();
                int cantidad = entry.getValue();
                double promedio = (double) sumaPuntosProd.get(prod) / cantidad;
                sb.append(String.format(" - %s: %.2f / 5.00 (%d reseña/s)%n", prod, promedio, cantidad));
            }
        }
        return sb.toString();
    }
}