package com.supdevinci.rebelalliancemissionplanner.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.supdevinci.rebelalliancemissionplanner.exception.RessourceIntrouvableException;

import org.junit.jupiter.api.Test;

import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepositoryInMemory;

class PersonnageServiceTest {

    private final PersonnageService service = new PersonnageService(new PersonnageRepositoryInMemory());

    // findAll retourne toutes les données du repository
    @Test
    void findAll() {
        assertEquals(9, service.findAll().size());
    }

    // Un id existant retourne le bon élément
    @Test
    void findByIdExistant() {
        assertEquals("Luke Skywalker", service.findById(1).nom());
    }

    // Un id inconnu lève une RessourceIntrouvableException
    @Test
    void findByIdInconnu() {
        assertThrows(RessourceIntrouvableException.class, () -> service.findById(999));
    }

    // Un id négatif lève une RessourceIntrouvableException
    @Test
    void findByIdNegatif() {
        assertThrows(RessourceIntrouvableException.class, () -> service.findById(-1));
    }
}
