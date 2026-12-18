package com.supdevinci.rebelalliancemissionplanner.exception;

// Le fichier de stockage ne peut pas être lu ou écrit => 500
public class StockageException extends RuntimeException {

    public StockageException(String message, Throwable cause) {
        super(message, cause);
    }
}
