package service;

import java.sql.SQLException;
import java.util.List;
import dao.DAOFactory;
import dao.InventarioDAO;
import dao.OrdenCompraDAO;
import dao.PostVentaDAO;
import dao.ProductoDAO;
import database.ConexionBD;
import exceptions.DatosInvalidosException;
import exceptions.OrdenNoEncontradaException;
import exceptions.PermisoDenegadoException;
import exceptions.ProductoNoEncontradoException;
import model.Calificacion;
import model.Devolucion;
import model.ItemCarrito;
import model.MovimientoInventario;
import model.OrdenCompra;
import model.Producto;
import model.Reclamo;
import model.Usuario;

public class PostVentaService {

    private PostVentaDAO postVentaDAO;
    private OrdenCompraDAO ordenCompraDAO;
    private ProductoDAO productoDAO;
    private InventarioDAO inventarioDAO;

    public PostVentaService() {
        DAOFactory factory = DAOFactory.getDAOFactory();
        this.postVentaDAO = factory.getPostVentaDAO();
        this.ordenCompraDAO = factory.getOrdenCompraDAO();
        this.productoDAO = factory.getProductoDAO();
        this.inventarioDAO = factory.getInventarioDAO();
    }

    public Devolucion solicitarDevolucion(Usuario solicitante, int ordenId, String codigoProducto,
                                          int cantidad, String motivo)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException,
                   OrdenNoEncontradaException, ProductoNoEncontradoException {
        ControlPermisos.validarSesionActiva(solicitante);
        OrdenCompra orden = ordenCompraDAO.buscarPorId(ordenId);
        if (orden == null) {
            throw new OrdenNoEncontradaException("No se encontró la orden de compra con ID: " + ordenId);
        }
        ControlPermisos.exigirPropietarioOStaffVentas(solicitante, orden.getCliente().getId());

        if (OrdenCompra.ESTADO_PENDIENTE_PAGO.equals(orden.getEstado())
                || OrdenCompra.ESTADO_CANCELADA.equals(orden.getEstado())) {
            throw new DatosInvalidosException(
                    "Solo se pueden solicitar devoluciones de órdenes confirmadas o entregadas.");
        }

        if (codigoProducto == null || codigoProducto.trim().isEmpty()) {
            throw new DatosInvalidosException("Debe indicar el código del producto a devolver.");
        }

        ItemCarrito itemEncontrado = null;
        for (ItemCarrito item : orden.getItems()) {
            if (item.getProducto().getCodigo().equalsIgnoreCase(codigoProducto.trim())) {
                itemEncontrado = item;
                break;
            }
        }
        if (itemEncontrado == null) {
            throw new ProductoNoEncontradoException(
                    "El producto con código " + codigoProducto + " no pertenece a la orden #" + ordenId);
        }
        if (cantidad <= 0 || cantidad > itemEncontrado.getCantidad()) {
            throw new DatosInvalidosException(
                    "La cantidad a devolver debe estar entre 1 y " + itemEncontrado.getCantidad() + ".");
        }

        double montoReembolso = itemEncontrado.getPrecioUnitario() * cantidad;
        Devolucion devolucion = new Devolucion(
                0,
                orden,
                itemEncontrado.getProducto(),
                cantidad,
                motivo,
                Devolucion.ESTADO_SOLICITADA,
                null,
                montoReembolso
        );
        postVentaDAO.guardarDevolucion(devolucion);
        return devolucion;
    }

    public Devolucion procesarDevolucion(Usuario solicitante, int devolucionId, String nuevoEstado)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionVentas(solicitante);
        Devolucion devolucion = postVentaDAO.buscarDevolucionPorId(devolucionId);
        if (devolucion == null) {
            throw new DatosInvalidosException("No se encontró la devolución con ID: " + devolucionId);
        }
        if (Devolucion.ESTADO_COMPLETADA.equals(devolucion.getEstado())
                || Devolucion.ESTADO_RECHAZADA.equals(devolucion.getEstado())) {
            throw new DatosInvalidosException(
                    "La devolución ya se encuentra cerrada con estado: " + devolucion.getEstado());
        }

        devolucion.setEstado(nuevoEstado);

