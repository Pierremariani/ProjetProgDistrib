package com.cubetimer.solve.stats;

/**
 * Le stats-service n'a pas répondu correctement (panne, timeout, réponse invalide).
 * Traduite en HTTP 503.
 */
public class StatsServiceUnavailableException extends RuntimeException {

    public StatsServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
