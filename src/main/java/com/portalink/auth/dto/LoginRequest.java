package com.portalink.auth.dto;

import jakarta.validation.constraints.NotBlank;

/** Datos que envia el formulario de inicio de sesion. */
public class LoginRequest {

    @NotBlank(message = "El codigo de estudiante es obligatorio.")
    private String codigo;

    @NotBlank(message = "La contrasena es obligatoria.")
    private String password;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