        ConexionBD bd = ConexionBD.getInstancia();
        try {
            bd.iniciarTransaccion();
            postVentaDAO.actualizarDevolucion(devolucion);

            if (Devolucion.ESTADO_COMPLETADA.equals(nuevoEstado)) {
                Producto prod = productoDAO.buscarPorId(devolucion.getProducto().getId());
                if (prod != null) {
                    int stockAnterior = prod.getStock();
                    int stockNuevo = stockAnterior + devolucion.getCantidad();
                    prod.setStock(stockNuevo);
                    productoDAO.actualizarStockYEstado(prod.getId(), prod.getStock(), prod.getEstado());

                    MovimientoInventario mov = new MovimientoInventario(
                            prod,
                            MovimientoInventario.TIPO_INGRESO,
                            devolucion.getCantidad(),
                            stockAnterior,
                            stockNuevo,
                            "Reingreso por devolución completada #" + devolucion.getId()
                    );
                    inventarioDAO.guardar(mov);
                }
            }

            bd.confirmarTransaccion();
            return devolucion;
        } catch (SQLException e) {
            bd.revertirTransaccion();
            throw e;
        } catch (DatosInvalidosException e) {
            bd.revertirTransaccion();
            throw e;
        }
    }

    public List<Devolucion> listarDevoluciones(Usuario solicitante)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.validarSesionActiva(solicitante);
        if (ControlPermisos.esAdministrador(solicitante) || ControlPermisos.esOperadorVentas(solicitante)) {
            return postVentaDAO.listarDevoluciones();
        }
        return postVentaDAO.listarDevolucionesPorUsuario(solicitante.getId());
    }

    public Reclamo registrarReclamo(Usuario usuario, Integer ordenIdOpcional, String asunto, String descripcion)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, OrdenNoEncontradaException {
        ControlPermisos.validarSesionActiva(usuario);
        OrdenCompra orden = null;
        if (ordenIdOpcional != null && ordenIdOpcional.intValue() > 0) {
            orden = ordenCompraDAO.buscarPorId(ordenIdOpcional.intValue());
            if (orden == null) {
                throw new OrdenNoEncontradaException("No se encontró la orden con ID: " + ordenIdOpcional);
            }
            ControlPermisos.exigirPropietarioOStaffVentas(usuario, orden.getCliente().getId());
        }

        Reclamo reclamo = new Reclamo(usuario, orden, asunto, descripcion);
        postVentaDAO.guardarReclamo(reclamo);
        return reclamo;
    }

    public Reclamo responderReclamo(Usuario solicitante, int reclamoId, String respuesta)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionVentas(solicitante);
        Reclamo reclamo = postVentaDAO.buscarReclamoPorId(reclamoId);
        if (reclamo == null) {
            throw new DatosInvalidosException("No se encontró el reclamo con ID: " + reclamoId);
        }
        reclamo.responder(respuesta);
        postVentaDAO.actualizarReclamo(reclamo);
        return reclamo;
    }

    public Reclamo cambiarEstadoReclamo(Usuario solicitante, int reclamoId, String nuevoEstado)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionVentas(solicitante);
        Reclamo reclamo = postVentaDAO.buscarReclamoPorId(reclamoId);
        if (reclamo == null) {
            throw new DatosInvalidosException("No se encontró el reclamo con ID: " + reclamoId);
        }
        reclamo.setEstado(nuevoEstado);
        postVentaDAO.actualizarReclamo(reclamo);
        return reclamo;
    }

    public List<Reclamo> listarReclamos(Usuario solicitante)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.validarSesionActiva(solicitante);
        if (ControlPermisos.esAdministrador(solicitante) || ControlPermisos.esOperadorVentas(solicitante)) {
            return postVentaDAO.listarReclamos();
        }
        return postVentaDAO.listarReclamosPorUsuario(solicitante.getId());
    }

    public Calificacion calificarProducto(Usuario cliente, String codigoProducto, int puntuacion, String comentario)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, ProductoNoEncontradoException {
        ControlPermisos.validarSesionActiva(cliente);
        if (codigoProducto == null || codigoProducto.trim().isEmpty()) {
            throw new DatosInvalidosException("Debe ingresar el código del producto a calificar.");
        }

        Producto producto = productoDAO.buscarPorCodigo(codigoProducto.trim());
        if (producto == null) {
            throw new ProductoNoEncontradoException("No se encontró el producto con código: " + codigoProducto);
        }
        if (!clienteComproProducto(cliente.getId(), producto.getId())) {
            throw new DatosInvalidosException(
                    "Solo puede calificar productos adquiridos en una orden confirmada.");
        }

        Calificacion calificacion = new Calificacion(cliente, producto, puntuacion, comentario);
        postVentaDAO.guardarCalificacion(calificacion);
        return calificacion;
    }

    public List<Calificacion> listarCalificacionesPorProducto(String codigoProducto)
            throws SQLException, DatosInvalidosException, ProductoNoEncontradoException {
        if (codigoProducto == null || codigoProducto.trim().isEmpty()) {
            throw new DatosInvalidosException("Debe ingresar el código del producto.");
        }
        Producto producto = productoDAO.buscarPorCodigo(codigoProducto.trim());
        if (producto == null) {
            throw new ProductoNoEncontradoException("No se encontró el producto con código: " + codigoProducto);
        }
        return postVentaDAO.listarCalificacionesPorProducto(producto.getId());
    }

    public double calcularPromedioCalificacion(String codigoProducto)
            throws SQLException, DatosInvalidosException, ProductoNoEncontradoException {
        List<Calificacion> calificaciones = listarCalificacionesPorProducto(codigoProducto);
        if (calificaciones.isEmpty()) {
            return 0.0;
        }
        int suma = 0;
        for (Calificacion c : calificaciones) {
            suma += c.getPuntuacion();
        }
        return (double) suma / calificaciones.size();
    }

    private boolean clienteComproProducto(int usuarioId, int productoId)
            throws SQLException, DatosInvalidosException {
        List<OrdenCompra> ordenes = ordenCompraDAO.listarPorUsuario(usuarioId);
        for (OrdenCompra orden : ordenes) {
            if (!OrdenCompra.ESTADO_CANCELADA.equals(orden.getEstado())
                    && !OrdenCompra.ESTADO_PENDIENTE_PAGO.equals(orden.getEstado())) {
                for (ItemCarrito item : orden.getItems()) {
                    if (item.getProducto().getId() == productoId) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}