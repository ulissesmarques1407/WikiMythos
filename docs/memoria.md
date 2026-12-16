![Banner](../assets/banner.jpeg)

# Memoria del proyecto — WikiMythos

Aplicación de escritorio en **Java + JavaFX** con el patrón **Modelo-Vista-Controlador**. Usa **JDBC** para trabajar con una base de datos **MySQL 8** sobre los personajes de la *Ilíada* y la *Odisea*.

## Índice

1. [1.a Definición del problema](#1a-definición-del-problema)
2. [2.c Casos de uso](#2c-casos-de-uso)
3. [3.a.ii Wireframes](#3aii-wireframes)
4. [3.b.i Modelo entidad-relación](#3bi-modelo-entidad-relación)
5. [3.b.ii Modelo relacional](#3bii-modelo-relacional)
6. [4.d Control de versiones](#4d-control-de-versiones)
7. [5.a Estructura y organización del proyecto](#5a-estructura-y-organización-del-proyecto)
8. [5.b Funcionamiento básico de la aplicación](#5b-funcionamiento-básico-de-la-aplicación)
9. [5.c Implementación del diseño de datos](#5c-implementación-del-diseño-de-datos)
10. [Limitaciones y trabajo futuro](#limitaciones-y-trabajo-futuro)

---

## 1.a Definición del problema

### Qué es WikiMythos

Una mini wiki de mitología griega. Reúne los personajes, los lugares y los sucesos principales de la *Ilíada* y de la *Odisea*. El usuario puede:

- buscar personajes por nombre, tipo y región;
- ver la ficha completa de un personaje: datos, epítetos, familia, aliados, rivales y eventos;
- ver el árbol genealógico de un personaje, hacia sus descendientes o hacia sus antepasados;
- en modo administrador, registrar un evento nuevo con sus participantes.

### Alcance

- **Solo dos obras:** la *Ilíada* y la *Odisea*. El primer borrador incluía la *Teogonía* de Hesíodo, pero se eliminó por tres razones: contradice a Homero en varias genealogías, no tiene cantos y aumentaba mucho el volumen de datos.
- **Una muestra controlada**, no las obras completas: 86 personajes (21 dioses, 58 mortales y 7 criaturas), 25 regiones y 73 eventos (32 de la *Ilíada* y 41 de la *Odisea*). Se eligieron los pasajes más estudiados y comentados de las dos obras, con ayuda de inteligencia artificial.
- **71 de los 73 eventos** incluyen una cita literal de la traducción de Luis Segalá y Estalella.También con ayuda de Claude.

### Requisitos del enunciado y dónde se cumplen

| Requisito | Dónde se cumple |
|---|---|
| Base de datos de complejidad media | 9 tablas, 2 relaciones reflexivas N:M, 1 relación simétrica, 1 entidad débil, 1 clave ajena circular |
| Modelo-Vista-Controlador | Paquetes `modelo`, `controlador` y carpeta `vista` (apartado 5.a) |
| Wireframes de todas las interfaces | 11 páginas en `docs/04-wireframes/` (apartado 3.a.ii) |
| Todas las consultas necesarias | `sql/consultas.sql`: 32 consultas de las 10 pantallas |
| Al menos 3 pantallas implementadas | 4 pantallas: 1, 2, 3 y 9 (además de la parte mínima de la 7) |
| Consultas | Ficha de personaje (Q2.1–Q2.8) |
| Consultas preparadas | Todos los DAO; en especial, la búsqueda con filtros (Q1.1) |
| Procedimientos | Árbol genealógico (`sp_descendientes`, `sp_antepasados`) |
| Transacciones | Alta de evento en Java y `sp_borrar_personaje` en SQL |
| GitHub, ramas y pull requests | Apartado 4.d |

### Tecnologías

| Uso | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Interfaz | JavaFX 21 (FXML) |
| Acceso a datos | JDBC con MySQL|
| Base de datos | MySQL 8.0 |
| Construcción | Maven |
| Control de versiones | Git y GitHub |
| Diagramas | draw.io |

---

## 2.c Casos de uso

![Diagrama de casos de uso](03-casos-de-uso/casos_de_uso.drawio.png)

### Actores

- **Visitante:** consulta la información.
- **Administrador:** hace todo lo que hace el visitante (generalización: la flecha con punta hueca) y, además, gestiona los datos.

### Casos de uso
Divididos según Caso de Uso, Agente(usuario o admin), la pantalla en que sucede, y su estado(implementado o diseñado)

| N.º | Caso de uso | Actor | Pantalla | Estado |
|---|---|---|---|---|
| 1 | Buscar personajes | Visitante | 1 | ✔ Implementado |
| 2 | Ver ficha de personaje | Visitante | 2 | ✔ Implementado |
| 3 | Ver árbol genealógico | Visitante | 3 | ✔ Implementado |
| 4 | Consultar eventos | Visitante | 4 | Diseñado |
| 5 | Ver ficha de evento | Visitante | 5 | Diseñado |
| 6 | Consultar regiones | Visitante | 6 | Diseñado |
| 7 | Activar modo administrador | Administrador | 7 | ✔ Implementado |
| 8 | Gestionar personajes | Administrador | 7, 8 | Diseñado |
| 9 | Gestionar eventos | Administrador | 9 | ✔ Implementado (alta) |
| 10 | Registrar relaciones | Administrador | 10 | Diseñado |

"Diseñado" significa que el caso de uso tiene su wireframe y sus consultas en el catálogo, pero no tiene código Java. Sería una opción de trabajo futuro. 

### Relaciones entre casos de uso

- **«extend»: Ver árbol genealógico → Ver ficha de personaje.** El árbol es una ampliación **opcional** de la ficha: el usuario lo abre desde la ficha si quiere.
- **«include»: Gestionar personajes, Gestionar eventos y Registrar relaciones → Activar modo administrador.** Los tres casos **siempre** necesitan el modo administrador activo.

### Decisión: modo administrador sin autenticación

La aplicación no tiene inicio de sesión. Un botón activa el "modo administrador". **La autenticación queda como trabajo futuro.**

---

## 3.a.ii Wireframes

Los wireframes están en `docs/04-wireframes/wireframes.drawio`: un archivo de draw.io con **11 páginas**, uno por pantalla.

| Página | Pantalla | Caso de uso | Implementada |
|---|---|---|---|
| 0 | Mapa de navegación | — | — |
| 1 | Personajes: búsqueda y tabla | 1, 7 | ✔ |
| 2 | Ficha de personaje | 2 | ✔ |
| 3 | Árbol genealógico | 3 | ✔ |
| 4 | Eventos: filtros y tabla | 4 | — |
| 5 | Ficha de evento | 5 | — |
| 6 | Regiones | 6 | — |
| 7 | Administración | 7–10 | Parte mínima |
| 8 | Formulario de personaje | 8 | — |
| 9 | Formulario de evento | 9 | ✔ |
| 10 | Registrar relación | 10 | — |

### Decisiones de diseño de la interfaz

- **Se diseña una ventana principal con distintas pestañas, un Tabpane. En ella Personajes Eventos Regiones y Administración. 
- **La ventana principal es imutable: se permiten múñltiples fichas abiertas concomitantemente.
- **Para los datos jerárquicos se usa TreeView.
- **No se utilizan librerías externas; controles estándar de JavaFX:** 
- **Modo administrador con una casilla:**

Las capturas de la aplicación están documentadas: se puede comparar cada una con su wireframe.

---

## 3.b.i Modelo entidad-relación

![Modelo entidad-relación](01-modelo-er/WikiMythos.drawio.png)

Explicación completa de cada entidad, relación y cardinalidad está en [`../../Escritorio/tito++/memoria/docs/01-modelo-er/modelo_er.md`](../../Escritorio/tito++/memoria/docs/01-modelo-er/modelo_er.md). Boceto a mano en `01-modelo-er/boceto_modelo_er.jpeg`.

### Entidades

| Entidad | Tipo | Atributos principales |
|---|---|---|
| Personaje | Fuerte | id, nombre griego, nombre latino, tipo, género, descripción |
| Epíteto | **Débil** (de Personaje) | original (clave parcial), en español |
| Obra | Fuerte | id, título |
| Evento | Fuerte | id, título, canto, descripción, tipo |
| Región | Fuerte | id, nombre, bando, pueblo |

### Relaciones

| Relación | Entidades | Cardinalidad | Particularidad |
|---|---|---|---|
| TIENE | Personaje – Epíteto | 1:N | Identificativa |
| ES_PROGENITOR | Personaje – Personaje | N:M | Reflexiva, con roles (progenitor, hijo) |
| COLABORA | Personaje – Personaje | N:M | Reflexiva y asimétrica (dios → mortal) |
| LUCHA | Personaje – Personaje | N:M | Reflexiva y **simétrica** |
| PARTICIPA | Personaje – Evento | N:M | — |
| CONTIENE | Obra – Evento | 1:N | — |
| OCURRE_EN | Región – Evento | 1:N | Un evento ocurre en una sola región o en ninguna |
| PERTENECE | Región – Personaje | 1:N | Los dioses no tienen región |
| LIDERA | Personaje – Región | 1:N | El jefe del pueblo **en las obras** |

### Decisiones de diseño
Algunas decisiones del diseño.
1. **Sin jerarquía ES UN.** Dios, mortal y criatura son valores del atributo `tipo`. Los subtipos no tienen atributos ni relaciones propias.
2. **"Semidiós" es un atributo derivado:** un mortal con un progenitor de tipo dios como mínimo. No se guarda: se calcula con una consulta. Con los datos actuales, los semidioses son Aquiles, Eneas, Helena y Sarpedón. Una distinción importante - Polifemo, hijo de Poseidón, **no** es semidiós porque es una creatura.
3. **Bando y pueblo son atributos de Región.** El bando de un personaje se deduce de su región. Argivos y dánaos son sinónimos de aqueos, no bandos diferentes.
4. **Un evento ocurre en un solo lugar.** Un pasaje largo se dividirá en eventos menores.
5. **El canto de un evento es el canto donde se narra.** Por ejemplo, el caballo de Troya pertenece a la *Odisea*, canto VIII, porque Demódoco lo canta allí.
6. **LIDERA es el jefe del pueblo en las obras:** Ftía → Aquiles, no su padre Peleo.
7. **LUCHA guarda el par, no cada combate:** Héctor y Áyax luchan dos veces, pero hay una sola fila.
8. **Las obras de un personaje se deducen** (PARTICIPA → Evento → Obra). Una relación directa sería una redundancia.

### Restricciones semánticas
Restriciones.
| N.º | Regla | Mecanismo |
|---|---|---|
| R1 | Un personaje no es progenitor de sí mismo | `CHECK` |
| R2 | LUCHA guarda cada par una vez, con el id menor primero | `CHECK` + procedimiento que ordena los id |
| R3 | En COLABORA, el colaborador es un dios y el beneficiario un mortal | Disparadores |
| R4 | El canto está entre 1 y 24 | `CHECK` |
| R5 | El bando es aqueos, troyanos o nulo | `ENUM` |

---

## 3.b.ii Modelo relacional

![Modelo relacional](02-modelo-relacional/modelo_relacional.drawio.png)

El diccionario de datos completo está en [`../../Escritorio/tito++/memoria/docs/02-modelo-relacional/modelo_relacional.md`](../../Escritorio/tito++/memoria/docs/02-modelo-relacional/modelo_relacional.md).

### Paso del modelo E-R a tablas

- Una **entidad** es una **tabla**: `obra`, `region`, `personaje`, `epiteto` y `evento`.
- **Epíteto**, entidad **débil**: su clave es la del personaje más el texto original.
- Las relaciones **1:N** no crean tablas: son una clave ajena en el lado N (por ejemplo, `evento.id_obra`).
- Las relaciones **N:M** crean una tabla: `participa`, `es_progenitor`, `colabora` y `lucha`.
- En las relaciones **reflexivas**, las dos columnas apuntan a `personaje` y tienen el nombre del rol: `id_progenitor` e `id_hijo`.

**Resultado: 9 tablas** (5 de entidades y 4 de relaciones N:M).

### Normalización

- **1FN:** todos los campos tienen un solo valor. Los epítetos, que pueden ser varios por personaje, tienen su propia tabla.
- **2FN:** la única tabla con una clave compuesta y otros campos es `epiteto`, y `en_espanol` depende de la clave completa.
- **3FN, con una excepción controlada:** en `region`, el pueblo determina el bando. Si dos regiones tuvieran el mismo pueblo, el bando se repetiría. Se acepta esta desnormalización: pocas regiones y una tabla `pueblo` complicaría el modelo innecesariamente.

### Dos problemas de MySQL y su solución

1. **MySQL no permite un `CHECK` en una columna con `ON DELETE CASCADE`.** Por eso `es_progenitor` y `lucha` no tienen `CASCADE`. Consecuencia: para borrar un personaje **hay que borrar antes sus filas en esas dos tablas**. Lo hace el procedimiento `sp_borrar_personaje`, dentro de una transacción.
2. **Clave ajena circular:** `personaje` apunta a `region` (PERTENECE), y `region` apunta a `personaje` (LIDERA). El script crea `region` sin la clave ajena del líder, después `personaje`, y al final añade la clave con `ALTER TABLE`. Los datos siguen el mismo orden: regiones sin líder → personajes → `UPDATE` de los líderes.

---

## 4.d Control de versiones

### Ramas

El proyecto usa un modelo **Git Flow simplificado**:

| Rama | Función |
|---|---|
| `main` | Versión estable. Entrega final. |
| `develop` | Integración: aquí se unen todas las ramas de trabajo. Es la **rama por defecto** del repositorio. |
| Ramas de trabajo | Una por tarea, siempre. Nacen de `develop` y vuelven a `develop` con un pull request. |

**Prefijos de las ramas de trabajo:**

| Prefijo | Uso | Ejemplos |
|---|---|---|
| `../../Escritorio/tito++/memoria/docs` | Documentación y diagramas | `docs/modelo-er`, `docs/wireframes` |
| `sql/` | Scripts de la base de datos | `sql/ddl`, `sql/procedimientos` |
| `feature/` | Una pantalla completa (modelo + vista + controlador) | `feature/busqueda-personajes` |
| `fix/` | Una corrección después de un merge | `fix/gitignore`, `fix/vistas-intercambiadas` |
| `test/` | Pruebas | `test/pruebas` |

El patrón MVC está en las **carpetas** del código, no en las ramas: cada rama `feature/` contiene una pantalla completa.

### Ciclo de trabajo de cada rama

1. `git switch develop` y `git pull`: partir de la versión más reciente.
2. `git switch -c <rama>`: crear la rama.
3. Trabajo y commits.
4. `git push`: subir la rama.
5. Pull request con base `develop`, con un *merge commit* y `Closes #n`.
6. Borrar la rama, local y remota.

### Protección de ramas

`main` y `develop` tienen un *ruleset* de GitHub:
- solo aceptan cambios a través de un pull request;
- no aceptan `force push`;
- no se pueden borrar.

### Issues y Milestone

Cada etapa tiene una **issue** con una lista de tareas, dentro del Milestone **"Entrega del proyecto"**. Se entrega el proyecto mucho después de la fecha establecida. Cada pull request cierra su issue con `Closes #n`.

**Lección aprendida:** `Closes #n` solo cierra la issue cuando el PR se une a la **rama por defecto**. Al principio, la rama por defecto era `main` y los PR iban a `develop`, así que las issues no se cerraban solas. La solución fue cambiar la rama por defecto a `develop`. Las issues anteriores se cerraron a mano, con un comentario que enlaza su PR.

### Historial de pull requests

| PR | Rama | Contenido |
|---|---|---|
| #2 | `docs/modelo-er` | Modelo entidad-relación |
| #4 | `docs/modelo-relacional` | Modelo relacional y diccionario de datos |
| #6 | `sql/ddl` | Script de creación de la base de datos |
| #7 | `sql/datos` | Datos de prueba con las citas de Segalá |
| #8 | `docs/casos-de-uso` | Diagrama de casos de uso |
| #9 | `docs/wireframes` | Wireframes |
| #11 | `sql/consultas` | Catálogo de consultas |
| #12 | `fix/gitignore` | Reglas de `.gitignore` |
| #16 | `sql/procedimientos` | Disparadores, procedimientos y vista |
| #17, #18 | `docs/banner`, `ulissesmarques1407-patch-1` | Banner del README |
| #19 | `feature/mvc-base` | Base MVC con JDBC |
| #21 | `feature/busqueda-personajes` | Pantalla 1 |
| #22 | `feature/ficha-personaje` | Pantalla 2 |
| #24 | `feature/arbol-genealogico` | Pantalla 3 |
| #26 | `feature/alta-evento` | Pantallas 7 (parte mínima) y 9 |
| #27 | `fix/vistas-intercambiadas` | Corrección de dos vistas |
| #29 | `test/pruebas` | Documento de pruebas |

### Seguridad: datos que no van al repositorio

La contraseña de MySQL está en `src/main/resources/db.properties`. `.gitignore` excluye ese archivo. El repositorio incluye `db.properties.example`, una plantilla sin contraseña. `.gitignore` también excluye la carpeta de compilación (`target/`) y la configuración del IDE (`.idea/`).

### Un caso real: la rama `fix/vistas-intercambiadas`

Durante la pantalla 9, el contenido nuevo de `principal.fxml` se pegó por error dentro de `ficha.fxml`, y `principal.fxml` se quedó con su versión antigua. Los dos archivos llegaron así a `develop` con el PR #26. El resultado fue un error al abrir cualquier ficha (`ClassCastException`): `ficha.fxml` declaraba el controlador de la ventana principal. Un `git restore` desde `develop` no servía, porque `develop` ya contenía el error.

La solución fue una rama `fix/`:
1. se copió el contenido de `ficha.fxml` a `principal.fxml`, su sitio correcto;
2. se recuperó la ficha buena del commit `18b2070` (el merge de la pantalla 3) con `git restore --source=18b2070`;
3. se comprobó el controlador de cada FXML y la corrección se unió con el PR #27.

El caso muestra dos ideas del control de versiones: las ramas `fix/` corrigen errores después de un merge, y el historial de Git permite recuperar un archivo tal como estaba en **cualquier** commit anterior.

---

## 5.a Estructura y organización del proyecto

### Repositorio

```
WikiMythos/
├── README.md
├── pom.xml                        configuración de Maven
├── .gitignore
├── assets/                        banner del README
├── docs/
│   ├── 01-modelo-er/              diagrama E-R y su explicación
│   ├── 02-modelo-relacional/      diagrama relacional y diccionario de datos
│   ├── 03-casos-de-uso/           diagrama de casos de uso
│   ├── 04-wireframes/             wireframes (draw.io, 11 páginas)
│   ├── 05-pruebas/                documento de pruebas
│   ├── 06-capturas/               capturas de la aplicación
│   └── memoria.md                 este documento
├── sql/
│   ├── 01_ddl.sql                 crea la base de datos y las tablas
│   ├── 02_datos.sql               carga los datos de prueba
│   ├── 03_procedimientos.sql      disparadores, procedimientos y vista
│   └── consultas.sql              catálogo de consultas (no se ejecuta entero)
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── wikimythos/
    │       ├── App.java
    │       ├── modelo/
    │       └── controlador/
    └── resources/
        ├── db.properties.example
        └── wikimythos/vista/      archivos FXML
```

**Convenciones:**
- las carpetas de `../../Escritorio/tito++/memoria/docs` están numeradas por etapa;
- los scripts SQL están numerados por **orden de ejecución**. `consultas.sql` no tiene número porque no se ejecuta: es un catálogo con parámetros `?` y llamadas a procedimientos.

### El patrón MVC

| Capa | Ubicación | Contenido | Responsabilidad |
|---|---|---|---|
| **Modelo** | `wikimythos.modelo` | Entidades (`Personaje`, `Region`, `Obra`, `Evento`, `Epiteto`, `Vinculo`), DAO y `ConexionBD` | Los datos y **todo** el SQL |
| **Vista** | `resources/wikimythos/vista` | Un FXML por pantalla | Lo que ve el usuario. No contiene lógica. |
| **Controlador** | `wikimythos.controlador` | Un controlador por FXML | Une la vista con el modelo |

**Regla principal:** un controlador **nunca** escribe SQL. Pide los datos a un DAO (*Data Access Object*), y el DAO es la única clase que conoce las tablas.

| DAO | Tablas | Consultas |
|---|---|---|
| `PersonajeDAO` | `personaje`, `epiteto`, `es_progenitor`, `colabora`, `lucha` | Q1.1, Q2.1–Q2.7 |
| `RegionDAO` | `region` | Q1.2 |
| `ObraDAO` | `obra` | Q4.2 |
| `EventoDAO` | `evento`, `participa` | Q2.8, Q9.2 |
| `ArbolDAO` | Procedimientos | `sp_descendientes`, `sp_antepasados` |

### Configuración

- **`pom.xml`:** Java 21 y tres dependencias: `javafx-controls`, `javafx-fxml` y `mysql-connector-j`.
- **`module-info.java`:** declara los módulos que usa la aplicación (`javafx.controls`, `javafx.fxml`, `java.sql`). Además, **abre** dos paquetes para la reflexión: `controlador` a FXML (crea los controladores y rellena los campos `@FXML`) y `modelo` a `javafx.base` (las tablas leen los *getters* con `PropertyValueFactory`).
- **`db.properties`:** URL, usuario y contraseña de MySQL. `ConexionBD` lo lee la primera vez que necesita una conexión.

---

## 5.b Funcionamiento básico de la aplicación

### Instalación

1. Crear el usuario de MySQL (una sola vez, con `sudo mysql`):
   ```sql
   CREATE USER 'wikimythos'@'localhost' IDENTIFIED BY 'tu_contraseña';
   GRANT ALL PRIVILEGES ON wikimythos.* TO 'wikimythos'@'localhost';
   SET PERSIST log_bin_trust_function_creators = 1;
   ```
   La última línea permite crear disparadores con un usuario sin el privilegio `SUPER` cuando el *binary log* está activo, como en la instalación por defecto de MySQL 8 en Ubuntu. Esta protección solo importa en servidores replicados.
2. Ejecutar los scripts en orden:
   ```bash
   mysql -u wikimythos -p < sql/01_ddl.sql
   mysql -u wikimythos -p < sql/02_datos.sql
   mysql -u wikimythos -p < sql/03_procedimientos.sql
   ```
3. Copiar `src/main/resources/db.properties.example` como `db.properties` y escribir la contraseña.
4. Ejecutar la aplicación: desde IntelliJ (clase `App`) o con `mvn javafx:run`.

### Navegación

```
Ventana principal (pestañas)
├── Personajes ──► Ficha de personaje ──► Árbol genealógico
└── [Modo administrador] Administración ──► Formulario de evento
```

### Pantalla 1: búsqueda de personajes

![Pantalla 1](../../Escritorio/tito++/memoria/docs/06-capturas/pantalla1-busqueda.png)

- Tres filtros opcionales: nombre (griego o latino), tipo y región. Un filtro vacío no limita el resultado.
- La búsqueda no distingue tildes: "ayax" encuentra a los dos Áyax.
- "Ver ficha", o un doble clic en una fila, abre la ficha.
- **Técnica:** consulta preparada con 7 parámetros (Q1.1).

### Pantalla 2: ficha de personaje

![Pantalla 2](../../Escritorio/tito++/memoria/docs/06-capturas/pantalla2-ficha.png)

- Datos del personaje, con "(semidiós)" cuando corresponde.
- Epítetos en griego con su traducción.
- Progenitores e hijos con su tipo; colaboraciones en los dos sentidos; rivales; eventos.
- **Técnica:** ocho consultas con `JOIN`, `LEFT JOIN`, `EXISTS`, `UNION ALL` y `CASE` (Q2.1–Q2.8).

### Pantalla 3: árbol genealógico

![Pantalla 3](../../Escritorio/tito++/memoria/docs/06-capturas/pantalla3-arbol.png)

- Se abre desde la ficha. Dos modos: descendientes y antepasados.
- **Técnica:** llamada a procedimientos almacenados con `CallableStatement`. Los procedimientos usan una consulta recursiva (`WITH RECURSIVE`) y devuelven una lista de vínculos. El controlador construye el árbol con un método recursivo.

### Pantalla 7: administración (parte mínima)

![Pantalla 7](../../Escritorio/tito++/memoria/docs/06-capturas/pantalla7-administracion.png)

- La casilla "Modo administrador" muestra u oculta esta pestaña.
- Solo "Nuevo evento" está implementado. Los otros botones aparecen desactivados, con una nota que lo explica.

### Pantalla 9: alta de evento

![Pantalla 9](../../Escritorio/tito++/memoria/docs/06-capturas/pantalla9-alta-evento.png)

- Formulario modal: título, obra, canto (1–24), tipo, región y cita o descripción.
- Los participantes se eligen con los botones → y ←.
- "Guardar" valida los campos obligatorios y muestra todos los errores juntos.
- **Técnica:** transacción en Java. El evento y sus participantes se guardan todos o ninguno.

---

## 5.c Implementación del diseño de datos

### Script de creación (`01_ddl.sql`)

- Todas las tablas usan el motor **InnoDB** (necesario para las claves ajenas y las transacciones) y el juego de caracteres **utf8mb4**, porque hay texto en griego.
- La intercalación **`utf8mb4_0900_ai_ci`** hace que las búsquedas no distingan tildes ni mayúsculas (*accent-insensitive*, *case-insensitive*).
- Todas las restricciones tienen nombre: `pk_…`, `fk_…`, `uq_…` y `chk_…`. Así los mensajes de error indican qué regla se ha incumplido.
- El script empieza con `DROP DATABASE IF EXISTS`: se puede ejecutar varias veces.

### Datos de prueba (`02_datos.sql`)

| Tabla | Filas |
|---|---|
| personaje | 86 (21 dioses, 58 mortales, 7 criaturas) |
| region | 25 (16 con líder) |
| obra | 2 |
| evento | 73 (32 de la *Ilíada*, 41 de la *Odisea*) |
| participa | 217 |
| es_progenitor | 45 |
| colabora | 19 |
| lucha | 19 |
| epiteto | 23 |

- Toda la carga es **una sola transacción**: si una línea falla, no se guarda nada.
- 10 personajes no participan en ningún evento: solo aparecen en las genealogías. Es el ejemplo del mínimo 0 de PARTICIPA.

**Fuente de las citas y sus límites.** 71 eventos incluyen un fragmento de la traducción de **Luis Segalá y Estalella** (*Ilíada* 1908, *Odisea* 1910), en dominio público. Hay que declarar estos límites:
1. La fuente es una **edición digital** de Segalá con los nombres en forma griega (Odiseo, Atenea, Zeus), no la impresión original.
2. La ortografía está modernizada.
3. Las referencias de verso, por ejemplo "(Il. I, 225)", son **aproximadas**: siguen la numeración del original griego.
4. Muchas citas unen 2 o 3 fragmentos con "[…]".
5. Tres citas conviene revisarlas: el evento 68 (Iro) empieza a mitad de frase, el 43 (incursión nocturna) une fragmentos separados y el 17 (juegos) solo describe los premios.

Dos eventos mantienen una descripción en lugar de una cita: el Catálogo de las naves (es una lista de nombres) y el duelo de Paris y Menelao.

### Catálogo de consultas (`consultas.sql`)

El catálogo tiene **32 consultas** con identificador: todas las que necesitan las 10 pantallas, más 3 consultas adicionales para la defensa. Las marcadas como *implementada* son las que ejecuta el código Java.

| Pantalla | Consultas | Técnica destacada |
|---|---|---|
| 1 | Q1.1, Q1.2 | Filtros opcionales con `(? IS NULL OR …)` y `LIKE` |
| 2 | Q2.1–Q2.8 | `LEFT JOIN`, `EXISTS`, `UNION ALL`, `CASE` |
| 3 | Q3.1, Q3.2 | `WITH RECURSIVE`, con un límite de 10 niveles contra los ciclos |
| 4–6 | Q4.1–Q6.2 | Filtros y `LEFT JOIN` |
| 7–10 | Q7.1–Q10.4 | `INSERT`, `UPDATE`, transacción y `CALL` |
| Adicionales | QA.1–QA.3 | `GROUP BY`, `COUNT`, `LIMIT` |

**El patrón de los filtros opcionales** (Q1.1):
```sql
AND (? IS NULL OR p.tipo = ?)
```
El mismo valor va a los dos `?`. Si es `NULL`, la primera condición es verdadera y el filtro no limita nada. Así una sola consulta sirve para todas las combinaciones de filtros.

**La relación simétrica** (Q2.7): LUCHA guarda cada par una vez, con el id menor primero. Para obtener "el otro personaje" desde cualquiera de los dos lados, la consulta usa un `CASE`:
```sql
CASE WHEN l.id_personaje_a = ? THEN l.id_personaje_b ELSE l.id_personaje_a END
```

### Procedimientos, disparadores y vista (`03_procedimientos.sql`)

| Objeto | Tipo | Qué hace |
|---|---|---|
| `trg_colabora_bi` | Disparador `BEFORE INSERT` | R3: con `SIGNAL SQLSTATE '45000'`, rechaza un colaborador que no es dios o un beneficiario que no es mortal |
| `trg_colabora_bu` | Disparador `BEFORE UPDATE` | La misma regla en las modificaciones |
| `sp_borrar_personaje` | Procedimiento + **transacción** | Borra las filas de `es_progenitor` y `lucha` y después el personaje. Un `EXIT HANDLER` hace `ROLLBACK` y `RESIGNAL` ante cualquier error. |
| `sp_registrar_lucha` | Procedimiento | Ordena los dos id con `LEAST` y `GREATEST` (R2) |
| `sp_descendientes`, `sp_antepasados` | Procedimientos | Las consultas recursivas Q3.1 y Q3.2 |
| `v_semidioses` | Vista | Los mortales con un progenitor dios (QA.1) |

### Transacciones: dos formas

El proyecto implementa transacciones en los dos lados:

| Paso | En SQL (`sp_borrar_personaje`) | En Java (`EventoDAO.insertar`) |
|---|---|---|
| Empezar | `START TRANSACTION` | `con.setAutoCommit(false)` |
| Confirmar | `COMMIT` | `con.commit()` |
| Deshacer | `ROLLBACK` en el `HANDLER` | `con.rollback()` en el `catch` |
| Pasar el error | `RESIGNAL` | `throw e` |

**El alta de un evento en Java:**
1. `INSERT` del evento con `Statement.RETURN_GENERATED_KEYS`;
2. `getGeneratedKeys()` devuelve el id nuevo (el equivalente de `LAST_INSERT_ID()`);
3. los participantes se insertan en lote, con `addBatch()` y `executeBatch()`;
4. `commit()`, o `rollback()` si algo falla.

Las pruebas P25 y P27 del documento de pruebas demuestran la **atomicidad**: si un participante no existe, el evento, que ya se había insertado, también se deshace.

### Del modelo relacional a los objetos Java

Las tablas y los objetos guardan los mismos datos con dos modelos diferentes (el *desajuste objeto-relacional*). Los DAO hacen la traducción a mano:

| Diferencia | Solución en el proyecto |
|---|---|
| Identidad: un personaje se identifica por su id, no por su nombre (hay dos Áyax) | Cada entidad guarda su `id`; las listas muestran el nombre con la región |
| Valores `NULL`: un `int` de Java no puede ser `null` | `Integer` y `setObject(…, Types.INTEGER)` para las claves ajenas opcionales |
| Asociaciones: SQL usa claves ajenas; Java usa listas | Métodos del DAO que devuelven listas (`progenitores(id)`, `hijos(id)`) |
| Herencia: SQL no la tiene | Una sola tabla `personaje` con la columna `tipo` |
| Acceso: navegar objeto a objeto genera muchas consultas (problema N+1) | Una consulta con `JOIN` por cada lista de la ficha |

### Seguridad

- **Consultas preparadas en todos los DAO:** el texto del usuario viaja como un dato, nunca como parte del SQL. La prueba P15 lo demuestra: la búsqueda `x' OR '1'='1` devuelve 0 personajes.
- **`try-with-resources`:** cada conexión, sentencia y resultado se cierra siempre, también si hay un error.
- **Defensa en profundidad:** la pantalla, el código Java y la base de datos validan los datos, cada uno en su nivel (ver el documento de pruebas).

---

## Limitaciones y trabajo futuro

### Limitaciones conocidas

1. **Pantallas diseñadas, no implementadas:** 4, 5, 6, 8 y 10, y los botones de gestión de personajes y relaciones. Sus consultas ya están en el catálogo.
2. **Los 14 tipos de evento están repetidos** en el `ENUM` de MySQL y en `EventoFormController`. Si cambia el `ENUM`, hay que cambiar también la lista de Java.
3. **Una conexión nueva por consulta:** es simple y suficiente para una aplicación de escritorio con un usuario.
4. **Las consultas se ejecutan en el hilo de la interfaz:** con estos datos son instantáneas, pero una consulta lenta congelaría la ventana.
5. **Sin autenticación** en el modo administrador.

### Trabajo futuro

- **Inicio de sesión** con una tabla `usuario` y contraseñas guardadas como *hash* con sal (la opción B de los casos de uso).
- Implementar las pantallas diseñadas, empezando por la gestión de personajes, que puede usar `sp_borrar_personaje`, ya probado.).
