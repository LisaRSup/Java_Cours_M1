package com.supdevinci.rebelalliancemissionplanner.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// @RestControllerAdvice : dit à Spring que cette classe gère les erreurs de tous les controllers
@RestControllerAdvice
// ResponseEntityExceptionHandler : gère les erreurs de Spring (JSON invalide, mauvaise méthode...) avec le bon code
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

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

    // La mission est déjà terminée (R5) -> 409
    @ExceptionHandler(MissionDejaTermineeException.class)
    public ProblemDetail handleMissionDejaTerminee(MissionDejaTermineeException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    // Trop de missions en cours en même temps -> 409
    @ExceptionHandler(LimiteMissionsEnCoursException.class)
    public ProblemDetail handleLimiteMissionsEnCours(LimiteMissionsEnCoursException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    // La mission ne respecte pas une règle (équipage, pilote...) -> 422
    @ExceptionHandler(MissionRefuseeException.class)
    public ProblemDetail handleMissionRefusee(MissionRefuseeException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
    }

    // SWAPI ne répond pas ou répond mal -> 503. La cause va dans les logs
    @ExceptionHandler(CatalogueIndisponibleException.class)
    public ProblemDetail handleCatalogueIndisponible(CatalogueIndisponibleException ex) {
        LOG.error("Catalogue indisponible", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
    }

    // Erreur imprévue -> 500. Le détail va dans les logs, le client ne voit ni trace ni nom de classe
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleErreurImprevue(Exception ex) {
        LOG.error("Erreur imprévue", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne est survenue.");
    }
}
