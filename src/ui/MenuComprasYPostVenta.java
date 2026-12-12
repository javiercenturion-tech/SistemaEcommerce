package ui;

import java.sql.SQLException;
import java.util.List;
import exceptions.CarritoVacioException;
import exceptions.DatosInvalidosException;
import exceptions.EnvioNoEncontradoException;
import exceptions.OrdenNoEncontradaException;
import exceptions.PagoRechazadoException;
import exceptions.PermisoDenegadoException;
import exceptions.ProductoNoEncontradoException;
import exceptions.StockInsuficienteException;
import model.Calificacion;
import model.CarritoCompras;
import model.Devolucion;
import model.Envio;
import model.EstrategiaPagoBase;
import model.ItemCarrito;
import model.OrdenCompra;
import model.Pago;
import model.PagoBilleteraVirtual;
import model.PagoEfectivo;
import model.PagoTarjetaCredito;
import model.PagoTarjetaDebito;
import model.PagoTransferenciaBancaria;
import model.Producto;
import model.Reclamo;
import model.Usuario;
import service.CatalogoService;
import service.CompraService;
import service.ControlPermisos;
import service.PostVentaService;
import service.ReporteService;

public class MenuComprasYPostVenta {

    private LecturaConsola consola;
    private CatalogoService catalogoService;
    private CompraService compraService;
    private PostVentaService postVentaService;
    private ReporteService reporteService;

    public MenuComprasYPostVenta(LecturaConsola consola, CatalogoService catalogoService,
                                 CompraService compraService, PostVentaService postVentaService,
                                 ReporteService reporteService) {
        this.consola = consola;
        this.catalogoService = catalogoService;
        this.compraService = compraService;
        this.postVentaService = postVentaService;
        this.reporteService = reporteService;
    }

    public void menuCarrito(Usuario usuarioActual) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- 6. CARRITO DE COMPRAS ---");
            System.out.println("1. Ver mi carrito actual");
            System.out.println("2. Ver catálogo disponible y agregar producto al carrito");
            System.out.println("3. Modificar cantidad de un producto en el carrito");
            System.out.println("4. Eliminar un producto del carrito");
            System.out.println("5. Vaciar carrito completo");
            System.out.println("0. Volver al menú principal");

