package service;

import exceptions.PermisoDenegadoException;
import model.Rol;
import model.Usuario;

public class ControlPermisos {

    public static void validarSesionActiva(Usuario usuario) throws PermisoDenegadoException {
        if (usuario == null) {
            throw new PermisoDenegadoException("Debe iniciar sesión para realizar esta operación.");
        }
        if (!usuario.isActivo()) {
            throw new PermisoDenegadoException("La cuenta del usuario se encuentra inactiva.");
        }
        if (usuario.getRol() == null) {
            throw new PermisoDenegadoException("El usuario no posee un rol asignado.");
        }
    }

    public static boolean tieneRol(Usuario usuario, String nombreRol) {
        if (usuario == null || !usuario.isActivo() || usuario.getRol() == null || nombreRol == null) {
            return false;
        }
        return nombreRol.equalsIgnoreCase(usuario.getRol().getNombre());
    }

    public static boolean esAdministrador(Usuario usuario) {
        return tieneRol(usuario, Rol.ADMINISTRADOR);
    }

    public static boolean esCliente(Usuario usuario) {
        return tieneRol(usuario, Rol.CLIENTE);
    }

    public static boolean esOperadorVentas(Usuario usuario) {
        return tieneRol(usuario, Rol.OPERADOR_VENTAS);
    }

    public static boolean esResponsableLogistica(Usuario usuario) {
        return tieneRol(usuario, Rol.RESPONSABLE_LOGISTICA);
    }

    public static void exigirAdministrador(Usuario usuario) throws PermisoDenegadoException {
        validarSesionActiva(usuario);
        if (!esAdministrador(usuario)) {
            throw new PermisoDenegadoException("Acceso denegado: se requiere rol Administrador.");
        }
    }

    public static void exigirGestionCatalogo(Usuario usuario) throws PermisoDenegadoException {
        validarSesionActiva(usuario);
        if (!esAdministrador(usuario) && !esOperadorVentas(usuario)) {
            throw new PermisoDenegadoException(
                    "Acceso denegado: se requiere rol Administrador u Operador de Ventas.");
        }
    }

    public static void exigirGestionVentas(Usuario usuario) throws PermisoDenegadoException {
        validarSesionActiva(usuario);
        if (!esAdministrador(usuario) && !esOperadorVentas(usuario)) {
            throw new PermisoDenegadoException(
                    "Acceso denegado: se requiere rol Administrador u Operador de Ventas.");
        }
    }

    public static void exigirGestionInventarioYLogistica(Usuario usuario) throws PermisoDenegadoException {
        validarSesionActiva(usuario);
        if (!esAdministrador(usuario) && !esResponsableLogistica(usuario)) {
            throw new PermisoDenegadoException(
                    "Acceso denegado: se requiere rol Administrador o Responsable de Logística.");
        }
    }

    public static void exigirPropietarioOStaffVentas(Usuario usuario, int usuarioPropietarioId)
            throws PermisoDenegadoException {
        validarSesionActiva(usuario);
        if (usuario.getId() == usuarioPropietarioId) {
            return;
        }
        if (esAdministrador(usuario) || esOperadorVentas(usuario)) {
            return;
        }
        throw new PermisoDenegadoException(
                "Acceso denegado: no tiene permisos para acceder a registros de otro usuario.");
    }
}