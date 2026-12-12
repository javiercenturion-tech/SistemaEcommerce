package service;

import java.sql.SQLException;
import java.util.List;
import dao.CarritoDAO;
import dao.DAOFactory;
import dao.EnvioDAO;
import dao.InventarioDAO;
import dao.OrdenCompraDAO;
import dao.PagoDAO;
import dao.ProductoDAO;
import database.ConexionBD;
import exceptions.CarritoVacioException;
import exceptions.DatosInvalidosException;
import exceptions.EnvioNoEncontradoException;
import exceptions.OrdenNoEncontradaException;
import exceptions.PagoRechazadoException;
import exceptions.PermisoDenegadoException;
import exceptions.ProductoNoEncontradoException;
import exceptions.StockInsuficienteException;
import model.CarritoCompras;
import model.Envio;
import model.EstrategiaPagoBase;
import model.ItemCarrito;
import model.MovimientoInventario;
import model.OrdenCompra;
import model.Pago;
import model.Producto;
import model.Usuario;

public class CompraService {

    private ProductoDAO productoDAO;
    private InventarioDAO inventarioDAO;
    private CarritoDAO carritoDAO;
    private EnvioDAO envioDAO;
    private PagoDAO pagoDAO;
    private OrdenCompraDAO ordenCompraDAO;

    public CompraService() {
        DAOFactory factory = DAOFactory.getDAOFactory();
        this.productoDAO = factory.getProductoDAO();
        this.inventarioDAO = factory.getInventarioDAO();
        this.carritoDAO = factory.getCarritoDAO();
        this.envioDAO = factory.getEnvioDAO();
        this.pagoDAO = factory.getPagoDAO();
        this.ordenCompraDAO = factory.getOrdenCompraDAO();
    }

