### Questions de conception

## TP 1

Répondez dans un fichier `NOTES.md` à la racine du dépôt (3 à 6 lignes par question).

1. Où vit chaque règle ? R2 ne concerne qu'une mission ; R3 dépend de **toutes** les missions. Cela change-t-il l'endroit où on la vérifie ?

- Où vit chaque règle :
  - le nom obligatoire de la mission : dans le constructeur du record `Mission` ;
  - l'existence de la planète, du vaisseau et des personnages : dans `MissionService.creerMission`, à partir des repositories ;
  - R2 (taille de l'équipage = pilote + `capacitePassagers` du vaisseau) : dans `MissionService.creerMission` ;
  - R3 (un vaisseau ne peut pas être engagé dans deux missions) : dans `MissionService.creerMission`, qui délègue la recherche au repository (`MissionRepository.vaisseauDejaUtilise`).
- Oui, la portée d'une règle change l'endroit où on peut la vérifier :
  - R2 ne dépend que des données de la mission elle-même (son vaisseau et son équipage). C'est un invariant de l'objet : elle pourrait vivre dans le constructeur de `Mission`, comme le nom obligatoire.
  - R3 dépend de **toutes** les missions existantes : une `Mission` seule ne peut pas la vérifier. Elle doit rester dans `MissionService`, la seule couche qui a accès au `MissionRepository`.

2. Qui génère l'identifiant d'une mission, et pourquoi à cet endroit ?

- C'est le serveur qui génère l'identifiant, dans `MissionService.creerMission`, avec `UUID.randomUUID()`. Le client ne l'envoie pas : `CreerMissionDTO` ne contient pas d'`id`.
- Côté serveur, le client ne peut pas imposer ou falsifier un identifiant, ni créer un doublon. Un UUID aléatoire est unique en pratique, sans compteur partagé à gérer.
- L'identifiant est créé seulement après la validation de toutes les règles : aucune mission refusée ne reçoit d'identifiant.


# TP 2A

1. votre liste de missions est-elle un tableau JSON nu ou un objet qui la contient ?

- Notre liste de missions est un tableau JSON nu : GET /api/missions renvoie directement une List<MissionDTO>.


2. Que se passerait-il si vous deviez ajouter un total ou une pagination ?

- Pour ajouter un total ou une pagination, il faudrait l'envelopper dans un objet (ex. { "items": [...], "total": 42, "page": 0 }), car un tableau ne peut pas porter de métadonnées. Il faudrait aussi passer le total dans un header HTTP (X-Total-Count).

# TP 2B

1. 409 ou 422 ?
- 409 : la requête est correcte, mais entre en conflit avec l'état actuel (vaisseau déjà pris). Elle pourrait réussir plus tard.
- 422 : la requête est bien formée, mais viole une règle métier (équipage de mauvaise taille). Il faut la corriger.

2. Pourquoi une action « terminer » ?
- Le serveur garde le contrôle du cycle PLANIFIEE → EN_COURS → TERMINEE. Le client ne peut pas sauter une étape ni rouvrir une mission.