package com.portalink.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CrearPsicologoRequest {

    @NotBlank(message = "El codigo es obligatorio.")
    @Size(max = 20)
    private String codigo;

    @NotBlank(message = "La contrasena es obligatoria.")
    @Size(min = 6, max = 72, message = "La contrasena debe tener al menos 6 caracteres.")
    private String password;

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Size(max = 120)
    private String nombreCompleto;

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

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }
}
