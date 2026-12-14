# Sistema de Comercio Electrónico

Este proyecto es una aplicación de consola hecha en **Java** con base de datos **SQLite**. La idea fue organizar el código por capas y aplicar los temas y patrones que fuimos viendo en clase.

## Cómo está organizado el proyecto

Separé el código en paquetes según lo que hace cada parte:

- `model`: las clases del dominio (usuarios, roles, categorías, productos físicos, digitales e importados, carrito, envíos, pagos, órdenes, devoluciones, reclamos y calificaciones).
- `interfaces`: las interfaces (`Mostrable`, `Descontable`, `ProcesadorPago`) para darle comportamientos comunes a distintas clases.
- `exceptions`: excepciones propias para validar datos, stock, pagos, permisos y búsquedas sin mezclar errores con códigos numéricos.
- `database`: la conexión a SQLite (`ConexionBD`) y la creación automática de tablas y datos iniciales (`InicializadorBD`).
- `dao`: las interfaces y clases que hablan con la base de datos usando JDBC, junto con `DAOFactory` y `SQLiteDAOFactory`.
- `service`: las reglas del negocio, validación de roles (`ControlPermisos`), creación de productos (`ProductoFactory`), compras, inventario, post-venta y reportes.
- `ui`: la interacción por consola (`LecturaConsola`), los submenús (`MenuGestionSistema`, `MenuComprasYPostVenta`) y `Main`.

## Patrones que apliqué

- **Singleton** en `ConexionBD`: para manejar una sola conexión a SQLite y controlar transacciones (`commit` y `rollback`).
- **DAO y Factory**: para no meter consultas SQL adentro de los servicios ni de los menús y obtener los DAOs desde una fábrica.
- **Factory Method** en `ProductoFactory`: para crear los distintos tipos de productos según lo que se elija.
- **Strategy** en los pagos: para tener las 5 formas de pago separadas y que `Pago` trabaje con ellas a través de `ProcesadorPago`.

## Usuarios iniciales para probar

Cuando se crea la base por primera vez, se cargan estos usuarios de prueba:

| Rol | Email | Contraseña |
| :--- | :--- | :--- |
| Administrador | `admin@ecommerce.com` | `admin123` |
| Operador de Ventas | `ventas@ecommerce.com` | `ventas123` |
| Responsable de Logística | `logistica@ecommerce.com` | `logistica123` |
| Cliente | `cliente@ecommerce.com` | `cliente123` |

## Cómo correrlo

1. Abrir el proyecto en Eclipse.
2. Ejecutar `ui.Main` como *Java Application*.
3. Navegar por el menú principal (opciones `0` a `13`) desde la consola.


## URL de GitHub: 

https://github.com/javiercenturion-tech/SistemaEcommerce.git