    public CarritoCompras obtenerCarrito(Usuario cliente)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.validarSesionActiva(cliente);
        return carritoDAO.cargarCarritoPorUsuario(cliente);
    }

    public CarritoCompras agregarAlCarrito(Usuario cliente, String codigoProducto, int cantidad)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException,
                   ProductoNoEncontradoException, StockInsuficienteException {
        ControlPermisos.validarSesionActiva(cliente);
        if (codigoProducto == null || codigoProducto.trim().isEmpty()) {
            throw new DatosInvalidosException("El código del producto no puede estar vacío.");
        }

        Producto producto = productoDAO.buscarPorCodigo(codigoProducto.trim());
        if (producto == null) {
            throw new ProductoNoEncontradoException("No se encontró el producto con código: " + codigoProducto);
        }
        if (!producto.getCategoria().isActiva()) {
            throw new DatosInvalidosException("El producto pertenece a una categoría actualmente inactiva.");
        }

        CarritoCompras carrito = carritoDAO.cargarCarritoPorUsuario(cliente);
        carrito.agregarProducto(producto, cantidad);
        carritoDAO.sincronizarCarrito(carrito);
        return carrito;
    }

    public CarritoCompras modificarCantidadCarrito(Usuario cliente, String codigoProducto, int nuevaCantidad)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException,
                   ProductoNoEncontradoException, StockInsuficienteException {
        ControlPermisos.validarSesionActiva(cliente);
        CarritoCompras carrito = carritoDAO.cargarCarritoPorUsuario(cliente);
        carrito.modificarCantidad(codigoProducto, nuevaCantidad);
        carritoDAO.sincronizarCarrito(carrito);
        return carrito;
    }

    public CarritoCompras eliminarDelCarrito(Usuario cliente, String codigoProducto)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, ProductoNoEncontradoException {
        ControlPermisos.validarSesionActiva(cliente);
        CarritoCompras carrito = carritoDAO.cargarCarritoPorUsuario(cliente);
        carrito.eliminarProducto(codigoProducto);
        carritoDAO.sincronizarCarrito(carrito);
        return carrito;
    }

    public void vaciarCarrito(Usuario cliente) throws SQLException, PermisoDenegadoException {
        ControlPermisos.validarSesionActiva(cliente);
        carritoDAO.vaciarCarrito(cliente.getId());
    }

    public OrdenCompra confirmarCompra(Usuario cliente, String tipoEnvio, String direccionDestino,
                                       EstrategiaPagoBase estrategiaPago)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException,
                   CarritoVacioException, StockInsuficienteException,
                   PagoRechazadoException, ProductoNoEncontradoException {
        ControlPermisos.validarSesionActiva(cliente);
        if (estrategiaPago == null) {
            throw new DatosInvalidosException("Debe seleccionar una estrategia de pago.");
        }

        CarritoCompras carrito = carritoDAO.cargarCarritoPorUsuario(cliente);
        carrito.validarNoVacio();

        double pesoTotal = 0.0;
        for (ItemCarrito item : carrito.getItems()) {
            Producto prodActual = productoDAO.buscarPorId(item.getProducto().getId());
            if (prodActual == null) {
                throw new ProductoNoEncontradoException(
                        "El producto " + item.getProducto().getCodigo() + " ya no existe en el catálogo.");
            }
            if (!prodActual.validarDisponibilidad(item.getCantidad())) {
                throw new StockInsuficienteException("Stock insuficiente para "
                        + prodActual.getNombre() + " (disponible: " + prodActual.getStock() + ").");
            }
            pesoTotal += prodActual.getPeso() * item.getCantidad();
        }

        Envio envio = new Envio(tipoEnvio, direccionDestino, pesoTotal);
        OrdenCompra orden = new OrdenCompra(cliente, carrito, envio);
        Pago pago = new Pago(orden.getTotal(), estrategiaPago);

        pago.ejecutarPago();
        orden.asociarPago(pago);

        ConexionBD bd = ConexionBD.getInstancia();
        try {
            bd.iniciarTransaccion();
            ordenCompraDAO.guardar(orden);

            for (ItemCarrito item : orden.getItems()) {
                Producto prod = productoDAO.buscarPorId(item.getProducto().getId());
                int stockAnterior = prod.getStock();
                int stockNuevo = stockAnterior - item.getCantidad();
                prod.setStock(stockNuevo);
                productoDAO.actualizarStockYEstado(prod.getId(), prod.getStock(), prod.getEstado());

                MovimientoInventario mov = new MovimientoInventario(
                        prod,
                        MovimientoInventario.TIPO_EGRESO,
                        item.getCantidad(),
                        stockAnterior,
                        stockNuevo,
                        "Venta confirmada - Orden #" + orden.getId()
                );
                inventarioDAO.guardar(mov);
            }

            carritoDAO.vaciarCarrito(cliente.getId());
            bd.confirmarTransaccion();
            return orden;
        } catch (SQLException e) {
            bd.revertirTransaccion();
            throw e;
        } catch (DatosInvalidosException e) {
            bd.revertirTransaccion();
            throw e;
        }
    }

    public OrdenCompra buscarOrdenPorId(Usuario solicitante, int ordenId)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, OrdenNoEncontradaException {
        ControlPermisos.validarSesionActiva(solicitante);
        OrdenCompra orden = ordenCompraDAO.buscarPorId(ordenId);
        if (orden == null) {
            throw new OrdenNoEncontradaException("No se encontró la orden de compra con ID: " + ordenId);
        }
        if (!ControlPermisos.esResponsableLogistica(solicitante)) {
            ControlPermisos.exigirPropietarioOStaffVentas(solicitante, orden.getCliente().getId());
        }
        return orden;
    }

    public List<OrdenCompra> listarOrdenesPorCliente(Usuario solicitante, int clienteId)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirPropietarioOStaffVentas(solicitante, clienteId);
        return ordenCompraDAO.listarPorUsuario(clienteId);
    }

    public List<OrdenCompra> listarTodasOrdenes(Usuario solicitante)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionVentas(solicitante);
        return ordenCompraDAO.listarTodos();
    }

    public List<OrdenCompra> listarOrdenesPorEstado(Usuario solicitante, String estado)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionVentas(solicitante);
        if (!OrdenCompra.esEstadoValido(estado)) {
            throw new DatosInvalidosException("El estado de orden indicado no es válido.");
        }
        return ordenCompraDAO.listarPorEstado(estado);
    }

    public OrdenCompra actualizarEstadoOrden(Usuario solicitante, int ordenId, String nuevoEstado)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, OrdenNoEncontradaException {
        ControlPermisos.exigirGestionVentas(solicitante);
        if (OrdenCompra.ESTADO_CANCELADA.equals(nuevoEstado)) {
            return cancelarOrden(solicitante, ordenId);
        }

        OrdenCompra orden = buscarOrdenPorId(solicitante, ordenId);
        orden.setEstado(nuevoEstado);
        ordenCompraDAO.actualizar(orden);
        return orden;
    }

    public OrdenCompra cancelarOrden(Usuario solicitante, int ordenId)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, OrdenNoEncontradaException {
        OrdenCompra orden = buscarOrdenPorId(solicitante, ordenId);
        ControlPermisos.exigirPropietarioOStaffVentas(solicitante, orden.getCliente().getId());

        boolean reponerStock = !OrdenCompra.ESTADO_PENDIENTE_PAGO.equals(orden.getEstado())
                && !OrdenCompra.ESTADO_CANCELADA.equals(orden.getEstado());

        orden.cancelar();
        if (orden.getPago() != null && Pago.ESTADO_APROBADO.equals(orden.getPago().getEstado())) {
            orden.getPago().reembolsar();
        }

        ConexionBD bd = ConexionBD.getInstancia();
        try {
            bd.iniciarTransaccion();
            ordenCompraDAO.actualizar(orden);
            envioDAO.actualizar(orden.getEnvio());

            if (orden.getPago() != null) {
                pagoDAO.actualizar(orden.getPago());
            }

            if (reponerStock) {
                for (ItemCarrito item : orden.getItems()) {
                    Producto prod = productoDAO.buscarPorId(item.getProducto().getId());
                    if (prod != null) {
                        int stockAnterior = prod.getStock();
                        int stockNuevo = stockAnterior + item.getCantidad();
                        prod.setStock(stockNuevo);
                        productoDAO.actualizarStockYEstado(prod.getId(), prod.getStock(), prod.getEstado());

                        MovimientoInventario mov = new MovimientoInventario(
                                prod,
                                MovimientoInventario.TIPO_INGRESO,
                                item.getCantidad(),
                                stockAnterior,
                                stockNuevo,
                                "Reposición por cancelación de Orden #" + orden.getId()
                        );
                        inventarioDAO.guardar(mov);
                    }
                }
            }

            bd.confirmarTransaccion();
            return orden;
        } catch (SQLException e) {
            bd.revertirTransaccion();
            throw e;
        } catch (DatosInvalidosException e) {
            bd.revertirTransaccion();
            throw e;
        }
    }

    public Envio buscarEnvioPorCodigo(Usuario solicitante, String codigoSeguimiento)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, EnvioNoEncontradoException {
        ControlPermisos.validarSesionActiva(solicitante);
        if (codigoSeguimiento == null || codigoSeguimiento.trim().isEmpty()) {
            throw new DatosInvalidosException("El código de seguimiento no puede estar vacío.");
        }

        Envio envio = envioDAO.buscarPorCodigoSeguimiento(codigoSeguimiento.trim());
        if (envio == null) {
            throw new EnvioNoEncontradoException(
                    "No se encontró ningún envío con el código de seguimiento: " + codigoSeguimiento);
        }

        if (ControlPermisos.esCliente(solicitante)) {
            OrdenCompra orden = ordenCompraDAO.buscarPorEnvioId(envio.getId());
            if (orden != null && orden.getCliente().getId() != solicitante.getId()) {
                throw new PermisoDenegadoException("No tiene permisos para consultar el envío de otro cliente.");
            }
        }
        return envio;
    }

    public List<Envio> listarTodosEnvios(Usuario solicitante)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionInventarioYLogistica(solicitante);
        return envioDAO.listarTodos();
    }

    public Envio actualizarEstadoEnvio(Usuario solicitante, int envioId, String nuevoEstado)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, EnvioNoEncontradoException {
        ControlPermisos.exigirGestionInventarioYLogistica(solicitante);
        Envio envio = envioDAO.buscarPorId(envioId);
        if (envio == null) {
            throw new EnvioNoEncontradoException("No se encontró el envío con ID: " + envioId);
        }

        envio.setEstado(nuevoEstado);
        OrdenCompra ordenAsociada = ordenCompraDAO.buscarPorEnvioId(envio.getId());
        if (ordenAsociada != null && !OrdenCompra.ESTADO_CANCELADA.equals(ordenAsociada.getEstado())) {
            if (Envio.ESTADO_EN_PREPARACION.equals(nuevoEstado)) {
                ordenAsociada.setEstado(OrdenCompra.ESTADO_EN_PREPARACION);
            } else if (Envio.ESTADO_DESPACHADO.equals(nuevoEstado)) {
                ordenAsociada.setEstado(OrdenCompra.ESTADO_ENVIADA);
            } else if (Envio.ESTADO_ENTREGADO.equals(nuevoEstado)) {
                ordenAsociada.setEstado(OrdenCompra.ESTADO_ENTREGADA);
            }
        }

        ConexionBD bd = ConexionBD.getInstancia();
        try {
            bd.iniciarTransaccion();
            envioDAO.actualizar(envio);
            if (ordenAsociada != null) {
                ordenCompraDAO.actualizar(ordenAsociada);
            }
            bd.confirmarTransaccion();
            return envio;
        } catch (SQLException e) {
            bd.revertirTransaccion();
            throw e;
        }
    }

    public List<Pago> listarPagos(Usuario solicitante)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionVentas(solicitante);
        return pagoDAO.listarTodos();
    }

    public Pago buscarPagoPorReferencia(Usuario solicitante, String referencia)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionVentas(solicitante);
        if (referencia == null || referencia.trim().isEmpty()) {
            throw new DatosInvalidosException("Debe ingresar una referencia de pago.");
        }
        Pago pago = pagoDAO.buscarPorReferencia(referencia.trim());
        if (pago == null) {
            throw new DatosInvalidosException("No se encontró ningún pago con la referencia: " + referencia);
        }
        return pago;
    }
}