package com.supdevinci.rebelalliancemissionplanner.exception;

// La mission est terminée, son statut ne peut plus changer (R5) => 409
public class MissionDejaTermineeException extends MissionRefuseeException {

    public MissionDejaTermineeException(String message) {
        super(message);
    }
}
