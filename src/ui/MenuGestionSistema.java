package ui;

import java.sql.SQLException;
import java.util.List;
import exceptions.CategoriaNoEncontradaException;
import exceptions.DatosInvalidosException;
import exceptions.PermisoDenegadoException;
import exceptions.ProductoDuplicadoException;
import exceptions.ProductoNoEncontradoException;
import exceptions.StockInsuficienteException;
import exceptions.UsuarioNoEncontradoException;
import model.Categoria;
import model.MovimientoInventario;
import model.Producto;
import model.Rol;
import model.Usuario;
import service.CatalogoService;
import service.InventarioService;
import service.ProductoFactory;
import service.UsuarioService;

public class MenuGestionSistema {

    private LecturaConsola consola;
    private UsuarioService usuarioService;
    private CatalogoService catalogoService;
    private InventarioService inventarioService;

    public MenuGestionSistema(LecturaConsola consola, UsuarioService usuarioService,
                              CatalogoService catalogoService, InventarioService inventarioService) {
        this.consola = consola;
        this.usuarioService = usuarioService;
        this.catalogoService = catalogoService;
        this.inventarioService = inventarioService;
    }

    public Usuario menuSesion(Usuario usuarioActual) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- 1. SESIÓN Y ACCESO DE USUARIO ---");
            if (usuarioActual == null) {
                System.out.println("Estado actual: Sin sesión iniciada");
            } else {
                System.out.println("Sesión activa: " + usuarioActual.getNombre() + " "
                        + usuarioActual.getApellido() + " [" + usuarioActual.getRol().getNombre() + "]");
            }
            System.out.println("1. Iniciar sesión");
            System.out.println("2. Registrarse como nuevo Cliente");
            System.out.println("3. Cerrar sesión actual");
            System.out.println("4. Ver cuentas de prueba iniciales");
            System.out.println("0. Volver al menú principal");

