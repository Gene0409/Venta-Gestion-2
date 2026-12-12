
package com.ventagestion.backend.dto.auth;

import com.ventagestion.backend.enums.RolUsuario;

public class LoginResponse {

    private String token;
    private String tipoToken;
    private Long id;
    private String nombreUsuario;
    private String nombres;
    private String apellidos;
    private String correo;
    private RolUsuario rol;

    public LoginResponse() {
        this.tipoToken = "Bearer";
    }

    public LoginResponse(
            String token,
            Long id,
            String nombreUsuario,
            String nombres,
            String apellidos,
            String correo,
            RolUsuario rol
    ) {
        this.token = token;
        this.tipoToken = "Bearer";
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correo = correo;
        this.rol = rol;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTipoToken() {
        return tipoToken;
    }

    public void setTipoToken(String tipoToken) {
        this.tipoToken = tipoToken;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }
}
