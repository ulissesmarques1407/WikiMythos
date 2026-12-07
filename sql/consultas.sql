
-- WikiMythos - consultas
-- [IMPLEMENTADA] son las consultas que se utilizarán rn la aplicación
-- ? = valor que pasa la aplicación (consulta preparada).

USE wikimythos;

-- PANTALLA 1 - Personajes (búsqueda)

-- Q1.1 [IMPLEMENTADA] Buscar personajes con filtros opcionales.
-- Un filtro vacío se pasa como NULL y no limita el resultado.
SELECT p.id_personaje, p.nombre_griego, p.nombre_latino, p.tipo, r.nombre AS region
FROM personaje p
LEFT JOIN region r ON r.id_region = p.id_region
WHERE (? IS NULL OR p.nombre_griego LIKE CONCAT('%', ?, '%') OR p.nombre_latino LIKE CONCAT('%', ?, '%'))
  AND (? IS NULL OR p.tipo = ?)
  AND (? IS NULL OR p.id_region = ?)
ORDER BY p.nombre_griego;

-- Q1.2 [IMPLEMENTADA] Regiones para el desplegable "Región"
SELECT id_region, nombre
FROM region
ORDER BY nombre;

-- PANTALLA 2 - Ficha de personaje
-- Parámetro de todas las consultas: id_personaje

-- Q2.1 [IMPLEMENTADA] Datos del personaje, con su región, pueblo y bando.
SELECT p.nombre_griego, p.nombre_latino, p.tipo, p.genero, p.descripcion,
       r.nombre AS region, r.pueblo, r.bando
FROM personaje p
LEFT JOIN region r ON r.id_region = p.id_region
WHERE p.id_personaje = ?;

-- Q2.2 [IMPLEMENTADA] ¿Es semidiós? Mortal con, como mínimo, un progenitor dios.
SELECT (SELECT tipo FROM personaje WHERE id_personaje = ?) = 'mortal'
   AND EXISTS (SELECT 1
               FROM es_progenitor ep
               JOIN personaje pr ON pr.id_personaje = ep.id_progenitor
               WHERE ep.id_hijo = ? AND pr.tipo = 'dios') AS es_semidios;

-- Q2.3 [IMPLEMENTADA] Epítetos.
SELECT original, en_espanol
FROM epiteto
WHERE id_personaje = ?
ORDER BY original;

-- Q2.4 [IMPLEMENTADA] Progenitores.
SELECT pr.id_personaje, pr.nombre_griego, pr.tipo
FROM es_progenitor ep
JOIN personaje pr ON pr.id_personaje = ep.id_progenitor
WHERE ep.id_hijo = ?
ORDER BY pr.nombre_griego;

-- Q2.5 [IMPLEMENTADA] Hijos.
SELECT h.id_personaje, h.nombre_griego, h.tipo
FROM es_progenitor ep
JOIN personaje h ON h.id_personaje = ep.id_hijo
WHERE ep.id_progenitor = ?
ORDER BY h.nombre_griego;

-- Q2.6 [IMPLEMENTADA] Colaboraciones, en los dos sentidos.
-- Parámetros: id_personaje, id_personaje
SELECT 'ayuda a' AS relacion, b.nombre_griego AS otro
FROM colabora c
JOIN personaje b ON b.id_personaje = c.id_beneficiario
WHERE c.id_colaborador = ?
UNION ALL
SELECT 'recibe ayuda de', a.nombre_griego
FROM colabora c
JOIN personaje a ON a.id_personaje = c.id_colaborador
WHERE c.id_beneficiario = ?
ORDER BY relacion, otro;

-- Q2.7 [IMPLEMENTADA] Luchas. LUCHA es simétrica
SELECT o.id_personaje, o.nombre_griego AS rival
FROM lucha l
JOIN personaje o ON o.id_personaje =
     CASE WHEN l.id_personaje_a = ? THEN l.id_personaje_b ELSE l.id_personaje_a END
WHERE ? IN (l.id_personaje_a, l.id_personaje_b)
ORDER BY o.nombre_griego;

-- Q2.8 [IMPLEMENTADA] Eventos en los que participa el personaje.
SELECT e.id_evento, o.titulo AS obra, e.canto, e.titulo
FROM participa pa
JOIN evento e ON e.id_evento = pa.id_evento
JOIN obra o   ON o.id_obra = e.id_obra
WHERE pa.id_personaje = ?
ORDER BY o.id_obra, e.canto, e.id_evento;

