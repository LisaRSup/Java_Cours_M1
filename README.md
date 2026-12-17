# Rebel Alliance Mission Planner · Starter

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

Voici l'ensemble des routes API réalisé :

- Les routes missions pour consulter, chercher par id, et créer de nouvelles missions

```bash
GET /api/missions
GET /api/missions/{id}
POST /api/missions
```

- Les routes planètes pour consulter, chercher par id, et créer de nouvelles missions

```bash
GET /api/planetes
GET /api/planetes/{id}
```

- Les routes vaisseaux pour consulter, chercher par id, et créer de nouvelles missions

```bash
GET /api/vaisseaux
GET /api/vaisseaux/{id}
```