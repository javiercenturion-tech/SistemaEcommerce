package dao;

public abstract class DAOFactory {

    public static final int MOTOR_SQLITE = 1;

    public static DAOFactory getDAOFactory() {
        return getDAOFactory(MOTOR_SQLITE);
    }

    public static DAOFactory getDAOFactory(int motor) {
        if (motor == MOTOR_SQLITE) {
            return new SQLiteDAOFactory();
        }
        throw new IllegalArgumentException("Motor de base de datos no soportado: " + motor);
    }

    public abstract CategoriaDAO getCategoriaDAO();

    public abstract UsuarioDAO getUsuarioDAO();

    public abstract ProductoDAO getProductoDAO();

    public abstract InventarioDAO getInventarioDAO();

    public abstract CarritoDAO getCarritoDAO();

    public abstract EnvioDAO getEnvioDAO();

    public abstract PagoDAO getPagoDAO();

    public abstract OrdenCompraDAO getOrdenCompraDAO();

    public abstract PostVentaDAO getPostVentaDAO();
}