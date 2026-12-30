# solve-service

Service Java (Spring Boot) qui gère les sessions et les temps de CubeTimer,
importe et exporte les fichiers csTimer, et délègue le calcul des
statistiques au `stats-service`.

## Endpoints

| Méthode | Chemin | Description |
|---|---|---|
| `GET` | `/health` | Sonde de vie |
| `GET` | `/sessions` | Liste des sessions |
| `POST` | `/sessions` | Crée une session `{"name": "..."}` |
| `DELETE` | `/sessions/{id}` | Supprime une session et ses temps |
| `GET` | `/sessions/{id}/solves` | Temps d'une session (ordre chronologique) |
| `POST` | `/sessions/{id}/solves` | Ajoute un temps |
| `PATCH` | `/solves/{id}` | Change la pénalité `{"penalty": "OK" \| "+2" \| "DNF"}` |
| `DELETE` | `/solves/{id}` | Supprime un temps |

Exemple d'ajout de temps :

```bash
curl -X POST http://localhost:8080/sessions/1/solves \
  -H "Content-Type: application/json" \
  -d '{"timeMs": 12345, "penalty": "OK", "event": "333", "scramble": "R U R'"'"' U'"'"'"}'
```

## Développement local

Prérequis : JDK 17 ou supérieur.

```bash
./gradlew bootRun          # démarre sur http://localhost:8080 (base H2 en mémoire)
./gradlew test             # tests JUnit
./gradlew checkstyleMain checkstyleTest
```

Sous Windows : `gradlew.bat` au lieu de `./gradlew`.