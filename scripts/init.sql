-- init.sql
-- Este script se ejecuta automáticamente la primera vez que arranca el contenedor MySQL
-- Crea la base de datos, tabla, datos y el procedimiento incrementar_salario

CREATE DATABASE IF NOT EXISTS empresa;
USE empresa;

DROP TABLE IF EXISTS empleados;
CREATE TABLE empleados (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           nombre VARCHAR(100) NOT NULL,
                           salario DECIMAL(10,2)
);

INSERT INTO empleados (nombre, salario) VALUES
                                            ('Ana', 1500.00),
                                            ('Luis', 1800.00),
                                            ('Marta', 2000.00),
                                            ('Pedro', 1750.00);

-- Si existe, eliminar el procedimiento para asegurar versión limpia
DROP PROCEDURE IF EXISTS incrementar_salario;

DELIMITER $$
CREATE PROCEDURE incrementar_salario(
    IN p_id INT,
    IN p_incremento DECIMAL(10,2),
    OUT p_nuevo_salario DECIMAL(10,2)
)
BEGIN
    -- Actualiza el salario incrementalmente
UPDATE empleados
SET salario = salario + p_incremento
WHERE id = p_id;

-- Devuelve el nuevo salario
SELECT salario INTO p_nuevo_salario
FROM empleados
WHERE id = p_id;
END $$
DELIMITER ;