package dao;

import java.sql.SQLException;
import java.util.List;
import exceptions.DatosInvalidosException;
import model.Calificacion;
import model.Devolucion;
import model.Reclamo;

public interface PostVentaDAO {

    void guardarDevolucion(Devolucion devolucion) throws SQLException, DatosInvalidosException;

    void actualizarDevolucion(Devolucion devolucion) throws SQLException, DatosInvalidosException;

    Devolucion buscarDevolucionPorId(int id) throws SQLException, DatosInvalidosException;

    List<Devolucion> listarDevoluciones() throws SQLException, DatosInvalidosException;

    List<Devolucion> listarDevolucionesPorUsuario(int usuarioId) throws SQLException, DatosInvalidosException;

    void guardarReclamo(Reclamo reclamo) throws SQLException, DatosInvalidosException;

    void actualizarReclamo(Reclamo reclamo) throws SQLException, DatosInvalidosException;

    Reclamo buscarReclamoPorId(int id) throws SQLException, DatosInvalidosException;

    List<Reclamo> listarReclamos() throws SQLException, DatosInvalidosException;

    List<Reclamo> listarReclamosPorUsuario(int usuarioId) throws SQLException, DatosInvalidosException;

    void guardarCalificacion(Calificacion calificacion) throws SQLException, DatosInvalidosException;

    List<Calificacion> listarCalificacionesPorProducto(int productoId) throws SQLException, DatosInvalidosException;

    List<Calificacion> listarTodasCalificaciones() throws SQLException, DatosInvalidosException;
}