#!/usr/bin/env bash
# Remplace le marqueur DOCKERHUB_USER par ton identifiant Docker Hub
# dans tous les manifestes Kubernetes.
#
# Usage : ./scripts/set-dockerhub-user.sh monpseudo
set -euo pipefail

if [ $# -ne 1 ]; then
  echo "Usage : $0 <identifiant-docker-hub>" >&2
  exit 1
fi

user="$1"
root="$(cd "$(dirname "$0")/.." && pwd)"

grep -rl "DOCKERHUB_USER" "$root/infra" | while read -r file; do
  sed -i.bak "s#DOCKERHUB_USER#${user}#g" "$file" && rm -f "$file.bak"
  echo "mis à jour : ${file#"$root"/}"
done