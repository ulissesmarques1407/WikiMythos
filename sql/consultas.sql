
-- WikiMythos - consultas

USE wikimythos;

-- PANTALLA 1 - Personajes (búsqueda)

-- Se buscan personajes con filtros opcionales( implementada)
-- Un filtro vacío se pasa como NULL; no limita el resultado

SELECT p.id_personaje, p.nombre_griego, p.nombre_latino, p.tipo, r.nombre AS region
FROM personaje p
LEFT JOIN region r ON r.id_region = p.id_region
WHERE (? IS NULL OR p.nombre_griego LIKE CONCAT('%', ?, '%') OR p.nombre_latino LIKE CONCAT('%', ?, '%'))
  AND (? IS NULL OR p.tipo = ?)
  AND (? IS NULL OR p.id_region = ?)
ORDER BY p.nombre_griego;

--  Regiones para el desplegable "Región" (implementada)
SELECT id_region, nombre
FROM region
ORDER BY nombre;

-- PANTALLA 2 - Ficha de personaje
-- Parámetro de todas las consultas: id_personaje

-- Datos del personaje, con su región, pueblo y bando (implementada)
SELECT p.nombre_griego, p.nombre_latino, p.tipo, p.genero, p.descripcion,
       r.nombre AS region, r.pueblo, r.bando
FROM personaje p
LEFT JOIN region r ON r.id_region = p.id_region
WHERE p.id_personaje = ?;

-- ¿Es semidiós? Mortal con, como mínimo, un progenitor dios.
SELECT (SELECT tipo FROM personaje WHERE id_personaje = ?) = 'mortal'
   AND EXISTS (SELECT 1
               FROM es_progenitor ep
               JOIN personaje pr ON pr.id_personaje = ep.id_progenitor
               WHERE ep.id_hijo = ? AND pr.tipo = 'dios') AS es_semidios;

--  Epítetos.
SELECT original, en_espanol
FROM epiteto
WHERE id_personaje = ?
ORDER BY original;

--  Progenitores.
SELECT pr.id_personaje, pr.nombre_griego, pr.tipo
FROM es_progenitor ep
JOIN personaje pr ON pr.id_personaje = ep.id_progenitor
WHERE ep.id_hijo = ?
ORDER BY pr.nombre_griego;

-- Hijos.
SELECT h.id_personaje, h.nombre_griego, h.tipo
FROM es_progenitor ep
JOIN personaje h ON h.id_personaje = ep.id_hijo
WHERE ep.id_progenitor = ?
ORDER BY h.nombre_griego;

-- Colaboraciones, en los dos sentidos (inmplementada)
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

-- Luchas. LUCHA es simétrica (implementada)
SELECT o.id_personaje, o.nombre_griego AS rival
FROM lucha l
JOIN personaje o ON o.id_personaje =
     CASE WHEN l.id_personaje_a = ? THEN l.id_personaje_b ELSE l.id_personaje_a END
WHERE ? IN (l.id_personaje_a, l.id_personaje_b)
ORDER BY o.nombre_griego;

--  Eventos en los que participa el personaje (implementada)
SELECT e.id_evento, o.titulo AS obra, e.canto, e.titulo
FROM participa pa
JOIN evento e ON e.id_evento = pa.id_evento
JOIN obra o   ON o.id_obra = e.id_obra
WHERE pa.id_personaje = ?
ORDER BY o.id_obra, e.canto, e.id_evento;

-- Descendientes (cnosulta recursiva)
-- Devuelve cada vínculo progenitor -> hijo, con su nivel, para construir el TreeView.
-- Parámetro: id_personaje (raíz del árbol)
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

-- Antepasados (consulta recursiva, en sentido contrario).(implementada)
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

-- Lista de eventos con filtros opcionales.
SELECT e.id_evento, o.titulo AS obra, e.canto, e.titulo, e.tipo, r.nombre AS region
FROM evento e
JOIN obra o        ON o.id_obra = e.id_obra
LEFT JOIN region r ON r.id_region = e.id_region
WHERE (? IS NULL OR e.id_obra = ?)
  AND (? IS NULL OR e.canto = ?)
  AND (? IS NULL OR e.tipo = ?)
ORDER BY o.id_obra, e.canto, e.id_evento;

--  Obras para el desplegable "Obra" (también pantalla 9).(implementada)
SELECT id_obra, titulo
FROM obra
ORDER BY id_obra;

-- PANTALLA 5 - Ficha de evento
-- Parámetro: id_evento

