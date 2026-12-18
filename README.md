# Rebel Alliance Mission Planner · Starter

## Groupe : Lisa ROSELIER et Alexandre GOURAUD

Point de départ du TP du module M1. L'énoncé est fourni à part (TP jour 1, 2 et 3).

## Technologies

- Java 25
- Spring Boot 4.2
- Maven (wrapper fourni)

## Lancer

Depuis IntelliJ IDEA (classe `RebelAllianceMissionPlannerApplication`), ou en ligne de commande :

```bash
mvnw.cmd spring-boot:run
mvnw.cmd clean test
```

## Ce que le starter fournit

Le **catalogue écrit en dur** du jour 1, réparti selon les couches vues en cours :

| Type (`model`) | Contrat (`repository`) | Implémentation en dur (`repository`) |
|---|---|---|
| `Vaisseau` (id, nom, capacité de passagers) | `VaisseauRepository` | `VaisseauRepositoryInMemory` |
| `Planete` (id, nom) | `PlaneteRepository` | `PlaneteRepositoryInMemory` |
| `Personnage` (id, nom) | `PersonnageRepository` | `PersonnageRepositoryInMemory` |

Les identifiants sont ceux de [SWAPI](https://swapi.dev). Les implémentations sont des beans Spring (`@Repository`) : il suffit de demander le contrat dans un constructeur.

> Les noms des classes, des attributs, des méthodes et des packages **ne sont pas imposés** : renommez, déplacez, complétez librement.

Tout le reste (missions, règles métier, API, persistance, client SWAPI) est à écrire.

## Routes API

Voici l'ensemble des routes API réalisées :

- Les routes missions pour consulter, chercher par id, créer de nouvelles missions et faire avancer leur statut

```bash
GET /api/missions
GET /api/missions/{id}
POST /api/missions
PATCH /api/missions/{id}
```

- Les routes planètes pour consulter et chercher par id

```bash
GET /api/planetes
GET /api/planetes/{id}
```

- Les routes vaisseaux pour consulter et chercher par id

```bash
GET /api/vaisseaux
GET /api/vaisseaux/{id}
```

- Les routes personnages pour consulter et chercher par id

```bash
GET /api/personnages
GET /api/personnages/{id}
```

### Forme des requêtes et des réponses

- `POST /api/missions` : le corps de la requête ne contient que les identifiants (tous obligatoires et positifs, l'équipage ne peut pas être vide). Réponse `201 Created` avec l'en-tête `Location: /api/missions/{id}`

```json
{
  "nom": "Évacuation de Hoth",
  "planeteId": 4,
  "vaisseauId": 10,
  "equipageIds": [13, 14]
}
```

- `GET /api/missions` et `GET /api/missions/{id}` : une mission est renvoyée sous cette forme (l'id est un UUID). `GET /api/missions` renvoie une liste de missions

```json
{
  "id": "3f2b8c1e-5a7d-4c9e-8b1a-2d6f0e9c4a7b",
  "nom": "Évacuation de Hoth",
  "planeteCible": { "id": 4, "nom": "Hoth" },
  "vaisseau": { "id": 10, "nom": "Millennium Falcon", "capacitePassagers": 6 },
  "equipage": [
    { "id": 13, "nom": "Chewbacca" },
    { "id": 14, "nom": "Han Solo" }
  ],
  "statutEnum": "PLANIFIEE"
}
```

- `PATCH /api/missions/{id}` : pas de corps de requête, la mission passe à l'étape suivante (`PLANIFIEE` → `EN_COURS` → `TERMINEE`) et est renvoyée sous la même forme que ci-dessus

- `GET /api/planetes/{id}` et `GET /api/personnages/{id}`

```json
{ "id": 1, "nom": "Luke Skywalker" }
```

- `GET /api/vaisseaux/{id}`

```json
{ "id": 10, "nom": "Millennium Falcon", "capacitePassagers": 6, "piloteIds": [13, 14, 25, 31] }
```

- Les routes de liste (`GET /api/planetes`, `GET /api/vaisseaux`, `GET /api/personnages`) renvoient une liste de ces objets

### Forme des erreurs

Les erreurs sont renvoyées au format `ProblemDetail` (`application/problem+json`) :

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Mission introuvable : 3f2b8c1e-5a7d-4c9e-8b1a-2d6f0e9c4a7b",
  "instance": "/api/missions/3f2b8c1e-5a7d-4c9e-8b1a-2d6f0e9c4a7b"
}
```

| Code | Cas |
|---|---|
| `400` | Corps de requête invalide (JSON mal formé, champ manquant) |
| `404` | Mission, planète, vaisseau ou personnage introuvable |
| `409` | Vaisseau déjà utilisé, mission déjà terminée, limite de missions en cours atteinte |
| `422` | Mission refusée (règle métier non respectée, ex : équipage de mauvaise taille) |
| `503` | Catalogue SWAPI indisponible |
| `500` | Erreur interne |
