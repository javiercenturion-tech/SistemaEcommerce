package service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import dao.CategoriaDAO;
import dao.DAOFactory;
import dao.InventarioDAO;
import dao.ProductoDAO;
import database.ConexionBD;
import exceptions.CategoriaNoEncontradaException;
import exceptions.DatosInvalidosException;
import exceptions.PermisoDenegadoException;
import exceptions.ProductoDuplicadoException;
import exceptions.ProductoNoEncontradoException;
import model.Categoria;
import model.MovimientoInventario;
import model.Producto;
import model.Usuario;

public class CatalogoService {

    private CategoriaDAO categoriaDAO;
    private ProductoDAO productoDAO;
    private InventarioDAO inventarioDAO;

    public CatalogoService() {
        DAOFactory factory = DAOFactory.getDAOFactory();
        this.categoriaDAO = factory.getCategoriaDAO();
        this.productoDAO = factory.getProductoDAO();
        this.inventarioDAO = factory.getInventarioDAO();
    }

    public Categoria crearCategoria(Usuario solicitante, String nombre, String descripcion)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException {
        ControlPermisos.exigirGestionCatalogo(solicitante);
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatosInvalidosException("El nombre de la categoría es obligatorio.");
        }
        Categoria existente = categoriaDAO.buscarPorNombre(nombre.trim());
        if (existente != null) {
            throw new DatosInvalidosException("Ya existe una categoría con el nombre: " + nombre.trim());
        }

