package com.example;

import java.math.BigDecimal;
import java.sql.*;

public class PruebaCallable {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/empresa?serverTimezone=UTC";
        String user = "root";
        String password = "root123";

        int empleadoId = 2; // ejemplo: id del empleado a actualizar (Luis)
        BigDecimal incremento = new BigDecimal("100.00"); // incremento salarial

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("Conectado a la BD empresa.");

            // 2.
            // Aquí se llama al procedimiento incrementar_salario
            String sqlCall = "{call incrementar_salario(?, ?, ?)}";
            try (CallableStatement cstmt = conn.prepareCall(sqlCall)) {
                // Parametros IN
                cstmt.setInt(1, empleadoId);
                cstmt.setBigDecimal(2, incremento);

                // Parametro OUT
                cstmt.registerOutParameter(3, Types.DECIMAL);

                // Ejecutar el procedimiento almacenado
                cstmt.execute();

                // Obtener resultado OUT (nuevo salario devuelto por el procedimiento)
                BigDecimal nuevoSalario = cstmt.getBigDecimal(3);
                System.out.println("Nuevo salario (OUT) devuelto por el procedimiento: " + nuevoSalario);
            }

            // 3.
            // Verificación de que el salario se actualizó en la BD
            try (PreparedStatement ps = conn.prepareStatement("SELECT salario FROM empleados WHERE id = ?")) {
                ps.setInt(1, empleadoId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        BigDecimal salarioEnBD = rs.getBigDecimal("salario");
                        System.out.println("Salario leído desde la BD tras la actualización: " + salarioEnBD);
                    } else {
                        System.out.println("Empleado con id " + empleadoId + " no encontrado.");
                    }
                }
            }

            // 1.
            // Creación del procedimiento en `incrementar_salario.sql`
        } catch (SQLException e) {
            System.err.println("Error en la conexión o ejecución: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
