# Pruebas

Este documento recoge las pruebas mínimas del proyecto. Comprueban tres cosas:

1. que la base de datos rechaza los datos incorrectos (restricciones R1–R5, disparador y procedimientos);
2. que las pantallas muestran la información correcta, también cuando no hay datos;
3. que el alta de un evento es una transacción: se guarda todo o no se guarda nada.

## Entorno

- MySQL 8.0 en Ubuntu 24.04, con el usuario `wikimythos`.
- Base de datos creada con `01_ddl.sql`, `02_datos.sql` y `03_procedimientos.sql`.
- Aplicación ejecutada desde IntelliJ (Java 21, JavaFX 21).

⚠ Algunas pruebas cambian los datos (por ejemplo, borran a Héctor). Después de las pruebas, se vuelven a ejecutar los tres scripts para dejar la base de datos como al principio:

```bash
mysql -u wikimythos -p < sql/01_ddl.sql
mysql -u wikimythos -p < sql/02_datos.sql
mysql -u wikimythos -p < sql/03_procedimientos.sql
```

## 1. Base de datos

Las pruebas se ejecutan en la consola de MySQL: `mysql -u wikimythos -p wikimythos`.

| N.º | Qué se prueba | Instrucción | Resultado esperado | Resultado obtenido |
|---|---|---|---|---|
| P01 | R1: un personaje no es progenitor de sí mismo | `INSERT INTO es_progenitor VALUES (1, 1);` | Error del `CHECK` | ✔ `ERROR 3819: Check constraint 'chk_progenitor_distinto' is violated.` |
| P02 | R2: en LUCHA, el id menor va primero | `INSERT INTO lucha VALUES (39, 18);` | Error del `CHECK` | ✔ `ERROR 3819: Check constraint 'chk_lucha_orden' is violated.` |
| P03 | R2 con el procedimiento: ordena los id solo | `CALL sp_registrar_lucha(39, 25);` | Se guarda la fila `(25, 39)` | ✔ `1 row affected`; la fila guardada es `(25, 39)` |
| P04 | R3 al insertar: el colaborador es un dios | `INSERT INTO colabora VALUES (18, 1);` (Aquiles ayuda a Zeus) | Error del disparador | ✔ `ERROR 1644: R3: el colaborador tiene que ser un dios` |
| P05 | R3 al modificar: el beneficiario es un mortal | `UPDATE colabora SET id_beneficiario = 1 WHERE id_colaborador = 3 AND id_beneficiario = 18;` | Error del disparador | ✔ `ERROR 1644: R3: el beneficiario tiene que ser un mortal` |
| P06 | R4: el canto está entre 1 y 24 | `INSERT INTO evento (titulo, canto, tipo, id_obra) VALUES ('Prueba', 30, 'otro', 1);` | Error del `CHECK` | ✔ `ERROR 3819: Check constraint 'chk_evento_canto' is violated.` |
| P07 | R5: el bando solo admite aqueos, troyanos o nulo | `UPDATE region SET bando = 'espartanos' WHERE id_region = 3;` | Error del `ENUM` | ✔ `ERROR 1265: Data truncated for column 'bando'` |
| P08 | Borrar un personaje que no existe | `CALL sp_borrar_personaje(999);` | Error propio del procedimiento; no se borra nada | ✔ `ERROR 1644: No existe un personaje con ese id`; siguen 86 personajes |
| P09 | Borrar un personaje con relaciones | `CALL sp_borrar_personaje(39);` (Héctor) | Se borran el personaje y todas sus filas relacionadas | ✔ Quedan 85 personajes y 0 filiaciones de Héctor. Sus luchas, participaciones, epítetos y colaboraciones también desaparecen. |
| P10 | `ROLLBACK` del procedimiento | Ver el bloque de abajo | Si el último `DELETE` falla, los `DELETE` anteriores se deshacen | ✔ Antes: 3 filiaciones de Héctor. Después del error: 3 filiaciones. |

**Prueba P10.** Una tabla temporal con una clave ajena **sin** `CASCADE` hacia Héctor obliga a fallar al último `DELETE` del procedimiento. En ese momento, los dos primeros `DELETE` (filiaciones y luchas) ya se han ejecutado:

```sql
CREATE TABLE prueba_bloqueo (id_personaje INT UNSIGNED,
    FOREIGN KEY (id_personaje) REFERENCES personaje (id_personaje));
INSERT INTO prueba_bloqueo VALUES (39);

SELECT COUNT(*) AS antes FROM es_progenitor WHERE 39 IN (id_progenitor, id_hijo);   -- 3
CALL sp_borrar_personaje(39);                                                       -- error de la FK
SELECT COUNT(*) AS despues FROM es_progenitor WHERE 39 IN (id_progenitor, id_hijo); -- 3

DROP TABLE prueba_bloqueo;
```

El resultado es 3 antes y 3 después, en la misma sesión. El `HANDLER` del procedimiento hizo `ROLLBACK` y deshizo los dos primeros `DELETE`.