-- Datos del evento, con la cita o la descripción.
SELECT e.titulo, o.titulo AS obra, e.canto, e.tipo, r.nombre AS region, e.descripcion
FROM evento e
JOIN obra o        ON o.id_obra = e.id_obra
LEFT JOIN region r ON r.id_region = e.id_region
WHERE e.id_evento = ?;

-- Participantes del evento.
SELECT p.id_personaje, p.nombre_griego, p.tipo
FROM participa pa
JOIN personaje p ON p.id_personaje = pa.id_personaje
WHERE pa.id_evento = ?
ORDER BY p.nombre_griego;

-- PANTALLA 6 - Regiones

-- Regiones con su líder, con un filtro opcional por bando.
-- Parámetros: bando, bando
SELECT r.id_region, r.nombre, r.pueblo, r.bando, l.nombre_griego AS lider
FROM region r
LEFT JOIN personaje l ON l.id_personaje = r.id_lider
WHERE (? IS NULL OR r.bando = ?)
ORDER BY r.nombre;

-- Personajes de una región.
-- Parámetro: id_region
SELECT id_personaje, nombre_griego, tipo
FROM personaje
WHERE id_region = ?
ORDER BY nombre_griego;

-- PANTALLA 7 - Administración

CALL sp_borrar_personaje(?);

-- PANTALLA 8 - Formulario de personaje

-- Datos para editar: es la consulta Q2.1, más id_region.
SELECT nombre_griego, nombre_latino, tipo, genero, descripcion, id_region
FROM personaje
WHERE id_personaje = ?;

-- Alta de un personaje.
-- Parámetros: nombre_griego, nombre_latino, tipo, genero, descripcion, id_region
INSERT INTO personaje (nombre_griego, nombre_latino, tipo, genero, descripcion, id_region)
VALUES (?, ?, ?, ?, ?, ?);

-- Edición de un personaje.
-- Parámetros: los seis campos de Q8.2 y, al final, id_personaje
UPDATE personaje
SET nombre_griego = ?, nombre_latino = ?, tipo = ?, genero = ?, descripcion = ?, id_region = ?
WHERE id_personaje = ?;

-- PANTALLA 9 - Formulario de evento

-- Personajes para la lista de participantes.(implementada)
SELECT id_personaje, nombre_griego
FROM personaje
ORDER BY nombre_griego;

-- Alta de un evento con sus participantes, en UNA transacción.(implementada)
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

-- Personajes para los desplegables, filtrados por tipo.
-- Para COLABORA: 'dios' en el primer desplegable y 'mortal' en el segundo.
-- parámetro es el tipo de personaje
SELECT id_personaje, nombre_griego
FROM personaje
WHERE tipo = ?
ORDER BY nombre_griego;

-- Registrar un vínculo de filiación. chk r1 -> rechaza progenitor = hijo
-- Parámetros: id_progenitor, id_hijo
INSERT INTO es_progenitor (id_progenitor, id_hijo)
VALUES (?, ?);

-- Registrar una colaboración; se implemente trigger pra verificación de tipos
-- Parámetros: id_colaborador, id_beneficiario
INSERT INTO colabora (id_colaborador, id_beneficiario)
VALUES (?, ?);

-- Registrar una lucha. El procedimiento (etapa 8) ordena los dos id 
-- Parámetros: id_personaje_a, id_personaje_b (en cualquier orden)
CALL sp_registrar_lucha(?, ?);

-- CONSULTAS ADICIONALES 

-- Todos los semidioses 
SELECT DISTINCT h.nombre_griego AS semidios, pr.nombre_griego AS progenitor_divino
FROM personaje h
JOIN es_progenitor ep ON ep.id_hijo = h.id_personaje
JOIN personaje pr     ON pr.id_personaje = ep.id_progenitor
WHERE h.tipo = 'mortal' AND pr.tipo = 'dios'
ORDER BY semidios;

-- ¿A qué bando ayuda cada dios? (COLABORA + región del beneficiario)
SELECT d.nombre_griego AS dios, r.bando, COUNT(*) AS ayudas
FROM colabora c
JOIN personaje d ON d.id_personaje = c.id_colaborador
JOIN personaje m ON m.id_personaje = c.id_beneficiario
JOIN region r    ON r.id_region = m.id_region
WHERE r.bando IS NOT NULL
GROUP BY d.nombre_griego, r.bando
ORDER BY dios, ayudas DESC;

-- Los 10 personajes que participan en más eventos.
SELECT p.nombre_griego, COUNT(*) AS eventos
FROM participa pa
JOIN personaje p ON p.id_personaje = pa.id_personaje
GROUP BY p.id_personaje, p.nombre_griego
ORDER BY eventos DESC, p.nombre_griego
LIMIT 10;
