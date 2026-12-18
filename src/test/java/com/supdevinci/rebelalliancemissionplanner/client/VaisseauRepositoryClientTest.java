package com.supdevinci.rebelalliancemissionplanner.client;

import com.supdevinci.rebelalliancemissionplanner.exception.CatalogueIndisponibleException;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

// Aucun appel réseau : MockRestServiceServer joue le rôle de SWAPI
class VaisseauRepositoryClientTest {

    private static final String URL = "https://swapi.test/api/starships/";

    private MockRestServiceServer serveur;
    private VaisseauRepositoryClient repository;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        serveur = MockRestServiceServer.bindTo(builder).build();
        repository = new VaisseauRepositoryClient(builder, "https://swapi.test/api");
    }

    @Test
    void convertitLesValeursDeSwapi() {
        serveur.expect(requestTo(URL)).andRespond(withSuccess("""
                { "count": 2, "next": null, "results": [
                  { "name": "Death Star", "passengers": "843,342", "pilots": [],
                    "url": "https://swapi.dev/api/starships/9/", "model": "DS-1" },
                  { "name": "Sentinel", "passengers": "n/a",
                    "pilots": ["https://swapi.dev/api/people/13/"],
                    "url": "https://swapi.dev/api/starships/5/" } ] }
                """, MediaType.APPLICATION_JSON));

        assertEquals(List.of(
                new Vaisseau(9, "Death Star", 843342, Set.of()),
                new Vaisseau(5, "Sentinel", 0, Set.of(13))), repository.findAll());
    }

    @Test
    void uneErreurDeSwapiDevientUneExceptionMetier() {
        serveur.expect(requestTo(URL)).andRespond(withServerError());

        assertThrows(CatalogueIndisponibleException.class, () -> repository.findAll());
    }

    @Test
    void uneReponseIllisibleDevientUneExceptionMetier() {
        serveur.expect(requestTo(URL)).andRespond(withSuccess("{ pas du json", MediaType.APPLICATION_JSON));

        assertThrows(CatalogueIndisponibleException.class, () -> repository.findById(10));
    }
}
