package com.ventagestion.backend.config;

import com.ventagestion.backend.entity.Convenio;
import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.enums.RolUsuario;
import com.ventagestion.backend.repository.ConvenioRepository;
import com.ventagestion.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("local")
public class LocalDataInitializer {
    @Bean
    CommandLineRunner inicializarDatosLocales(UsuarioRepository usuarios,
                                               ConvenioRepository convenios,
                                               PasswordEncoder encoder) {
        return args -> {
            Usuario supervisor = usuarios.findByNombreUsuario("supervisor").orElseGet(() -> {
                Usuario u = new Usuario(); u.setNombres("Supervisor"); u.setApellidos("Demo");
                u.setNombreUsuario("supervisor"); u.setCorreo("supervisor@local.test");
                u.setPasswordHash(encoder.encode("super123")); u.setRol(RolUsuario.SUPERVISOR);
                u.setTelefono(""); u.setActivo(true); return usuarios.save(u);
            });
            usuarios.findByNombreUsuario("admin").orElseGet(() -> {
                Usuario u = new Usuario(); u.setNombres("Administrador"); u.setApellidos("Demo");
                u.setNombreUsuario("admin"); u.setCorreo("admin@local.test");
                u.setPasswordHash(encoder.encode("admin123")); u.setRol(RolUsuario.ADMINISTRADOR);
                u.setTelefono(""); u.setActivo(true); return usuarios.save(u);
            });
            Usuario finalSupervisor = supervisor;
            usuarios.findByNombreUsuario("vendedor").orElseGet(() -> {
                Usuario u = new Usuario(); u.setNombres("Vendedor"); u.setApellidos("Demo");
                u.setNombreUsuario("vendedor"); u.setCorreo("vendedor@local.test");
                u.setPasswordHash(encoder.encode("vendedor123")); u.setRol(RolUsuario.VENDEDOR);
                u.setTelefono(""); u.setActivo(true); u.setSupervisor(finalSupervisor); return usuarios.save(u);
            });
            guardarConvenio(convenios, "DENT-001", "Plan dental familiar", "Dental", "Evaluación y prestaciones dentales");
            guardarConvenio(convenios, "AUTO-001", "Servicio automotriz", "Automotriz", "Mantención y servicios para vehículos");
            guardarConvenio(convenios, "VET-001", "Atención veterinaria", "Veterinario", "Consultas y servicios veterinarios");
            guardarConvenio(convenios, "OTRO-001", "Servicios generales", "Otros", "Convenio de servicios generales");
        };
    }

    private void guardarConvenio(ConvenioRepository repository, String id, String nombre,
                                 String categoria, String descripcion) {
        if (repository.existsById(id)) return;
        Convenio convenio = new Convenio(); convenio.setId(id); convenio.setNombre(nombre);
        convenio.setCategoria(categoria); convenio.setDescripcion(descripcion);
        convenio.setPorcentajeComision(5.0); convenio.setActivo(true); repository.save(convenio);
    }
}
