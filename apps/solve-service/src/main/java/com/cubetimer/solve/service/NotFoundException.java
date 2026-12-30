package com.cubetimer.solve.service;

/**
 * Ressource introuvable (session ou temps). Traduite en HTTP 404.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
