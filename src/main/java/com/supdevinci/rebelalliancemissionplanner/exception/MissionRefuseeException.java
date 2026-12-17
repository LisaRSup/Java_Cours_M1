package com.supdevinci.rebelalliancemissionplanner.exception;

// La requête est bien formée mais viole une règle métier => 422
public class MissionRefuseeException extends IllegalArgumentException {

    public MissionRefuseeException(String message) {
        super(message);
    }
}