## 2. Aplicación

| N.º | Pantalla | Qué se prueba | Pasos | Resultado esperado | Resultado obtenido |
|---|---|---|---|---|---|
| P11 | 1 | Búsqueda sin filtros | Abrir la aplicación | Todos los personajes | ✔ 86 personajes |
| P12 | 1 | Filtro por nombre, sin tildes | Nombre `ayax` → Buscar | Los dos Áyax (la búsqueda no distingue tildes: `utf8mb4_0900_ai_ci`) | ✔ Áyax (Salamina) y Áyax (Lócride) |
| P13 | 1 | Filtro por el nombre latino | Nombre `ulis` → Buscar | Odiseo ("Ulises") | ✔ Odiseo |
| P14 | 1 | Dos filtros a la vez | Tipo `mortal` + Región `Ítaca` → Buscar | Los mortales de Ítaca | ✔ 14 personajes |
| P15 | 1 | Inyección SQL | Nombre `x' OR '1'='1` → Buscar | Ningún resultado: el texto es un dato, no SQL | ✔ 0 personajes |
| P16 | 1 | Búsqueda sin resultados | Nombre `zzz` → Buscar | Tabla vacía, sin error | ✔ 0 personajes |
| P17 | 2 | Semidiós | Ficha de Aquiles / de Polifemo | Aquiles: "mortal (semidiós)". Polifemo: no, porque es criatura. | ✔ Aquiles semidiós; Polifemo no |
| P18 | 2 | Datos que faltan | Ficha de Zeus | Región "—", sin error | ✔ Región "—" |
| P19 | 3 | Procedimiento recursivo | Ficha de Crono → Ver árbol genealógico | Descendientes hasta el nivel 3 (Afrodita → Eneas) | ✔ 16 vínculos |
| P20 | 3 | Árbol vacío | Crono → Antepasados | Aviso, sin error | ✔ "Sin antepasados registrados" |
| P21 | 3 | Antepasados en varios niveles | Polifemo → Antepasados | Poseidón → Crono y Rea | ✔ 3 vínculos |
| P22 | 7 | Modo administrador | Marcar y desmarcar la casilla | La pestaña Administración aparece y desaparece | ✔ |

## 3. Transacción del alta de evento (pantalla 9)

| N.º | Qué se prueba | Pasos | Resultado esperado | Resultado obtenido |
|---|---|---|---|---|
| P23 | Validación en la pantalla | Nuevo evento → Guardar sin datos | Mensaje con todos los campos que faltan; no se envía nada a MySQL | ✔ "Falta: el título, la obra, el canto, el tipo, un participante como mínimo." |
| P24 | Alta correcta | Rellenar todos los campos, 2 participantes → Guardar | +1 evento y +2 filas en `participa` | ✔ Eventos: 73 → 74. Participaciones: 217 → 219. |
| P25 | Alta con un error a mitad: **ROLLBACK** | Alta con un participante inexistente (id 999) | Error de la clave ajena; **no** se guarda el evento | ✔ Error de `fk_participa_personaje`. Eventos: siguen 74. |
| P26 | Restricción de la base de datos desde Java | Alta con el canto 30 | Error del `CHECK`; no se guarda nada | ✔ `Check constraint 'chk_evento_canto' is violated.` Eventos: siguen 74. |
| P27 | Efecto del `ROLLBACK` en el `AUTO_INCREMENT` | Alta correcta después de P25 | El evento nuevo **no** recibe el id 75 | ✔ Recibe el id **76** |

**P25** demuestra la **atomicidad**: el `INSERT` del evento ya se había ejecutado cuando falló el participante, y el `rollback()` lo deshizo.

**P27** muestra un detalle de MySQL: un `ROLLBACK` no devuelve los números del `AUTO_INCREMENT`. El id 75 se gastó en el alta fallida y nunca se reutiliza. Por eso los huecos en los id son normales, y un id no sirve para contar filas.

P24–P27 se ejecutaron llamando directamente a `EventoDAO.insertar(…)`, el mismo método que usa la pantalla. Así fue posible provocar errores (un participante inexistente, el canto 30) que la pantalla no permite elegir.

## Resumen

| Grupo | Pruebas | Correctas |
|---|---|---|
| Base de datos | P01–P10 | 10 / 10 |
| Aplicación | P11–P22 | 12 / 12 |
| Transacción | P23–P27 | 5 / 5 |
| **Total** | **27** | **27 / 27** |

### Defensa en profundidad

Las pruebas muestran tres barreras contra los datos incorrectos:

1. **La pantalla:** los desplegables solo ofrecen valores válidos (canto 1–24, los 14 tipos), y "Guardar" valida los campos obligatorios (P23).
2. **El código Java:** las consultas preparadas tratan el texto del usuario como un dato (P15), y la transacción deshace los cambios parciales (P25).
3. **La base de datos:** `CHECK`, `ENUM`, claves ajenas y disparadores rechazan lo que llega mal desde cualquier programa (P01–P07, P26).
