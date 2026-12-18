package com.supdevinci.rebelalliancemissionplanner.exception;

// Le catalogue externe (SWAPI) ne répond pas ou répond mal => 503
public class CatalogueIndisponibleException extends RuntimeException {

    public CatalogueIndisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
