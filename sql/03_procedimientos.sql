-- WikiMythos - procedimientos, disparadores y vista
-- Los disparadores necesitan SET PERSIST log_bin_trust_function_creators = 1;

USE wikimythos;

-- Borrado previo así se puede repetir el script
DROP VIEW IF EXISTS v_semidioses;
DROP TRIGGER IF EXISTS trg_colabora_bi;
DROP TRIGGER IF EXISTS trg_colabora_bu;
DROP PROCEDURE IF EXISTS sp_borrar_personaje;
DROP PROCEDURE IF EXISTS sp_registrar_lucha;
DROP PROCEDURE IF EXISTS sp_descendientes;
DROP PROCEDURE IF EXISTS sp_antepasados;

-- VISTA

-- Semidioses: mortal tendrá progenitor dios (QA.1)
CREATE VIEW v_semidioses AS
SELECT DISTINCT h.id_personaje, h.nombre_griego AS semidios,
       pr.nombre_griego AS progenitor_divino
FROM personaje h
JOIN es_progenitor ep ON ep.id_hijo = h.id_personaje
JOIN personaje pr     ON pr.id_personaje = ep.id_progenitor
WHERE h.tipo = 'mortal' AND pr.tipo = 'dios';

DELIMITER //

-- TRIGGERS (R3)

-- R3 al insertar: colaborador = dios, beneficiario = mortal
CREATE TRIGGER trg_colabora_bi
BEFORE INSERT ON colabora
FOR EACH ROW
BEGIN
    IF (SELECT tipo FROM personaje WHERE id_personaje = NEW.id_colaborador) <> 'dios' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'R3: el colaborador tiene que ser un dios';
    END IF;
    IF (SELECT tipo FROM personaje WHERE id_personaje = NEW.id_beneficiario) <> 'mortal' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'R3: el beneficiario tiene que ser un mortal';
    END IF;
END//

-- R3 al modificar: la misma comprobación
CREATE TRIGGER trg_colabora_bu
BEFORE UPDATE ON colabora
FOR EACH ROW
BEGIN
    IF (SELECT tipo FROM personaje WHERE id_personaje = NEW.id_colaborador) <> 'dios' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'R3: el colaborador tiene que ser un dios';
    END IF;
    IF (SELECT tipo FROM personaje WHERE id_personaje = NEW.id_beneficiario) <> 'mortal' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'R3: el beneficiario tiene que ser un mortal';
    END IF;
END//

-- PROCEDIMIENTOS..
-- Q7.2 Borrar un personaje, en una transacción
-- es_progenitor y lucha no tienen CASCADE (CHECK): se borran a mano
CREATE PROCEDURE sp_borrar_personaje(IN p_id INT UNSIGNED)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    DELETE FROM es_progenitor WHERE id_progenitor = p_id OR id_hijo = p_id;
    DELETE FROM lucha WHERE id_personaje_a = p_id OR id_personaje_b = p_id;
    DELETE FROM personaje WHERE id_personaje = p_id;

    IF ROW_COUNT() = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No existe un personaje con ese id';
    END IF;

    COMMIT;
END//

-- Q10.4 Registrar una lucha: el id menor primero (R2)
CREATE PROCEDURE sp_registrar_lucha(IN p_a INT UNSIGNED, IN p_b INT UNSIGNED)
BEGIN
    INSERT INTO lucha (id_personaje_a, id_personaje_b)
    VALUES (LEAST(p_a, p_b), GREATEST(p_a, p_b));
END//

-- Q3.1 Descendientes (pantalla 3)
CREATE PROCEDURE sp_descendientes(IN p_id INT UNSIGNED)
BEGIN
    WITH RECURSIVE arbol (id_progenitor, id_hijo, nivel) AS (
        SELECT id_progenitor, id_hijo, 1
        FROM es_progenitor
        WHERE id_progenitor = p_id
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
END//

-- Q3.2 Antepasados (pantalla 3)
CREATE PROCEDURE sp_antepasados(IN p_id INT UNSIGNED)
BEGIN
    WITH RECURSIVE arbol (id_hijo, id_progenitor, nivel) AS (
        SELECT id_hijo, id_progenitor, 1
        FROM es_progenitor
        WHERE id_hijo = p_id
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
END//

DELIMITER ;