            int opcion = consola.leerEnteroEnRango("Seleccione una opción: ", 0, 4);
            try {
                switch (opcion) {
                    case 1:
                        String email = consola.leerTexto("Email: ");
                        String contrasena = consola.leerTexto("Contraseña: ");
                        usuarioActual = usuarioService.iniciarSesion(email, contrasena);
                        System.out.println("Bienvenido/a, " + usuarioActual.getNombre()
                                + " (" + usuarioActual.getRol().getNombre() + ").");
                        volver = true;
                        break;
                    case 2:
                        String nombre = consola.leerTexto("Nombre: ");
                        String apellido = consola.leerTexto("Apellido: ");
                        String nuevoEmail = consola.leerTexto("Email: ");
                        String nuevaClave = consola.leerTexto("Contraseña (mínimo 4 caracteres): ");
                        usuarioActual = usuarioService.registrarCliente(nombre, apellido, nuevoEmail, nuevaClave);
                        System.out.println("Cliente registrado y sesión iniciada: " + usuarioActual.mostrarInformacion());
                        volver = true;
                        break;
                    case 3:
                        if (usuarioActual == null) {
                            System.out.println("No hay ninguna sesión activa para cerrar.");
                        } else {
                            System.out.println("Sesión cerrada para " + usuarioActual.getEmail() + ".");
                            usuarioActual = null;
                        }
                        break;
                    case 4:
                        System.out.println("\nCuentas iniciales precargadas en SQLite:");
                        System.out.println(" - Administrador:            admin@ecommerce.com     | Clave: admin123");
                        System.out.println(" - Operador de Ventas:       ventas@ecommerce.com    | Clave: ventas123");
                        System.out.println(" - Responsable de Logística: logistica@ecommerce.com | Clave: logistica123");
                        System.out.println(" - Cliente:                  cliente@ecommerce.com   | Clave: cliente123");
                        break;
                    case 0:
                        volver = true;
                        break;
                    default:
                        break;
                }
            } catch (DatosInvalidosException | UsuarioNoEncontradoException | PermisoDenegadoException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        }
        return usuarioActual;
    }

    public Usuario menuUsuarios(Usuario usuarioActual) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- 2. GESTIÓN DE USUARIOS Y ROLES ---");
            System.out.println("1. Listar todos los usuarios");
            System.out.println("2. Registrar usuario con rol específico (Administrador)");
            System.out.println("3. Cambiar rol de un usuario");
            System.out.println("4. Activar o desactivar usuario");
            System.out.println("5. Buscar usuario por ID");
            System.out.println("0. Volver al menú principal");

            int opcion = consola.leerEnteroEnRango("Seleccione una opción: ", 0, 5);
            try {
                switch (opcion) {
                    case 1:
                        List<Usuario> usuarios = usuarioService.listarUsuarios(usuarioActual);
                        System.out.println("\nListado de usuarios (" + usuarios.size() + "):");
                        for (Usuario u : usuarios) {
                            System.out.println(" " + u.mostrarInformacion());
                        }
                        break;
                    case 2:
                        String nombre = consola.leerTexto("Nombre: ");
                        String apellido = consola.leerTexto("Apellido: ");
                        String email = consola.leerTexto("Email: ");
                        String clave = consola.leerTexto("Contraseña: ");
                        String nombreRol = elegirRolDisponible();
                        Usuario creado = usuarioService.registrarUsuarioPorAdmin(
                                usuarioActual, nombre, apellido, email, clave, nombreRol);
                        System.out.println("Usuario creado: " + creado.mostrarInformacion());
                        break;
                    case 3:
                        int idCambioRol = consola.leerEntero("ID del usuario a modificar: ");
                        String nuevoRol = elegirRolDisponible();
                        Usuario modRol = usuarioService.cambiarRolUsuario(usuarioActual, idCambioRol, nuevoRol);
                        System.out.println("Rol actualizado: " + modRol.mostrarInformacion());
                        if (usuarioActual != null && usuarioActual.getId() == modRol.getId()) {
                            usuarioActual = modRol;
                        }
                        break;
                    case 4:
                        int idEstado = consola.leerEntero("ID del usuario: ");
                        boolean activar = consola.leerConfirmacion("¿Desea dejar la cuenta ACTIVA?");
                        Usuario modEst = usuarioService.cambiarEstadoUsuario(usuarioActual, idEstado, activar);
                        System.out.println("Estado actualizado: " + modEst.mostrarInformacion());
                        break;
                    case 5:
                        int idBuscado = consola.leerEntero("ID del usuario a consultar: ");
                        Usuario encontrado = usuarioService.buscarPorId(idBuscado);
                        System.out.println("Encontrado: " + encontrado.mostrarInformacion());
                        break;
                    case 0:
                        volver = true;
                        break;
                    default:
                        break;
                }
            } catch (DatosInvalidosException | PermisoDenegadoException | UsuarioNoEncontradoException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        }
        return usuarioActual;
    }

    private String elegirRolDisponible() throws SQLException, DatosInvalidosException {
        List<Rol> roles = usuarioService.listarRoles();
        System.out.println("Roles disponibles:");
        for (int i = 0; i < roles.size(); i++) {
            System.out.println(" " + (i + 1) + ". " + roles.get(i).mostrarInformacion());
        }
        int indice = consola.leerEnteroEnRango("Seleccione el número de rol: ", 1, roles.size());
        return roles.get(indice - 1).getNombre();
    }

    public void menuCategorias(Usuario usuarioActual) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- 3. GESTIÓN DE CATEGORÍAS ---");
            System.out.println("1. Listar todas las categorías");
            System.out.println("2. Listar categorías activas");
            System.out.println("3. Crear nueva categoría");
            System.out.println("4. Modificar categoría");
            System.out.println("5. Activar o desactivar categoría");
            System.out.println("0. Volver al menú principal");

            int opcion = consola.leerEnteroEnRango("Seleccione una opción: ", 0, 5);
            try {
                switch (opcion) {
                    case 1:
                        mostrarListaCategorias(catalogoService.listarTodasCategorias());
                        break;
                    case 2:
                        mostrarListaCategorias(catalogoService.listarCategoriasActivas());
                        break;
                    case 3:
                        String nombre = consola.leerTexto("Nombre de la categoría: ");
                        String descripcion = consola.leerTexto("Descripción: ");
                        Categoria creada = catalogoService.crearCategoria(usuarioActual, nombre, descripcion);
                        System.out.println("Categoría registrada: " + creada.mostrarInformacion());
                        break;
                    case 4:
                        mostrarListaCategorias(catalogoService.listarTodasCategorias());
                        int idMod = consola.leerEntero("ID de la categoría a modificar: ");
                        String nuevoNombre = consola.leerTextoOpcional("Nuevo nombre (ENTER para mantener actual): ");
                        String nuevaDesc = consola.leerTextoOpcional("Nueva descripción (ENTER para mantener actual): ");
                        Categoria actualizada = catalogoService.modificarCategoria(
                                usuarioActual, idMod, nuevoNombre, nuevaDesc);
                        System.out.println("Categoría actualizada: " + actualizada.mostrarInformacion());
                        break;
                    case 5:
                        mostrarListaCategorias(catalogoService.listarTodasCategorias());
                        int idEstado = consola.leerEntero("ID de la categoría: ");
                        boolean activar = consola.leerConfirmacion("¿Desea dejar la categoría ACTIVA?");
                        Categoria cambiada = catalogoService.cambiarEstadoCategoria(usuarioActual, idEstado, activar);
                        System.out.println("Estado actualizado: " + cambiada.mostrarInformacion());
                        break;
                    case 0:
                        volver = true;
                        break;
                    default:
                        break;
                }
            } catch (DatosInvalidosException | PermisoDenegadoException | CategoriaNoEncontradaException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        }
    }

    private void mostrarListaCategorias(List<Categoria> categorias) {
        if (categorias.isEmpty()) {
            System.out.println("(No hay categorías para mostrar)");
            return;
        }
        for (Categoria c : categorias) {
            System.out.println(" " + c.mostrarInformacion());
        }
    }

    public void menuProductos(Usuario usuarioActual) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- 4. GESTIÓN DE PRODUCTOS Y CATÁLOGO ---");
            System.out.println("1. Listar productos disponibles para la venta");
            System.out.println("2. Listar todos los productos (incluye sin stock / inactivos)");
            System.out.println("3. Buscar producto por código");
            System.out.println("4. Buscar productos por nombre");
            System.out.println("5. Filtrar productos por categoría");
            System.out.println("6. Registrar nuevo producto (Físico / Digital / Importado)");
            System.out.println("7. Modificar datos de un producto");
            System.out.println("8. Aplicar o quitar descuento (%)");
            System.out.println("9. Cambiar estado de un producto");
            System.out.println("0. Volver al menú principal");

            int opcion = consola.leerEnteroEnRango("Seleccione una opción: ", 0, 9);
            try {
                switch (opcion) {
                    case 1:
                        mostrarListaProductos(catalogoService.listarProductosDisponibles());
                        break;
                    case 2:
                        mostrarListaProductos(catalogoService.listarTodosProductos());
                        break;
                    case 3:
                        String codBuscado = consola.leerTexto("Código del producto: ");
                        Producto encontrado = catalogoService.buscarProductoPorCodigo(codBuscado);
                        System.out.println(" " + encontrado.mostrarInformacion());
                        System.out.println(" Descripción: " + encontrado.getDescripcion());
                        break;
                    case 4:
                        String texto = consola.leerTexto("Texto a buscar en el nombre: ");
                        mostrarListaProductos(catalogoService.buscarProductosPorNombre(texto));
                        break;
                    case 5:
                        mostrarListaCategorias(catalogoService.listarTodasCategorias());
                        int catId = consola.leerEntero("ID de la categoría: ");
                        mostrarListaProductos(catalogoService.listarProductosPorCategoria(catId));
                        break;
                    case 6:
                        registrarProductoPorConsola(usuarioActual);
                        break;
                    case 7:
                        String codMod = consola.leerTexto("Código del producto a modificar: ");
                        String nuevoNombre = consola.leerTexto("Nuevo nombre: ");
                        String nuevaDesc = consola.leerTexto("Nueva descripción: ");
                        double nuevoPrecio = consola.leerDecimal("Nuevo precio base: $");
                        mostrarListaCategorias(catalogoService.listarCategoriasActivas());
                        int nuevaCatId = consola.leerEntero("ID de la nueva categoría: ");
                        Producto modificado = catalogoService.modificarProducto(
                                usuarioActual, codMod, nuevoNombre, nuevaDesc, nuevoPrecio, nuevaCatId);
                        System.out.println("Producto actualizado: " + modificado.mostrarInformacion());
                        break;
                    case 8:
                        String codDesc = consola.leerTexto("Código del producto: ");
                        double porcentaje = consola.leerDecimal("Porcentaje de descuento (0 para quitar): ");
                        Producto conDesc = catalogoService.aplicarDescuento(usuarioActual, codDesc, porcentaje);
                        System.out.println("Descuento actualizado: " + conDesc.mostrarInformacion());
                        break;
                    case 9:
                        String codEst = consola.leerTexto("Código del producto: ");
                        System.out.println("Estados disponibles: 1) Activo  2) Inactivo  3) Suspendido");
                        int opEst = consola.leerEnteroEnRango("Seleccione estado: ", 1, 3);
                        String nuevoEstado = Producto.ESTADO_ACTIVO;
                        if (opEst == 2) {
                            nuevoEstado = Producto.ESTADO_INACTIVO;
                        } else if (opEst == 3) {
                            nuevoEstado = Producto.ESTADO_SUSPENDIDO;
                        }
                        Producto prodEst = catalogoService.cambiarEstadoProducto(usuarioActual, codEst, nuevoEstado);
                        System.out.println("Estado actualizado: " + prodEst.mostrarInformacion());
                        break;
                    case 0:
                        volver = true;
                        break;
                    default:
                        break;
                }
            } catch (DatosInvalidosException | PermisoDenegadoException | CategoriaNoEncontradaException
                    | ProductoDuplicadoException | ProductoNoEncontradoException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        }
    }

    private void registrarProductoPorConsola(Usuario usuarioActual)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException,
                   ProductoDuplicadoException, CategoriaNoEncontradaException {
        System.out.println("Tipo de producto: 1) Físico  2) Digital  3) Importado");
        int opTipo = consola.leerEnteroEnRango("Seleccione tipo: ", 1, 3);

        String codigo = consola.leerTexto("Código único (ej. TEC-001): ");
        String nombre = consola.leerTexto("Nombre: ");
        String descripcion = consola.leerTexto("Descripción: ");
        double precioBase = consola.leerDecimal("Precio base: $");

        mostrarListaCategorias(catalogoService.listarCategoriasActivas());
        int categoriaId = consola.leerEntero("ID de categoría activa: ");
        Categoria categoria = catalogoService.buscarCategoriaPorId(categoriaId);
        int stock = consola.leerEntero("Stock inicial: ");

        String tipoFactory = ProductoFactory.TIPO_FISICO;
        double peso = 0.0;
        double adicionalNumerico = 0.0;
        String formatoLicencia = "";

        if (opTipo == 1) {
            tipoFactory = ProductoFactory.TIPO_FISICO;
            peso = consola.leerDecimal("Peso en kg: ");
            adicionalNumerico = consola.leerDecimal("Costo de embalaje: $");
        } else if (opTipo == 2) {
            tipoFactory = ProductoFactory.TIPO_DIGITAL;
            formatoLicencia = consola.leerTexto("Formato o tipo de licencia (ej. PDF / Clave Anual): ");
        } else {
            tipoFactory = ProductoFactory.TIPO_IMPORTADO;
            peso = consola.leerDecimal("Peso en kg: ");
            adicionalNumerico = consola.leerDecimal("Impuesto de importación (%): ");
        }

        Producto nuevo = ProductoFactory.crearProducto(
                tipoFactory, codigo, nombre, descripcion, precioBase,
                categoria, stock, peso, adicionalNumerico, formatoLicencia);
        Producto guardado = catalogoService.registrarProducto(usuarioActual, nuevo);
        System.out.println("Producto dado de alta: " + guardado.mostrarInformacion());
    }

    private void mostrarListaProductos(List<Producto> productos) {
        if (productos.isEmpty()) {
            System.out.println("(No se encontraron productos)");
            return;
        }
        System.out.println("\nProductos encontrados (" + productos.size() + "):");
        for (Producto p : productos) {
            System.out.println(" " + p.mostrarInformacion());
        }
    }

    public void menuInventario(Usuario usuarioActual) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- 5. GESTIÓN DE INVENTARIO Y STOCK ---");
            System.out.println("1. Registrar ingreso de stock");
            System.out.println("2. Registrar egreso de stock");
            System.out.println("3. Registrar ajuste físico de stock");
            System.out.println("4. Ver historial completo de movimientos");
            System.out.println("5. Ver movimientos por código de producto");
            System.out.println("6. Consultar productos con stock bajo");
            System.out.println("0. Volver al menú principal");

            int opcion = consola.leerEnteroEnRango("Seleccione una opción: ", 0, 6);
            try {
                switch (opcion) {
                    case 1:
                        String codIng = consola.leerTexto("Código del producto: ");
                        int cantIng = consola.leerEntero("Cantidad que ingresa: ");
                        String motIng = consola.leerTexto("Motivo del ingreso: ");
                        MovimientoInventario movIng = inventarioService.registrarIngreso(
                                usuarioActual, codIng, cantIng, motIng);
                        System.out.println("Ingreso registrado: " + movIng.mostrarInformacion());
                        break;
                    case 2:
                        String codEgr = consola.leerTexto("Código del producto: ");
                        int cantEgr = consola.leerEntero("Cantidad a descontar: ");
                        String motEgr = consola.leerTexto("Motivo del egreso: ");
                        MovimientoInventario movEgr = inventarioService.registrarEgreso(
                                usuarioActual, codEgr, cantEgr, motEgr);
                        System.out.println("Egreso registrado: " + movEgr.mostrarInformacion());
                        break;
                    case 3:
                        String codAju = consola.leerTexto("Código del producto: ");
                        int nuevoStock = consola.leerEntero("Nuevo stock físico real: ");
                        String motAju = consola.leerTexto("Motivo del ajuste: ");
                        MovimientoInventario movAju = inventarioService.registrarAjuste(
                                usuarioActual, codAju, nuevoStock, motAju);
                        System.out.println("Ajuste registrado: " + movAju.mostrarInformacion());
                        break;
                    case 4:
                        mostrarMovimientos(inventarioService.listarTodosMovimientos(usuarioActual));
                        break;
                    case 5:
                        String codHist = consola.leerTexto("Código del producto: ");
                        mostrarMovimientos(inventarioService.listarMovimientosPorProducto(usuarioActual, codHist));
                        break;
                    case 6:
                        int umbral = consola.leerEntero("Mostrar productos con stock menor o igual a: ");
                        mostrarListaProductos(inventarioService.listarProductosConStockBajo(usuarioActual, umbral));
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

    private void mostrarMovimientos(List<MovimientoInventario> movimientos) {
        if (movimientos.isEmpty()) {
            System.out.println("(No hay movimientos de inventario registrados)");
            return;
        }
        System.out.println("\nHistorial de movimientos (" + movimientos.size() + "):");
        for (MovimientoInventario m : movimientos) {
            System.out.println(" " + m.mostrarInformacion());
        }
    }
}