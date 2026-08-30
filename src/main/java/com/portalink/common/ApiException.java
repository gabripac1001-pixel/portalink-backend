package com.portalink.common;

import org.springframework.http.HttpStatus;

/**
 * Excepcion de negocio con un codigo HTTP y un mensaje pensado para mostrarse
 * directamente al usuario final.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
