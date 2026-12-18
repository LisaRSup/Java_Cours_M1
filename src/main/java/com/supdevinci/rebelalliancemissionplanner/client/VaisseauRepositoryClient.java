package com.supdevinci.rebelalliancemissionplanner.client;

import com.supdevinci.rebelalliancemissionplanner.exception.CatalogueIndisponibleException;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

// Vaisseaux lus depuis SWAPI, actif si "catalogue.source: api".
@Repository
@ConditionalOnProperty(name = "catalogue.source", havingValue = "api")
public class VaisseauRepositoryClient implements VaisseauRepository {

    private final RestClient client;

    public VaisseauRepositoryClient(RestClient.Builder builder, @Value("${catalogue.url}") String url) {
        this.client = builder.baseUrl(url).build();
    }

    // La première page suffit (consigne du TP)
    @Override
    public List<Vaisseau> findAll() {
        PageStarshipsDTO page;
        try {
            page = client.get().uri("/starships/")
                    .retrieve()
                    .body(PageStarshipsDTO.class);
        } catch (RestClientException e) {
            throw new CatalogueIndisponibleException("Le catalogue des vaisseaux est indisponible.", e);
        }
        if (page == null || page.results() == null) {
            throw new CatalogueIndisponibleException("Réponse de SWAPI inattendue.", null);
        }
        return page.results().stream().map(VaisseauRepositoryClient::convertir).toList();
    }

    // Cherche dans la même première page : un vaisseau listé est toujours trouvable, et inversement
    @Override
    public Optional<Vaisseau> findById(int id) {
        return findAll().stream().filter(v -> v.id() == id).findFirst();
    }

    // Transforme un vaisseau reçu de SWAPI (StarshipDTO) en vaisseau de notre application (Vaisseau)
    private static Vaisseau convertir(StarshipDTO dto) {
        int id = idDepuisUrl(dto.url());
        String nom = dto.name();
        int capacitePassagers = capacite(dto.passengers());

        // SWAPI donne les pilotes sous forme d'URL : on garde seulement leur identifiant
        Set<Integer> piloteIds = new HashSet<>();
        if (dto.pilots() != null) {
            for (String urlPilote : dto.pilots()) {
                piloteIds.add(idDepuisUrl(urlPilote));
            }
        }

        return new Vaisseau(id, nom, capacitePassagers, piloteIds);
    }

    private static int idDepuisUrl(String url) {
        String[] segments = url.split("/");
        return Integer.parseInt(segments[segments.length - 1]);
    }

    private static int capacite(String passagers) {
        if (passagers == null) {
            return 0;
        }
        String chiffres = passagers.replace(",", "");
        return chiffres.matches("\\d{1,9}") ? Integer.parseInt(chiffres) : 0;
    }
}
