package dao;

public class SQLiteDAOFactory extends DAOFactory {

    @Override
    public CategoriaDAO getCategoriaDAO() {
        return new CategoriaDAOImpl();
    }

    @Override
    public UsuarioDAO getUsuarioDAO() {
        return new UsuarioDAOImpl();
    }

    @Override
    public ProductoDAO getProductoDAO() {
        return new ProductoDAOImpl();
    }

    @Override
    public InventarioDAO getInventarioDAO() {
        return new InventarioDAOImpl();
    }

    @Override
    public CarritoDAO getCarritoDAO() {
        return new CarritoDAOImpl();
    }

    @Override
    public EnvioDAO getEnvioDAO() {
        return new EnvioDAOImpl();
    }

    @Override
    public PagoDAO getPagoDAO() {
        return new PagoDAOImpl();
    }

    @Override
    public OrdenCompraDAO getOrdenCompraDAO() {
        return new OrdenCompraDAOImpl();
    }

    @Override
    public PostVentaDAO getPostVentaDAO() {
        return new PostVentaDAOImpl();
    }
}