            int opcion = consola.leerEnteroEnRango("Seleccione una opción: ", 0, 5);
            try {
                switch (opcion) {
                    case 1:
                        CarritoCompras actual = compraService.obtenerCarrito(usuarioActual);
                        System.out.println("\n" + actual.mostrarInformacion());
                        break;
                    case 2:
                        List<Producto> disponibles = catalogoService.listarProductosDisponibles();
                        if (disponibles.isEmpty()) {
                            System.out.println("(No hay productos activos con stock disponible en este momento)");
                        } else {
                            System.out.println("\nProductos disponibles:");
                            for (Producto p : disponibles) {
                                System.out.println(" " + p.mostrarInformacion());
                            }
                            String codAgregar = consola.leerTexto("Código del producto a agregar: ");
                            int cantAgregar = consola.leerEntero("Cantidad: ");
                            CarritoCompras actualizado = compraService.agregarAlCarrito(
                                    usuarioActual, codAgregar, cantAgregar);
                            System.out.println("Producto agregado.\n" + actualizado.mostrarInformacion());
                        }
                        break;
                    case 3:
                        String codMod = consola.leerTexto("Código del producto en el carrito: ");
                        int nuevaCant = consola.leerEntero("Nueva cantidad: ");
                        CarritoCompras carritoMod = compraService.modificarCantidadCarrito(
                                usuarioActual, codMod, nuevaCant);
                        System.out.println("Cantidad actualizada.\n" + carritoMod.mostrarInformacion());
                        break;
                    case 4:
                        String codElim = consola.leerTexto("Código del producto a quitar: ");
                        CarritoCompras carritoElim = compraService.eliminarDelCarrito(usuarioActual, codElim);
                        System.out.println("Producto eliminado.\n" + carritoElim.mostrarInformacion());
                        break;
                    case 5:
                        if (consola.leerConfirmacion("¿Confirma que desea vaciar todo el carrito?")) {
                            compraService.vaciarCarrito(usuarioActual);
                            System.out.println("El carrito fue vaciado.");
                        }
                        break;
                    case 0:
                        volver = true;
                        break;
                    default:
                        break;
                }
            } catch (DatosInvalidosException | PermisoDenegadoException
                    | ProductoNoEncontradoException | StockInsuficienteException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        }
    }

    public void menuConfirmarCompra(Usuario usuarioActual) {
        System.out.println("\n--- 7. CONFIRMAR COMPRA Y PROCESAR PAGO ---");
        try {
            ControlPermisos.validarSesionActiva(usuarioActual);
            CarritoCompras carrito = compraService.obtenerCarrito(usuarioActual);
            carrito.validarNoVacio();

            System.out.println(carrito.mostrarInformacion());

            double pesoTotal = 0.0;
            for (ItemCarrito item : carrito.getItems()) {
                pesoTotal += item.getProducto().getPeso() * item.getCantidad();
            }

            System.out.println("\nSeleccione modalidad de envío:");
            System.out.println("1. " + Envio.TIPO_RETIRO_SUCURSAL + " (Sin cargo)");
            System.out.println("2. " + Envio.TIPO_DOMICILIO_ESTANDAR);
            System.out.println("3. " + Envio.TIPO_DOMICILIO_EXPRESS);
            int opEnvio = consola.leerEnteroEnRango("Opción de envío: ", 1, 3);

            String tipoEnvio = Envio.TIPO_RETIRO_SUCURSAL;
            String direccion = "Sucursal Central";
            if (opEnvio == 2) {
                tipoEnvio = Envio.TIPO_DOMICILIO_ESTANDAR;
                direccion = consola.leerTexto("Dirección completa de entrega: ");
            } else if (opEnvio == 3) {
                tipoEnvio = Envio.TIPO_DOMICILIO_EXPRESS;
                direccion = consola.leerTexto("Dirección completa de entrega: ");
            }

            double costoEnvioEstimado = Envio.calcularCostoPorPeso(tipoEnvio, pesoTotal);
            double totalEstimado = carrito.calcularTotal(costoEnvioEstimado);
            System.out.printf("Peso total: %.2f kg | Costo de envío: $%.2f | TOTAL A PAGAR: $%.2f%n",
                    pesoTotal, costoEnvioEstimado, totalEstimado);

            EstrategiaPagoBase estrategia = seleccionarEstrategiaPago();
            if (!consola.leerConfirmacion("¿Desea confirmar la orden y ejecutar el pago ahora?")) {
                System.out.println("Operación cancelada por el usuario. El carrito se mantiene intacto.");
                return;
            }

            OrdenCompra orden = compraService.confirmarCompra(usuarioActual, tipoEnvio, direccion, estrategia);
            System.out.println("\n¡Compra confirmada con éxito!");
            mostrarDetalleOrden(orden);
        } catch (DatosInvalidosException | PermisoDenegadoException | CarritoVacioException
                | StockInsuficienteException | PagoRechazadoException | ProductoNoEncontradoException e) {
            System.out.println("No se pudo completar la compra: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
        }
    }

    private EstrategiaPagoBase seleccionarEstrategiaPago() throws DatosInvalidosException {
        System.out.println("\nSeleccione el medio de pago:");
        System.out.println("1. Tarjeta de Crédito");
        System.out.println("2. Tarjeta de Débito");
        System.out.println("3. Transferencia Bancaria");
        System.out.println("4. Efectivo en punto de cobro");
        System.out.println("5. Billetera Virtual");

        int op = consola.leerEnteroEnRango("Medio de pago: ", 1, 5);
        switch (op) {
            case 1:
                String titularCred = consola.leerTexto("Nombre del titular: ");
                String digitosCred = consola.leerTexto("Últimos 4 dígitos de la tarjeta: ");
                int cuotas = consola.leerEnteroEnRango("Cantidad de cuotas (1 a 12): ", 1, 12);
                return new PagoTarjetaCredito(titularCred, digitosCred, cuotas);
            case 2:
                String titularDeb = consola.leerTexto("Nombre del titular: ");
                String digitosDeb = consola.leerTexto("Últimos 4 dígitos de la tarjeta: ");
                return new PagoTarjetaDebito(titularDeb, digitosDeb);
            case 3:
                String banco = consola.leerTexto("Banco o entidad de origen: ");
                String cbu = consola.leerTexto("CBU / CVU o alias de referencia: ");
                return new PagoTransferenciaBancaria(banco, cbu);
            case 4:
                String sucursal = consola.leerTexto("Sucursal o punto de pago (ej. PagoFácil Centro): ");
                return new PagoEfectivo(sucursal);
            default:
                String proveedor = consola.leerTexto("Proveedor de billetera (ej. MercadoPago / MODO): ");
                String cuenta = consola.leerTexto("Email o alias de la cuenta: ");
                return new PagoBilleteraVirtual(proveedor, cuenta);
        }
    }

    public void menuOrdenes(Usuario usuarioActual) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- 8. GESTIÓN Y CONSULTA DE ÓRDENES DE COMPRA ---");
            System.out.println("1. Ver mis órdenes de compra");
            System.out.println("2. Ver detalle completo de una orden por ID");
            System.out.println("3. Listar todas las órdenes del sistema (Ventas / Admin)");
            System.out.println("4. Filtrar órdenes por estado (Ventas / Admin)");
            System.out.println("5. Actualizar estado de una orden (Ventas / Admin)");
            System.out.println("6. Cancelar una orden");
            System.out.println("0. Volver al menú principal");

            int opcion = consola.leerEnteroEnRango("Seleccione una opción: ", 0, 6);
            try {
                switch (opcion) {
                    case 1:
                        ControlPermisos.validarSesionActiva(usuarioActual);
                        mostrarListaOrdenes(compraService.listarOrdenesPorCliente(
                                usuarioActual, usuarioActual.getId()));
                        break;
                    case 2:
                        int idDetalle = consola.leerEntero("ID de la orden: ");
                        OrdenCompra orden = compraService.buscarOrdenPorId(usuarioActual, idDetalle);
                        mostrarDetalleOrden(orden);
                        break;
                    case 3:
                        mostrarListaOrdenes(compraService.listarTodasOrdenes(usuarioActual));
                        break;
                    case 4:
                        String estadoFiltro = elegirEstadoOrden();
                        mostrarListaOrdenes(compraService.listarOrdenesPorEstado(usuarioActual, estadoFiltro));
                        break;
                    case 5:
                        int idEstado = consola.leerEntero("ID de la orden a actualizar: ");
                        String nuevoEstado = elegirEstadoOrden();
                        OrdenCompra actualizada = compraService.actualizarEstadoOrden(
                                usuarioActual, idEstado, nuevoEstado);
                        System.out.println("Orden actualizada: " + actualizada.mostrarInformacion());
                        break;
                    case 6:
                        int idCancelar = consola.leerEntero("ID de la orden a cancelar: ");
                        if (consola.leerConfirmacion("¿Confirma la cancelación de la orden #" + idCancelar + "?")) {
                            OrdenCompra cancelada = compraService.cancelarOrden(usuarioActual, idCancelar);
                            System.out.println("Orden cancelada y stock actualizado: "
                                    + cancelada.mostrarInformacion());
                        }
                        break;
                    case 0:
                        volver = true;
                        break;
                    default:
                        break;
                }
            } catch (DatosInvalidosException | PermisoDenegadoException | OrdenNoEncontradaException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        }
    }

    private String elegirEstadoOrden() {
        System.out.println("Estados de orden:");
        System.out.println(" 1. " + OrdenCompra.ESTADO_PENDIENTE_PAGO);
        System.out.println(" 2. " + OrdenCompra.ESTADO_PAGADA);
        System.out.println(" 3. " + OrdenCompra.ESTADO_EN_PREPARACION);
        System.out.println(" 4. " + OrdenCompra.ESTADO_ENVIADA);
        System.out.println(" 5. " + OrdenCompra.ESTADO_ENTREGADA);
        System.out.println(" 6. " + OrdenCompra.ESTADO_CANCELADA);
        int op = consola.leerEnteroEnRango("Seleccione estado: ", 1, 6);
        switch (op) {
            case 1:
                return OrdenCompra.ESTADO_PENDIENTE_PAGO;
            case 2:
                return OrdenCompra.ESTADO_PAGADA;
            case 3:
                return OrdenCompra.ESTADO_EN_PREPARACION;
            case 4:
                return OrdenCompra.ESTADO_ENVIADA;
            case 5:
                return OrdenCompra.ESTADO_ENTREGADA;
            default:
                return OrdenCompra.ESTADO_CANCELADA;
        }
    }

    private void mostrarListaOrdenes(List<OrdenCompra> ordenes) {
        if (ordenes.isEmpty()) {
            System.out.println("(No se encontraron órdenes de compra)");
            return;
        }
        System.out.println("\nÓrdenes encontradas (" + ordenes.size() + "):");
        for (OrdenCompra o : ordenes) {
            System.out.println(" " + o.mostrarInformacion());
        }
    }

    private void mostrarDetalleOrden(OrdenCompra orden) {
        System.out.println("\n==================================================");
        System.out.println(orden.mostrarInformacion());
        System.out.println("Ítems de la orden:");
        for (ItemCarrito item : orden.getItems()) {
            System.out.println("  - " + item.mostrarInformacion());
        }
        System.out.println("Envío: " + orden.getEnvio().mostrarInformacion());
        if (orden.getPago() != null) {
            System.out.println("Pago:  " + orden.getPago().mostrarInformacion());
            System.out.println("Detalle medio: " + orden.getPago().getEstrategiaPago().mostrarInformacion());
        }
        System.out.println("==================================================");
    }

    public void menuPagos(Usuario usuarioActual) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- 9. CONSULTA DE PAGOS Y TRANSACCIONES ---");
            System.out.println("1. Listar todos los pagos registrados (Ventas / Admin)");
            System.out.println("2. Buscar pago por código de referencia (Ventas / Admin)");
            System.out.println("0. Volver al menú principal");

            int opcion = consola.leerEnteroEnRango("Seleccione una opción: ", 0, 2);
            try {
                switch (opcion) {
                    case 1:
                        List<Pago> pagos = compraService.listarPagos(usuarioActual);
                        if (pagos.isEmpty()) {
                            System.out.println("(No hay pagos registrados)");
                        } else {
                            for (Pago p : pagos) {
                                System.out.println(" " + p.mostrarInformacion()
                                        + " | " + p.getEstrategiaPago().mostrarInformacion());
                            }
                        }
                        break;
                    case 2:
                        String ref = consola.leerTexto("Referencia de transacción (ej. PAY-123456): ");
                        Pago pago = compraService.buscarPagoPorReferencia(usuarioActual, ref);
                        System.out.println(" " + pago.mostrarInformacion());
                        System.out.println(" Medio utilizado: " + pago.getEstrategiaPago().mostrarInformacion());
                        break;
                    case 0:
                        volver = true;
                        break;
                    default:
                        break;
                }
            } catch (DatosInvalidosException | PermisoDenegadoException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        }
    }

    public void menuEnvios(Usuario usuarioActual) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- 10. SEGUIMIENTO Y GESTIÓN DE ENVÍOS ---");
            System.out.println("1. Consultar envío por código de seguimiento");
            System.out.println("2. Listar todos los envíos (Logística / Admin)");
            System.out.println("3. Actualizar estado de un envío (Logística / Admin)");
            System.out.println("0. Volver al menú principal");

            int opcion = consola.leerEnteroEnRango("Seleccione una opción: ", 0, 3);
            try {
                switch (opcion) {
                    case 1:
                        String guia = consola.leerTexto("Código de seguimiento (ej. ENV-123456): ");
                        Envio envio = compraService.buscarEnvioPorCodigo(usuarioActual, guia);
                        System.out.println(" " + envio.mostrarInformacion());
                        break;
                    case 2:
                        List<Envio> envios = compraService.listarTodosEnvios(usuarioActual);
                        if (envios.isEmpty()) {
                            System.out.println("(No hay envíos registrados)");
                        } else {
                            for (Envio e : envios) {
                                System.out.println(" " + e.mostrarInformacion());
                            }
                        }
                        break;
                    case 3:
                        int envioId = consola.leerEntero("ID del envío a actualizar: ");
                        System.out.println("Nuevo estado: 1) En preparación  2) Despachado  3) Entregado");
                        int opEst = consola.leerEnteroEnRango("Seleccione estado: ", 1, 3);
                        String estadoEnvio = Envio.ESTADO_EN_PREPARACION;
                        if (opEst == 2) {
                            estadoEnvio = Envio.ESTADO_DESPACHADO;
                        } else if (opEst == 3) {
                            estadoEnvio = Envio.ESTADO_ENTREGADO;
                        }
                        Envio actualizado = compraService.actualizarEstadoEnvio(usuarioActual, envioId, estadoEnvio);
                        System.out.println("Envío actualizado: " + actualizado.mostrarInformacion());
                        break;
                    case 0:
                        volver = true;
                        break;
                    default:
                        break;
                }
            } catch (DatosInvalidosException | PermisoDenegadoException | EnvioNoEncontradoException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        }
    }

    public void menuDevoluciones(Usuario usuarioActual) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- 11. GESTIÓN DE DEVOLUCIONES ---");
            System.out.println("1. Solicitar devolución de un producto comprado");
            System.out.println("2. Consultar devoluciones registradas");
            System.out.println("3. Procesar solicitud de devolución (Ventas / Admin)");
            System.out.println("0. Volver al menú principal");

            int opcion = consola.leerEnteroEnRango("Seleccione una opción: ", 0, 3);
            try {
                switch (opcion) {
                    case 1:
                        int ordenId = consola.leerEntero("ID de la orden de compra: ");
                        String codigoProd = consola.leerTexto("Código del producto a devolver: ");
                        int cantidad = consola.leerEntero("Cantidad a devolver: ");
                        String motivo = consola.leerTexto("Motivo de la devolución: ");
                        Devolucion creada = postVentaService.solicitarDevolucion(
                                usuarioActual, ordenId, codigoProd, cantidad, motivo);
                        System.out.println("Solicitud registrada: " + creada.mostrarInformacion());
                        break;
                    case 2:
                        List<Devolucion> devoluciones = postVentaService.listarDevoluciones(usuarioActual);
                        if (devoluciones.isEmpty()) {
                            System.out.println("(No hay devoluciones registradas)");
                        } else {
                            for (Devolucion d : devoluciones) {
                                System.out.println(" " + d.mostrarInformacion());
                            }
                        }
                        break;
                    case 3:
                        int devId = consola.leerEntero("ID de la devolución a procesar: ");
                        System.out.println("Resolución: 1) Aprobada  2) Rechazada  3) Completada (reingresa stock)");
                        int opRes = consola.leerEnteroEnRango("Seleccione resolución: ", 1, 3);
                        String nuevoEstado = Devolucion.ESTADO_APROBADA;
                        if (opRes == 2) {
                            nuevoEstado = Devolucion.ESTADO_RECHAZADA;
                        } else if (opRes == 3) {
                            nuevoEstado = Devolucion.ESTADO_COMPLETADA;
                        }
                        Devolucion procesada = postVentaService.procesarDevolucion(usuarioActual, devId, nuevoEstado);
                        System.out.println("Devolución actualizada: " + procesada.mostrarInformacion());
                        break;
                    case 0:
                        volver = true;
                        break;
                    default:
                        break;
                }
            } catch (DatosInvalidosException | PermisoDenegadoException
                    | OrdenNoEncontradaException | ProductoNoEncontradoException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        }
    }

    public void menuReclamosYCalificaciones(Usuario usuarioActual) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- 12. RECLAMOS Y CALIFICACIONES DE PRODUCTOS ---");
            System.out.println("1. Registrar un reclamo");
            System.out.println("2. Consultar reclamos y respuestas");
            System.out.println("3. Responder un reclamo (Ventas / Admin)");
            System.out.println("4. Cambiar estado de un reclamo (Ventas / Admin)");
            System.out.println("5. Calificar un producto adquirido (1 a 5 estrellas)");
            System.out.println("6. Ver reseñas y promedio de un producto");
            System.out.println("0. Volver al menú principal");

            int opcion = consola.leerEnteroEnRango("Seleccione una opción: ", 0, 6);
            try {
                switch (opcion) {
                    case 1:
                        int idOrdenOpc = consola.leerEntero("ID de orden asociada (0 si es consulta general): ");
                        Integer ordenAsociada = (idOrdenOpc > 0) ? Integer.valueOf(idOrdenOpc) : null;
                        String asunto = consola.leerTexto("Asunto del reclamo: ");
                        String descripcion = consola.leerTexto("Descripción detallada: ");
                        Reclamo reclamo = postVentaService.registrarReclamo(
                                usuarioActual, ordenAsociada, asunto, descripcion);
                        System.out.println("Reclamo registrado: " + reclamo.mostrarInformacion());
                        break;
                    case 2:
                        List<Reclamo> reclamos = postVentaService.listarReclamos(usuarioActual);
                        if (reclamos.isEmpty()) {
                            System.out.println("(No hay reclamos registrados)");
                        } else {
                            for (Reclamo r : reclamos) {
                                System.out.println(" " + r.mostrarInformacion());
                                System.out.println("   Detalle: " + r.getDescripcion());
                                if (!r.getRespuesta().isEmpty()) {
                                    System.out.println("   Respuesta: " + r.getRespuesta());
                                }
                            }
                        }
                        break;
                    case 3:
                        int idResponder = consola.leerEntero("ID del reclamo a responder: ");
                        String respuesta = consola.leerTexto("Respuesta oficial: ");
                        Reclamo respondido = postVentaService.responderReclamo(usuarioActual, idResponder, respuesta);
                        System.out.println("Reclamo respondido: " + respondido.mostrarInformacion());
                        break;
                    case 4:
                        int idCambiar = consola.leerEntero("ID del reclamo: ");
                        System.out.println("Estados: 1) En revisión  2) Resuelto  3) Cerrado");
                        int opEst = consola.leerEnteroEnRango("Seleccione estado: ", 1, 3);
                        String estReclamo = Reclamo.ESTADO_EN_REVISION;
                        if (opEst == 2) {
                            estReclamo = Reclamo.ESTADO_RESUELTO;
                        } else if (opEst == 3) {
                            estReclamo = Reclamo.ESTADO_CERRADO;
                        }
                        Reclamo actualizado = postVentaService.cambiarEstadoReclamo(usuarioActual, idCambiar, estReclamo);
                        System.out.println("Estado actualizado: " + actualizado.mostrarInformacion());
                        break;
                    case 5:
                        String codCalif = consola.leerTexto("Código del producto comprado: ");
                        int puntos = consola.leerEnteroEnRango(
                                "Puntuación (" + Calificacion.PUNTAJE_MINIMO + " a " + Calificacion.PUNTAJE_MAXIMO + "): ",
                                Calificacion.PUNTAJE_MINIMO, Calificacion.PUNTAJE_MAXIMO);
                        String comentario = consola.leerTexto("Comentario o reseña: ");
                        Calificacion calif = postVentaService.calificarProducto(
                                usuarioActual, codCalif, puntos, comentario);
                        System.out.println("¡Gracias por su reseña! " + calif.mostrarInformacion());
                        break;
                    case 6:
                        String codConsulta = consola.leerTexto("Código del producto: ");
                        List<Calificacion> resenas = postVentaService.listarCalificacionesPorProducto(codConsulta);
                        if (resenas.isEmpty()) {
                            System.out.println("(Este producto aún no posee calificaciones)");
                        } else {
                            double promedio = postVentaService.calcularPromedioCalificacion(codConsulta);
                            System.out.printf("Promedio general: %.2f / 5.00 (%d calificación/es)%n",
                                    promedio, resenas.size());
                            for (Calificacion c : resenas) {
                                System.out.println(" " + c.mostrarInformacion());
                            }
                        }
                        break;
                    case 0:
                        volver = true;
                        break;
                    default:
                        break;
                }
            } catch (DatosInvalidosException | PermisoDenegadoException
                    | OrdenNoEncontradaException | ProductoNoEncontradoException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        }
    }

    public void menuReportes(Usuario usuarioActual) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- 13. REPORTES Y ESTADÍSTICAS DEL SISTEMA ---");
            System.out.println("1. Reporte general de ventas y facturación");
            System.out.println("2. Reporte de recaudación por medio de pago");
            System.out.println("3. Ranking de productos más vendidos");
            System.out.println("4. Reporte de estado de inventario y alertas de stock");
            System.out.println("5. Reporte de post-venta y promedio de calificaciones");
            System.out.println("0. Volver al menú principal");

            int opcion = consola.leerEnteroEnRango("Seleccione una opción: ", 0, 5);
            try {
                switch (opcion) {
                    case 1:
                        System.out.println("\n" + reporteService.generarReporteVentasGeneral(usuarioActual));
                        break;
                    case 2:
                        System.out.println("\n" + reporteService.generarReporteVentasPorMetodoPago(usuarioActual));
                        break;
                    case 3:
                        int top = consola.leerEntero("Cantidad de productos a listar en el ranking (ej. 5): ");
                        System.out.println("\n" + reporteService.generarReporteProductosMasVendidos(usuarioActual, top));
                        break;
                    case 4:
                        int umbral = consola.leerEntero("Umbral máximo para alerta de stock bajo (ej. 5): ");
                        System.out.println("\n" + reporteService.generarReporteEstadoInventario(usuarioActual, umbral));
                        break;
                    case 5:
                        System.out.println("\n" + reporteService.generarReportePostVentaYCalificaciones(usuarioActual));
                        break;
                    case 0:
                        volver = true;
                        break;
                    default:
                        break;
                }
            } catch (DatosInvalidosException | PermisoDenegadoException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        }
    }
}