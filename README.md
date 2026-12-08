# AulaLab · Sistema de Gestión de Talleres Científicos

Aplicación de escritorio desarrollada en **Java 21**, **JavaFX** y **MySQL** para el registro, administración y cálculo de solicitudes de talleres científicos (**Química** y **Robótica**).

## Tecnologías utilizadas
* **Lenguaje:** Java 21
* **Interfaz Gráfica:** JavaFX 21 (FXML + CSS propio)
* **Gestión de dependencias:** Maven
* **Base de datos:** MySQL 8+ (JDBC con `PreparedStatement`)

## Arquitectura del proyecto
El proyecto sigue una separación por capas para mantener desacoplada la interfaz, la lógica de negocio y el acceso a datos:
* `cl.duoc.aulalab.model`: Entidades de dominio (`Institucion`, `ReservaTaller`, `TallerQuimica`, `TallerRobotica`) con herencia y cálculo polimórfico (`calcularValor()`).
* `cl.duoc.aulalab.db`: Gestión de conexión y cierre seguro de recursos JDBC (`ConexionBD`).
* `cl.duoc.aulalab.dao`: Interfaces DAO e implementaciones concretas para MySQL (`InstitucionMySqlDao`, `ReservaTallerMySqlDao`).
* `cl.duoc.aulalab.repository`: Lógica de negocio, validaciones de formato/rango, búsqueda sobrecargada y control de cupos activos (**Regla R3**: máximo 10 `TallerQuimica` y 8 `TallerRobotica` activas).
* `cl.duoc.aulalab.controller`: Controladores JavaFX (`PrincipalController`, `FormularioController`) con filtro en tiempo real por texto y tipo (**Variante I3**).

## Configuración y ejecución

### 1. Base de datos (MySQL)
1. Abre **MySQL Workbench** y ejecuta el script ubicado en `sql/aulalab.sql`. Esto creará la base de datos `aulalab_db`, las tablas `institucion` y `reserva_taller`, y los datos iniciales de prueba.
2. Crea el usuario dedicado para la aplicación ejecutando:
   ```sql
   CREATE USER IF NOT EXISTS 'aulalab_user'@'localhost' IDENTIFIED BY 'aulalab123';
   GRANT ALL PRIVILEGES ON aulalab_db.* TO 'aulalab_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

### 2. Ejecución de la aplicación
```bash
./mvnw javafx:run
```
*(O ejecutando `cl.duoc.aulalab.Launcher` desde IntelliJ IDEA).*