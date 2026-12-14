# Architecture de CubeTimer

## Vue d'ensemble

```mermaid
flowchart LR
    U[Navigateur] -->|HTTP| GW[Istio Ingress Gateway]
    GW -->|/| FE[frontend<br/>React + nginx]
    GW -->|/api/scramble| SC[scramble-service<br/>Python FastAPI]
    GW -->|/api/sessions, /api/solves,<br/>/api/import, /api/export| SO[solve-service<br/>Java Spring Boot]
    SO -->|POST /stats<br/>puis gRPC| ST[stats-service<br/>Python FastAPI]
    SO -->|JDBC| DB[(PostgreSQL)]
```

## Services

| Service | Technologie | Port conteneur | Appelé par | Appelle |
|---|---|---:|---|---|
| `frontend` | React, Vite, nginx (non root) | 8080 | Gateway | — (le navigateur appelle `/api/*`) |
| `scramble-service` | Python 3.12, FastAPI | 8001 | Gateway | — |
| `solve-service` | Java 17, Spring Boot 3, Gradle | 8080 | Gateway | `stats-service`, `postgres` |
| `stats-service` | Python 3.12, FastAPI | 8000 (gRPC : 50051) | `solve-service` | — |
| `postgres` | PostgreSQL 16 | 5432 | `solve-service` | — |

## Flux principaux

### Calcul des statistiques d'une session
1. Le front appelle `GET /api/sessions/{id}/stats`.
2. La gateway route vers `solve-service`.
3. `solve-service` lit les temps de la session dans PostgreSQL.
4. `solve-service` envoie la liste des temps à `stats-service` (`POST /stats`).
5. `stats-service` renvoie `best`, `mean`, `ao5`, `ao12`.

### Import d'un export csTimer
1. Le front envoie le fichier à `POST /api/import/cstimer`.
2. `solve-service` lit chaque clé `sessionN` et les noms dans
   `properties.sessionData`, convertit chaque solve
   `[[pénalité, temps_ms], mélange, commentaire, timestamp]`
   (pénalité : `0` = OK, `2000` = +2, `-1` = DNF) et enregistre le tout.

## Configuration entre services

Les URL des dépendances sont injectées par variables d'environnement. Le
même nom DNS fonctionne dans Docker Compose et dans Kubernetes.

| Variable | Service | Valeur par défaut |
|---|---|---|
| `STATS_SERVICE_URL` | solve-service | `http://stats-service:8000` |
| `STATS_SERVICE_CONNECT_TIMEOUT` | solve-service | `2s` |
| `STATS_SERVICE_READ_TIMEOUT` | solve-service | `3s` |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | solve-service | `postgres` / `5432` / `cubetimer` |
| `DB_USER` / `DB_PASSWORD` | solve-service | fournis par un Secret |

## Règles de statistiques (WCA)

- **ao5 / ao12** : on retire les 5 % meilleurs et pires temps (1 de chaque
  côté pour ao5 et ao12), puis on fait la moyenne du reste.
- Un **+2** ajoute 2 000 ms au temps.
- Un **DNF** compte comme le pire temps. S'il y a plus d'un DNF dans la
  fenêtre, la moyenne est DNF.
- Moins de 5 (ou 12) temps : la moyenne n'est pas calculée.

## Choix techniques

| Choix | Raison |
|---|---|
| Monorepo `apps/` | Même organisation que le dépôt de référence `charroux/rental` |
| Java + Python | Polyglotte comme le dépôt de référence ; Python adapté au calcul statistique |
| Istio | Gateway, mTLS et politiques d'autorisation dans un seul outil |
| PostgreSQL + Flyway | Base relationnelle et schéma versionné |
| H2 pour les tests | Base en mémoire sans Kubernetes, comme demandé par le sujet |