-- Q3.1 [IMPLEMENTADA] Descendientes (consulta recursiva).
-- Devuelve cada vínculo progenitor -> hijo, con su nivel, para construir el TreeView.
-- El límite de nivel protege contra un ciclo en los datos.
-- Parámetro: id_personaje (la raíz del árbol)
WITH RECURSIVE arbol (id_progenitor, id_hijo, nivel) AS (
    SELECT id_progenitor, id_hijo, 1
    FROM es_progenitor
    WHERE id_progenitor = ?
    UNION ALL
    SELECT ep.id_progenitor, ep.id_hijo, a.nivel + 1
    FROM es_progenitor ep
    JOIN arbol a ON ep.id_progenitor = a.id_hijo
    WHERE a.nivel < 10
)
SELECT a.nivel, a.id_progenitor, pp.nombre_griego AS progenitor,
       a.id_hijo, ph.nombre_griego AS hijo
FROM arbol a
JOIN personaje pp ON pp.id_personaje = a.id_progenitor
JOIN personaje ph ON ph.id_personaje = a.id_hijo
ORDER BY a.nivel, progenitor, hijo;

-- Q3.2 [IMPLEMENTADA] Antepasados (consulta recursiva, en sentido contrario).
-- Parámetro: id_personaje
WITH RECURSIVE arbol (id_hijo, id_progenitor, nivel) AS (
    SELECT id_hijo, id_progenitor, 1
    FROM es_progenitor
    WHERE id_hijo = ?
    UNION ALL
    SELECT ep.id_hijo, ep.id_progenitor, a.nivel + 1
    FROM es_progenitor ep
    JOIN arbol a ON ep.id_hijo = a.id_progenitor
    WHERE a.nivel < 10
)
SELECT a.nivel, a.id_hijo, ph.nombre_griego AS hijo,
       a.id_progenitor, pp.nombre_griego AS progenitor
FROM arbol a
JOIN personaje ph ON ph.id_personaje = a.id_hijo
JOIN personaje pp ON pp.id_personaje = a.id_progenitor
ORDER BY a.nivel, hijo, progenitor;

-- Q4.1 Lista de eventos con filtros opcionales.
SELECT e.id_evento, o.titulo AS obra, e.canto, e.titulo, e.tipo, r.nombre AS region
FROM evento e
JOIN obra o        ON o.id_obra = e.id_obra
LEFT JOIN region r ON r.id_region = e.id_region
WHERE (? IS NULL OR e.id_obra = ?)
  AND (? IS NULL OR e.canto = ?)
  AND (? IS NULL OR e.tipo = ?)
ORDER BY o.id_obra, e.canto, e.id_evento;

-- Q4.2 [IMPLEMENTADA] Obras para el desplegable "Obra" (también pantalla 9).
SELECT id_obra, titulo
FROM obra
ORDER BY id_obra;

-- PANTALLA 5 - Ficha de evento
-- Parámetro: id_evento

-- Q5.1 Datos del evento, con la cita o la descripción.
SELECT e.titulo, o.titulo AS obra, e.canto, e.tipo, r.nombre AS region, e.descripcion
FROM evento e
JOIN obra o        ON o.id_obra = e.id_obra
LEFT JOIN region r ON r.id_region = e.id_region
WHERE e.id_evento = ?;

-- Q5.2 Participantes del evento.
SELECT p.id_personaje, p.nombre_griego, p.tipo
FROM participa pa
JOIN personaje p ON p.id_personaje = pa.id_personaje
WHERE pa.id_evento = ?
ORDER BY p.nombre_griego;

-- PANTALLA 6 - Regiones

-- Q6.1 Regiones con su líder, con un filtro opcional por bando.
-- Parámetros: bando, bando
SELECT r.id_region, r.nombre, r.pueblo, r.bando, l.nombre_griego AS lider
FROM region r
LEFT JOIN personaje l ON l.id_personaje = r.id_lider
WHERE (? IS NULL OR r.bando = ?)
ORDER BY r.nombre;

-- Q6.2 Personajes de una región.
-- Parámetro: id_region
SELECT id_personaje, nombre_griego, tipo
FROM personaje
WHERE id_region = ?
ORDER BY nombre_griego;

-- PANTALLA 7 - Administración

CALL sp_borrar_personaje(?);

-- PANTALLA 8 - Formulario de personaje

