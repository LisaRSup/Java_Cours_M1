package com.supdevinci.rebelalliancemissionplanner.client;

import java.util.List;

// Enveloppe d'une page SWAPI : { "count": ..., "next": ..., "results": [ ... ] }
record PageStarshipsDTO(List<StarshipDTO> results) {
}
