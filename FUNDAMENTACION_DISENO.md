# Fundamentación de Diseño

## 1. División en capas

Al empezar a armar el sistema vi que si ponía SQL o `Scanner` adentro de las clases del modelo o de la lógica, después se hacía muy difícil cambiar algo o encontrar dónde fallaba un dato. Por eso separé el proyecto en:

- **Consola (`ui`)**: lee lo que escribe el usuario, evita que el programa se corte si ponen letras en un campo numérico y muestra mensajes o errores.
- **Negocio (`service`)**: revisa permisos según el rol, valida reglas como que haya stock o que el carrito no esté vacío, y coordina las operaciones.
- **Persistencia (`dao` y `database`)**: se encarga de abrir la conexión, correr las sentencias con `PreparedStatement` y armar los objetos a partir de los resultados de SQLite.

## 2. Uso de POO y Java estándar

Traté de usar todo lo visto en clases, herencia, interfaces, `ArrayList`, `HashMap` y bucles comunes, etc.

- **Validaciones y excepciones**: puse controles en constructores y *setters* para que no se creen objetos con datos inválidos, lanzando excepciones propias cuando corresponde.
- **Herencia y polimorfismo**: `Producto` define la base común y se especializa en `ProductoFisico`, `ProductoDigital` y `ProductoImportado`, mientras que `Mostrable`, `Descontable` y `ProcesadorPago` permiten tratar distintos objetos desde una misma interfaz.

## 3. Base de datos y transacciones

En `ConexionBD` usé Singleton para centralizar el acceso a SQLite y activar `PRAGMA foreign_keys = ON` para respetar las relaciones entre tablas.

En procesos que tocan más de una tabla a la vez —como confirmar una compra, cancelar una orden o completar una devolución—, usé transacciones con `setAutoCommit(false)`, `commit()` y `rollback()`. La idea es que si algo falla a mitad de camino, no quede el stock descontado sin orden o la orden guardada sin su movimiento de inventario.