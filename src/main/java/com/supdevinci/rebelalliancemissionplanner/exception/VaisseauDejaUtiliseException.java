package com.supdevinci.rebelalliancemissionplanner.exception;

// Conflit avec une mission existante (R3) => 409
public class VaisseauDejaUtiliseException extends MissionRefuseeException {

    public VaisseauDejaUtiliseException(String message) {
        super(message);
    }
}
