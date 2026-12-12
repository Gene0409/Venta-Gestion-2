package com.ventagestion.backend.dto.usuario;

import com.ventagestion.backend.enums.RolUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UsuarioCrearRequest {
    @NotBlank @Size(max = 100) private String nombres;
    @NotBlank @Size(max = 100) private String apellidos;
    @NotBlank @Size(min = 4, max = 50)
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$") private String nombreUsuario;
    @NotBlank @Email @Size(max = 150) private String correo;
    @NotBlank @Size(min = 8, max = 100) private String password;
    @NotNull private RolUsuario rol;
    @Size(max = 30) private String telefono = "";
    private Long supervisorId;

    public String getNombres() { return nombres; }
    public void setNombres(String value) { this.nombres = value; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String value) { this.apellidos = value; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String value) { this.nombreUsuario = value; }
    public String getCorreo() { return correo; }
    public void setCorreo(String value) { this.correo = value; }
    public String getPassword() { return password; }
    public void setPassword(String value) { this.password = value; }
    public RolUsuario getRol() { return rol; }
    public void setRol(RolUsuario value) { this.rol = value; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String value) { this.telefono = value; }
    public Long getSupervisorId() { return supervisorId; }
    public void setSupervisorId(Long value) { this.supervisorId = value; }
}
