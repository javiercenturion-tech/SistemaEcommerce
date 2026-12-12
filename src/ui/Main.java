package ui;

import java.sql.SQLException;
import database.ConexionBD;
import database.InicializadorBD;
import model.Usuario;
import service.CatalogoService;
import service.CompraService;
import service.InventarioService;
import service.PostVentaService;
import service.ReporteService;
import service.UsuarioService;

public class Main {

    public static void main(String[] args) {
        System.out.println("======================================================");
        System.out.println("   SISTEMA DE COMERCIO ELECTRÓNICO   ");
        System.out.println("======================================================");

        try {
            InicializadorBD.inicializarBaseDatos();
            System.out.println("Base de datos SQLite inicializada correctamente.");
        } catch (SQLException e) {
            System.err.println("Error crítico al inicializar SQLite: " + e.getMessage());
            return;
        }

        LecturaConsola consola = new LecturaConsola();
        UsuarioService usuarioService = new UsuarioService();
        CatalogoService catalogoService = new CatalogoService();
        InventarioService inventarioService = new InventarioService();
        CompraService compraService = new CompraService();
        PostVentaService postVentaService = new PostVentaService();
        ReporteService reporteService = new ReporteService();

        MenuGestionSistema menuGestion = new MenuGestionSistema(
                consola, usuarioService, catalogoService, inventarioService);
        MenuComprasYPostVenta menuCompras = new MenuComprasYPostVenta(
                consola, catalogoService, compraService, postVentaService, reporteService);

        Usuario usuarioActual = null;
        boolean salir = false;

        try {
            while (!salir) {
                mostrarEncabezadoMenu(usuarioActual);
                int opcion = consola.leerEnteroEnRango("Seleccione una opción (0-13): ", 0, 13);

                switch (opcion) {
                    case 1:
                        usuarioActual = menuGestion.menuSesion(usuarioActual);
                        break;
                    case 2:
                        usuarioActual = menuGestion.menuUsuarios(usuarioActual);
                        break;
                    case 3:
                        menuGestion.menuCategorias(usuarioActual);
                        break;
                    case 4:
                        menuGestion.menuProductos(usuarioActual);
                        break;
                    case 5:
                        menuGestion.menuInventario(usuarioActual);
                        break;
                    case 6:
                        menuCompras.menuCarrito(usuarioActual);
                        break;
                    case 7:
                        menuCompras.menuConfirmarCompra(usuarioActual);
                        break;
                    case 8:
                        menuCompras.menuOrdenes(usuarioActual);
                        break;
                    case 9:
                        menuCompras.menuPagos(usuarioActual);
                        break;
                    case 10:
                        menuCompras.menuEnvios(usuarioActual);
                        break;
                    case 11:
                        menuCompras.menuDevoluciones(usuarioActual);
                        break;
                    case 12:
                        menuCompras.menuReclamosYCalificaciones(usuarioActual);
                        break;
                    case 13:
                        menuCompras.menuReportes(usuarioActual);
                        break;
                    case 0:
                        salir = true;
                        System.out.println("\nCerrando el sistema. ¡Hasta luego!");
                        break;
                    default:
                        break;
                }
            }
        } finally {
            consola.cerrar();
            try {
                ConexionBD.getInstancia().cerrarConexion();
            } catch (SQLException e) {
                System.err.println("Aviso al cerrar la conexión: " + e.getMessage());
            }
        }
    }

    private static void mostrarEncabezadoMenu(Usuario usuarioActual) {
        System.out.println("\n======================================================");
        if (usuarioActual == null) {
            System.out.println(" MENÚ PRINCIPAL | Usuario: [Sin sesión - Inicie en 1]");
        } else {
            System.out.println(" MENÚ PRINCIPAL | Usuario: " + usuarioActual.getNombre() + " "
                    + usuarioActual.getApellido() + " (" + usuarioActual.getRol().getNombre() + ")");
        }
        System.out.println("======================================================");
        System.out.println(" 1.  Iniciar / cerrar sesión o registrarse");
        System.out.println(" 2.  Gestión de usuarios y roles");
        System.out.println(" 3.  Gestión de categorías");
        System.out.println(" 4.  Gestión de productos y catálogo");
        System.out.println(" 5.  Gestión de inventario y movimientos de stock");
        System.out.println(" 6.  Carrito de compras");
        System.out.println(" 7.  Confirmar compra y procesar pago");
        System.out.println(" 8.  Gestión y consulta de órdenes de compra");
        System.out.println(" 9.  Consulta de pagos y transacciones");
        System.out.println(" 10. Seguimiento y gestión de envíos");
        System.out.println(" 11. Gestión de devoluciones");
        System.out.println(" 12. Reclamos y calificaciones de productos");
        System.out.println(" 13. Reportes y estadísticas");
        System.out.println(" 0.  Salir del sistema");
        System.out.println("------------------------------------------------------");
    }
}