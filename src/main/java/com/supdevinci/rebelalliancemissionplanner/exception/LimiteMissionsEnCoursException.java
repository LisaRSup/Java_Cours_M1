package com.supdevinci.rebelalliancemissionplanner.exception;

// Le nombre maximum de missions en cours est atteint => 409
public class LimiteMissionsEnCoursException extends MissionRefuseeException {

    public LimiteMissionsEnCoursException(String message) {
        super(message);
    }
}