        Categoria nueva = new Categoria(nombre, descripcion);
        categoriaDAO.guardar(nueva);
        return nueva;
    }

    public Categoria modificarCategoria(Usuario solicitante, int categoriaId,
                                        String nuevoNombre, String nuevaDescripcion)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, CategoriaNoEncontradaException {
        ControlPermisos.exigirGestionCatalogo(solicitante);
        Categoria categoria = buscarCategoriaPorId(categoriaId);

        if (nuevoNombre != null && !nuevoNombre.trim().isEmpty()) {
            Categoria otra = categoriaDAO.buscarPorNombre(nuevoNombre.trim());
            if (otra != null && otra.getId() != categoria.getId()) {
                throw new DatosInvalidosException("Ya existe otra categoría con el nombre: " + nuevoNombre.trim());
            }
            categoria.setNombre(nuevoNombre);
        }
        if (nuevaDescripcion != null && !nuevaDescripcion.trim().isEmpty()) {
            categoria.setDescripcion(nuevaDescripcion);
        }

        categoriaDAO.actualizar(categoria);
        return categoria;
    }

    public Categoria cambiarEstadoCategoria(Usuario solicitante, int categoriaId, boolean activar)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, CategoriaNoEncontradaException {
        ControlPermisos.exigirGestionCatalogo(solicitante);
        Categoria categoria = buscarCategoriaPorId(categoriaId);
        if (activar) {
            categoria.activar();
        } else {
            categoria.desactivar();
        }
        categoriaDAO.actualizar(categoria);
        return categoria;
    }

    public Categoria buscarCategoriaPorId(int id)
            throws SQLException, DatosInvalidosException, CategoriaNoEncontradaException {
        Categoria categoria = categoriaDAO.buscarPorId(id);
        if (categoria == null) {
            throw new CategoriaNoEncontradaException("No se encontró la categoría con ID: " + id);
        }
        return categoria;
    }

    public List<Categoria> listarTodasCategorias() throws SQLException, DatosInvalidosException {
        return categoriaDAO.listarTodos();
    }

    public List<Categoria> listarCategoriasActivas() throws SQLException, DatosInvalidosException {
        return categoriaDAO.listarActivas();
    }

    public Producto registrarProducto(Usuario solicitante, Producto producto)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException,
                   ProductoDuplicadoException, CategoriaNoEncontradaException {
        ControlPermisos.exigirGestionCatalogo(solicitante);
        if (producto == null) {
            throw new DatosInvalidosException("El producto a registrar no puede ser nulo.");
        }

        Categoria categoriaBD = buscarCategoriaPorId(producto.getCategoria().getId());
        if (!categoriaBD.isActiva()) {
            throw new DatosInvalidosException("No se puede asociar un producto a una categoría inactiva.");
        }
        producto.setCategoria(categoriaBD);

        Producto duplicado = productoDAO.buscarPorCodigo(producto.getCodigo());
        if (duplicado != null) {
            throw new ProductoDuplicadoException(
                    "Ya existe un producto registrado con el código: " + producto.getCodigo());
        }

        ConexionBD bd = ConexionBD.getInstancia();
        try {
            bd.iniciarTransaccion();
            productoDAO.guardar(producto);

            if (producto.getStock() > 0) {
                MovimientoInventario movInicial = new MovimientoInventario(
                        producto,
                        MovimientoInventario.TIPO_INGRESO,
                        producto.getStock(),
                        0,
                        producto.getStock(),
                        "Stock inicial por alta de producto"
                );
                inventarioDAO.guardar(movInicial);
            }

            bd.confirmarTransaccion();
            return producto;
        } catch (SQLException e) {
            bd.revertirTransaccion();
            throw e;
        } catch (DatosInvalidosException e) {
            bd.revertirTransaccion();
            throw e;
        }
    }

    public Producto modificarProducto(Usuario solicitante, String codigoProducto, String nuevoNombre,
                                      String nuevaDescripcion, double nuevoPrecioBase, int nuevaCategoriaId)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException,
                   ProductoNoEncontradoException, CategoriaNoEncontradaException {
        ControlPermisos.exigirGestionCatalogo(solicitante);
        Producto producto = buscarProductoPorCodigo(codigoProducto);
        Categoria nuevaCategoria = buscarCategoriaPorId(nuevaCategoriaId);
        if (!nuevaCategoria.isActiva()) {
            throw new DatosInvalidosException("La categoría seleccionada se encuentra inactiva.");
        }

        producto.setNombre(nuevoNombre);
        producto.setDescripcion(nuevaDescripcion);
        producto.setPrecioBase(nuevoPrecioBase);
        producto.setCategoria(nuevaCategoria);
        productoDAO.actualizar(producto);
        return producto;
    }

    public Producto aplicarDescuento(Usuario solicitante, String codigoProducto, double porcentaje)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, ProductoNoEncontradoException {
        ControlPermisos.exigirGestionCatalogo(solicitante);
        Producto producto = buscarProductoPorCodigo(codigoProducto);
        producto.aplicarDescuento(porcentaje);
        productoDAO.actualizar(producto);
        return producto;
    }

    public Producto cambiarEstadoProducto(Usuario solicitante, String codigoProducto, String nuevoEstado)
            throws SQLException, DatosInvalidosException, PermisoDenegadoException, ProductoNoEncontradoException {
        ControlPermisos.exigirGestionCatalogo(solicitante);
        Producto producto = buscarProductoPorCodigo(codigoProducto);
        producto.setEstado(nuevoEstado);
        productoDAO.actualizar(producto);
        return producto;
    }

    public Producto buscarProductoPorId(int id)
            throws SQLException, DatosInvalidosException, ProductoNoEncontradoException {
        Producto producto = productoDAO.buscarPorId(id);
        if (producto == null) {
            throw new ProductoNoEncontradoException("No se encontró el producto con ID: " + id);
        }
        return producto;
    }

    public Producto buscarProductoPorCodigo(String codigo)
            throws SQLException, DatosInvalidosException, ProductoNoEncontradoException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new DatosInvalidosException("El código del producto no puede estar vacío.");
        }
        Producto producto = productoDAO.buscarPorCodigo(codigo.trim());
        if (producto == null) {
            throw new ProductoNoEncontradoException("No se encontró ningún producto con el código: " + codigo);
        }
        return producto;
    }

    public List<Producto> listarTodosProductos() throws SQLException, DatosInvalidosException {
        return productoDAO.listarTodos();
    }

    public List<Producto> listarProductosDisponibles() throws SQLException, DatosInvalidosException {
        List<Producto> todos = productoDAO.listarTodos();
        List<Producto> disponibles = new ArrayList<>();
        for (Producto p : todos) {
            if (Producto.ESTADO_ACTIVO.equals(p.getEstado()) && p.getStock() > 0 && p.getCategoria().isActiva()) {
                disponibles.add(p);
            }
        }
        return disponibles;
    }

    public List<Producto> listarProductosPorCategoria(int categoriaId)
            throws SQLException, DatosInvalidosException, CategoriaNoEncontradaException {
        buscarCategoriaPorId(categoriaId);
        return productoDAO.listarPorCategoria(categoriaId);
    }

    public List<Producto> buscarProductosPorNombre(String texto)
            throws SQLException, DatosInvalidosException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new DatosInvalidosException("Debe ingresar un texto para buscar productos.");
        }
        return productoDAO.buscarPorNombre(texto.trim());
    }
}