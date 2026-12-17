package com.supdevinci.rebelalliancemissionplanner.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// @RestControllerAdvice : dit à Spring que cette classe gère les erreurs de tous les controllers
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Si une RessourceIntrouvableException est levée, Spring appelle cette méthode -> 404
    // ProblemDetail : la réponse d'erreur envoyée au client (un code HTTP + un message)
    @ExceptionHandler(RessourceIntrouvableException.class)
    public ProblemDetail handleRessourceIntrouvable(RessourceIntrouvableException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // Le vaisseau est déjà pris par une autre mission -> 409
    @ExceptionHandler(VaisseauDejaUtiliseException.class)
    public ProblemDetail handleVaisseauDejaUtilise(VaisseauDejaUtiliseException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    // La mission ne respecte pas une règle (équipage, pilote...) -> 422
    @ExceptionHandler(MissionRefuseeException.class)
    public ProblemDetail handleMissionRefusee(MissionRefuseeException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
    }
}
