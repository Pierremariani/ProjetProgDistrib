# Infrastructure

Manifestes Kubernetes de CubeTimer, appliqués sur un cluster Minikube local.

## Prérequis

- Docker
- [Minikube](https://minikube.sigs.k8s.io/docs/start/)
- `kubectl`

## Démarrer le cluster

```bash
minikube start --cpus=4 --memory=8192
```

## Préparer les manifestes

Les images sont référencées sous la forme `docker.io/DOCKERHUB_USER/...`.
Remplace le marqueur une fois pour toutes par ton identifiant Docker Hub :

```bash
./scripts/set-dockerhub-user.sh monpseudo
```

## Construire et publier l'image du stats-service

```bash
docker build -t monpseudo/cubetimer-stats:0.1.0 apps/stats-service
docker push monpseudo/cubetimer-stats:0.1.0
```

## Déployer

```bash
kubectl apply -f infra/k8s/00-namespace.yaml
kubectl apply -f infra/k8s/stats-service.yaml
kubectl get pods,svc -n cubetimer
```

## Tester

```bash
kubectl port-forward -n cubetimer svc/stats-service 8000:8000
```

Dans un autre terminal :

```bash
curl http://localhost:8000/health
curl -X POST http://localhost:8000/stats \
  -H "Content-Type: application/json" \
  -d '{"solves":[{"time_ms":12000},{"time_ms":11000},{"time_ms":10000},{"time_ms":9000},{"time_ms":13000}]}'
```

## Nettoyer

```bash
kubectl delete namespace cubetimer
```