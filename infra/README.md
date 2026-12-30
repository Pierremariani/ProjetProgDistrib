# Infrastructure

Manifestes Kubernetes de CubeTimer, appliqués sur un cluster Minikube local.

## Prérequis

- Docker
- [Minikube](https://minikube.sigs.k8s.io/docs/start/)
- `kubectl`
- [`istioctl`](https://istio.io/latest/docs/setup/getting-started/#download)

## Démarrer le cluster

```bash
minikube start --cpus=4 --memory=8192
```

## Installer Istio

```bash
istioctl install --set profile=demo -y
kubectl get pods -n istio-system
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
kubectl apply -f infra/k8s/istio/
kubectl get pods,svc -n cubetimer        # chaque pod doit afficher 2/2
```

Si les pods affichent `1/1`, ils ont été créés avant le label
`istio-injection` : `kubectl rollout restart deployment -n cubetimer`.

## Tester via la gateway

Dans un terminal séparé (à laisser ouvert) :

```bash
minikube tunnel
```

Puis :

```bash
export GATEWAY_IP=$(kubectl get svc istio-ingressgateway -n istio-system \
  -o jsonpath='{.status.loadBalancer.ingress[0].ip}')

curl -X POST "http://$GATEWAY_IP/api/stats" \
  -H "Content-Type: application/json" \
  -d '{"solves":[{"time_ms":12000},{"time_ms":11000},{"time_ms":10000},{"time_ms":9000},{"time_ms":13000}]}'
```

## Tester sans gateway

```bash
kubectl port-forward -n cubetimer svc/stats-service 8000:8000
curl http://localhost:8000/health
```

## Nettoyer

```bash
kubectl delete namespace cubetimer
```