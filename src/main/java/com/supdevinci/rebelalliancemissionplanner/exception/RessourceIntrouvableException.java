package com.supdevinci.rebelalliancemissionplanner.exception;

import java.util.NoSuchElementException;

// La ressource demandée dans l'URL n'existe pas => 404
public class RessourceIntrouvableException extends NoSuchElementException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
