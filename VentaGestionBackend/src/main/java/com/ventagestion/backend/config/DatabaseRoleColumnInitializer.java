package com.ventagestion.backend.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Asegura que la columna de roles admita todos los valores del enum Java.
 * Hibernate crea primero las tablas; este ajuste se ejecuta al iniciar la app.
 * También convierte instalaciones antiguas que tenían la columna como ENUM MySQL.
 */
@Component
public class DatabaseRoleColumnInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseRoleColumnInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        Boolean tableExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) > 0 FROM information_schema.tables " +
                        "WHERE table_schema = DATABASE() AND table_name = ?",
                Boolean.class,
                "usuarios"
        );

        if (Boolean.TRUE.equals(tableExists)) {
            // VARCHAR evita que MySQL rechace un nuevo rol agregado al enum de Java.
            jdbcTemplate.execute(
                    "ALTER TABLE usuarios MODIFY COLUMN rol VARCHAR(20) NOT NULL"
            );
        }
    }
}
