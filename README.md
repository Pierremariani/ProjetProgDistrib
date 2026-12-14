# CubeTimer

CubeTimer est un timer de speedcubing en microservices, **inspiré de
[csTimer](https://cstimer.net)** et **compatible avec ses fichiers d'export** :
on peut importer son historique csTimer, le consulter, le compléter, puis le
réexporter vers csTimer.

> Projet indépendant réalisé dans le cadre du Master 1 MLSD — Université Paris Cité.
> Il ne réutilise ni le code ni l'identité visuelle de csTimer (licence GPLv3).

## Architecture prévue

| Service | Technologie | Port | Responsabilité |
|---|---|---:|---|
| `solve-service` | Java 17, Spring Boot, Gradle | 8080 | Sessions, temps, import/export csTimer, persistance PostgreSQL |
| `stats-service` | Python 3.12, FastAPI | 8000 | Calcul des statistiques (best, mean, ao5, ao12) |
| `scramble-service` | Python 3.12, FastAPI | 8001 | Génération des mélanges |
| `frontend` | React, Vite, nginx | 8080 | Interface du timer |
| `postgres` | PostgreSQL 16 | 5432 | Base de données |

Le trafic externe entre par une **Istio Ingress Gateway**. `solve-service`
appelle `stats-service` (REST, puis gRPC en bonus).

Détails : [`docs/architecture.md`](docs/architecture.md).

## Organisation du dépôt

```text
apps/                 Services applicatifs (un dossier par service)
infra/                Manifestes Kubernetes, Istio et scripts cloud
docs/                 Architecture, rapport et captures d'écran
scripts/              Commandes portables du projet
tests/                Tests d'intégration entre services
.github/workflows/    Pipelines CI par service et sécurité du dépôt
```

## Feuille de route

| Version | Palier | Contenu |
|---|---|---|
| `v0.1.0` | 10/20 | `stats-service` dockerisé et déployé sur Kubernetes |
| `v0.2.0` | 12/20 | Gateway Istio |
| `v0.3.0` | 14/20 | Trois services reliés |
| `v0.4.0` | 16/20 | PostgreSQL et import/export csTimer |
| `v0.5.0` | — | Front-end |
| `v0.6.0` | 18/20 | Sécurisation du cluster |
| `v0.7.0` | bonus | gRPC entre services |
| `v0.8.0` | 20/20 | Déploiement sur GKE |
| `v1.0.0` | — | Rendu final |

## Contribuer

- `main` est protégée : toute modification passe par une pull request relue.
- Branches : `type/sujet-court` (`feat/stats-service`, `sec/rbac`…).
- Commits : [Conventional Commits](https://www.conventionalcommits.org/fr/)
  — `type(scope): message`.

## Auteurs

- Prénom NOM — Dev A
- Prénom NOM — Dev B