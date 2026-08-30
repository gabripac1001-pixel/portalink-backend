package com.portalink.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Datos que envia el formulario de "Crear cuenta". */
public class RegistroRequest {

    @NotBlank(message = "El codigo de estudiante es obligatorio.")
    @Size(max = 20, message = "El codigo no puede superar 20 caracteres.")
    private String codigo;

    @NotBlank(message = "La contrasena es obligatoria.")
    @Size(min = 6, max = 72, message = "La contrasena debe tener al menos 6 caracteres.")
    private String password;

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Size(max = 120, message = "El nombre no puede superar 120 caracteres.")
    private String nombreCompleto;

    @Size(max = 20, message = "El telefono no puede superar 20 caracteres.")
    private String telefono;

    @Past(message = "La fecha de nacimiento debe ser anterior a hoy.")
    private LocalDate fechaNacimiento;

    @Size(max = 10, message = "El grado no puede superar 10 caracteres.")
    private String grado;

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

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getGrado() {
        return grado;
    }

    public void setGrado(String grado) {
        this.grado = grado;
    }
}
