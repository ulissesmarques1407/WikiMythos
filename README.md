![Banner](assets/banner.jpeg)

# WikiMythos

El proyecto trata de desarrollar una aplicación que, utilizando la estructura Modelo-Vista-Controlador y la tecnología JDBC, realice consultas y modificaciones de relativa complejidad en una base de datos simple en MySQL; se ha planteado una miniwiki de la mitología griega, que abarque los principales personajes, lugares y sucesos específicamente de la Ilíada y la Odisea.

## Funciones

- **Búsqueda de personajes** por nombre (griego o latino), tipo y región.
- **Ficha de personaje:** datos, epítetos en griego, familia, aliados, rivales y eventos.
- **Árbol genealógico:** descendientes y antepasados de cada personaje.
- **Modo administrador:** alta de un evento con sus participantes, en una transacción.

Datos: 86 personajes, 25 regiones y 73 eventos, con citas de la traducción de Luis Segalá y Estalella.

## Tecnologías

Java 21 · JavaFX 21 (FXML) · JDBC (MySQL Connector/J) · MySQL 8 · Maven

## Requisitos

- JDK 21
- Maven 3.8 o superior (o IntelliJ IDEA, que incluye Maven)
- MySQL 8.0

## Instalación

### 1. Crear el usuario de MySQL

Una sola vez, como administrador (`sudo mysql` en Ubuntu):

```sql
CREATE USER 'wikimythos'@'localhost' IDENTIFIED BY 'tu_contraseña';
GRANT ALL PRIVILEGES ON wikimythos.* TO 'wikimythos'@'localhost';
SET PERSIST log_bin_trust_function_creators = 1;
```

La última línea permite crear los disparadores con un usuario sin el privilegio `SUPER`. Es necesaria cuando el *binary log* está activo, como en la instalación por defecto de MySQL 8 en Ubuntu.

### 2. Crear la base de datos

Desde la carpeta del proyecto, ejecutar los tres scripts **en este orden**:

```bash
mysql -u wikimythos -p < sql/01_ddl.sql
mysql -u wikimythos -p < sql/02_datos.sql
mysql -u wikimythos -p < sql/03_procedimientos.sql
```

`sql/consultas.sql` no se ejecuta: es el catálogo de todas las consultas de la aplicación.

### 3. Configurar la conexión

Copiar la plantilla y escribir la contraseña:

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

`db.properties` no se sube al repositorio (está en `.gitignore`).

### 4. Ejecutar la aplicación

```bash
mvn javafx:run
```

O desde IntelliJ IDEA: abrir la carpeta del proyecto y ejecutar la clase `wikimythos.App`.

## Estructura

```
├── docs/        diagramas, wireframes, pruebas y memoria
├── sql/         scripts de la base de datos
└── src/main/
    ├── java/wikimythos/
    │   ├── modelo/         entidades, DAO y conexión (todo el SQL)
    │   └── controlador/    un controlador por pantalla
    └── resources/wikimythos/vista/   un FXML por pantalla
```

## Documentación

- [Memoria del proyecto](docs/memoria.md)
- [Modelo entidad-relación](docs/01-modelo-er/modelo_er.md)
- [Modelo relacional y diccionario de datos](docs/02-modelo-relacional/modelo_relacional.md)
- [Casos de uso](docs/03-casos-de-uso/casos_de_uso.drawio.png)
- [Wireframes](docs/04-wireframes/wireframes.drawio)
- [Pruebas](docs/05-pruebas/pruebas.md)

## Autor

Ulisses Marques de Souza — 2.º de Desarrollo de Aplicaciones Multiplataforma (DAM)
