package com.portalink.auth.dto;

/** Respuesta de un inicio de sesion exitoso. */
public record LoginResponse(String token, String rol, String nombre) {
}
