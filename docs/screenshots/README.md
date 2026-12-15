# Captures d'écran

Une capture par preuve, rangée par palier. Nommer les fichiers
`NN-description.png` pour garder l'ordre du rapport.

## 10-20 — un service sur Kubernetes
- [ ] `01-docker-build.png` : `docker build` du stats-service
- [ ] `02-docker-push.png` : `docker push` vers Docker Hub
- [ ] `03-dockerhub-repo.png` : la page du dépôt sur Docker Hub
- [ ] `04-kubectl-get.png` : `kubectl get pods,svc -n cubetimer`
- [ ] `05-curl-stats.png` : appel de `POST /stats` via `port-forward`
- [ ] `06-ci-green.png` : CI GitHub Actions verte

## 12-20 — gateway
- [ ] `01-istio-pods.png` : pods en `2/2` (sidecar injecté)
- [ ] `02-curl-gateway.png` : appel via l'IP de l'ingress gateway

## 14-20 — plusieurs services reliés
- [ ] `01-compose-up.png` : `docker compose ps` avec services healthy
- [ ] `02-integration-test.png` : test d'intégration qui passe
- [ ] `03-kiali-graph.png` : graphe Kiali solve → stats
- [ ] `04-curl-session-stats.png` : `GET /api/sessions/{id}/stats`

## 16-20 — base de données
- [ ] `01-postgres-pvc.png` : `kubectl get pvc,statefulset -n cubetimer`
- [ ] `02-import-cstimer.png` : import d'un export csTimer
- [ ] `03-persistence.png` : données présentes après suppression du pod postgres

## front
- [ ] `01-timer.png`, `02-stats.png`, `03-import.png`

## 18-20 — sécurité
- [ ] `01-rbac-can-i.png` : `kubectl auth can-i` refusé
- [ ] `02-mtls-strict.png` : appel refusé depuis un pod sans sidecar
- [ ] `03-authz-denied.png` : appel refusé par une AuthorizationPolicy
- [ ] `04-network-policy.png` : connexion bloquée par une NetworkPolicy
- [ ] `05-trivy.png` : scan d'image
- [ ] `06-kubescape.png` : score Kubescape
- [ ] `07-dockerhub-2fa.png` : 2FA et token d'accès Docker Hub

## 20-20 — cloud
- [ ] `01-gke-cluster.png` : cluster GKE créé
- [ ] `02-gke-pods.png` : pods sur GKE
- [ ] `03-public-url.png` : site accessible via l'IP publique

## Google Labs (un dossier par membre)
- [ ] `google-labs/dev-a/…`
- [ ] `google-labs/dev-b/…`