-- Q8.1 Datos para editar: es la consulta Q2.1, más id_region.
SELECT nombre_griego, nombre_latino, tipo, genero, descripcion, id_region
FROM personaje
WHERE id_personaje = ?;

-- Q8.2 Alta de un personaje.
-- Parámetros: nombre_griego, nombre_latino, tipo, genero, descripcion, id_region
INSERT INTO personaje (nombre_griego, nombre_latino, tipo, genero, descripcion, id_region)
VALUES (?, ?, ?, ?, ?, ?);

-- Q8.3 Edición de un personaje.
-- Parámetros: los seis campos de Q8.2 y, al final, id_personaje
UPDATE personaje
SET nombre_griego = ?, nombre_latino = ?, tipo = ?, genero = ?, descripcion = ?, id_region = ?
WHERE id_personaje = ?;

-- PANTALLA 9 - Formulario de evento

-- Q9.1 [IMPLEMENTADA] Personajes para la lista de participantes.
SELECT id_personaje, nombre_griego
FROM personaje
ORDER BY nombre_griego;

-- Q9.2 [IMPLEMENTADA] Alta de un evento con sus participantes, en UNA transacción.
-- Si un INSERT falla, ROLLBACK
START TRANSACTION;

-- parámetros: titulo, canto, descripcion, tipo, id_obra, id_region
INSERT INTO evento (titulo, canto, descripcion, tipo, id_obra, id_region)
VALUES (?, ?, ?, ?, ?, ?);

-- id del evento nuevo (en Java se obtiene con getGeneratedKeys)
SET @id_evento = LAST_INSERT_ID();

-- Una vez por cada participante. parámetro: id_personaje
INSERT INTO participa (id_evento, id_personaje)
VALUES (@id_evento, ?);

COMMIT;

-- PANTALLA 10 - Registrar relación

-- Q10.1 Personajes para los desplegables, filtrados por tipo.
-- Para COLABORA: 'dios' en el primer desplegable y 'mortal' en el segundo.
-- parámetro es el tipo de personaje
SELECT id_personaje, nombre_griego
FROM personaje
WHERE tipo = ?
ORDER BY nombre_griego;

-- Q10.2 Registrar un vínculo de filiación. chk r1 -> rechaza progenitor = hijo
-- Parámetros: id_progenitor, id_hijo
INSERT INTO es_progenitor (id_progenitor, id_hijo)
VALUES (?, ?);

-- Q10.3 Registrar una colaboración; se implemente trigger pra verificación de tipos
-- Parámetros: id_colaborador, id_beneficiario
INSERT INTO colabora (id_colaborador, id_beneficiario)
VALUES (?, ?);

-- Q10.4 Registrar una lucha. El procedimiento (etapa 8) ordena los dos id (R2).
-- Parámetros: id_personaje_a, id_personaje_b (en cualquier orden)
CALL sp_registrar_lucha(?, ?);

-- =====================================================
-- CONSULTAS ADICIONALES (para la defensa; sin pantalla propia)
-- =====================================================

-- QA.1 Todos los semidioses (en la etapa 8 será la vista v_semidioses).
SELECT DISTINCT h.nombre_griego AS semidios, pr.nombre_griego AS progenitor_divino
FROM personaje h
JOIN es_progenitor ep ON ep.id_hijo = h.id_personaje
JOIN personaje pr     ON pr.id_personaje = ep.id_progenitor
WHERE h.tipo = 'mortal' AND pr.tipo = 'dios'
ORDER BY semidios;

-- QA.2 ¿A qué bando ayuda cada dios? (COLABORA + región del beneficiario)
SELECT d.nombre_griego AS dios, r.bando, COUNT(*) AS ayudas
FROM colabora c
JOIN personaje d ON d.id_personaje = c.id_colaborador
JOIN personaje m ON m.id_personaje = c.id_beneficiario
JOIN region r    ON r.id_region = m.id_region
WHERE r.bando IS NOT NULL
GROUP BY d.nombre_griego, r.bando
ORDER BY dios, ayudas DESC;

-- QA.3 Los 10 personajes que participan en más eventos.
SELECT p.nombre_griego, COUNT(*) AS eventos
FROM participa pa
JOIN personaje p ON p.id_personaje = pa.id_personaje
GROUP BY p.id_personaje, p.nombre_griego
ORDER BY eventos DESC, p.nombre_griego
LIMIT 10;
