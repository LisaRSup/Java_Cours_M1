package com.supdevinci.rebelalliancemissionplanner.client;

import java.util.List;

// Un vaisseau tel que SWAPI le renvoie : des String, converties ensuite. Les autres champs sont ignorés.
record StarshipDTO(String name, String passengers, List<String> pilots, String url) {
}
