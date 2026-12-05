#!/bin/bash
# Builds both images, loads them into a local kind cluster, and deploys the stack.
set -e
cd "$(dirname "$0")/.."

if ! kind get clusters 2>/dev/null | grep -qx eligibility; then
  kind create cluster --config infra/kind/cluster.yaml
fi

docker build -t eligibility-service:0.1.0 eligibility-service
docker build -t eligibility-web:0.1.0 web
kind load docker-image eligibility-service:0.1.0 eligibility-web:0.1.0 --name eligibility

kubectl apply -f infra/k8s/
# Images use a fixed tag, so restart to pick up a rebuilt image on re-deploys
kubectl -n eligibility rollout restart deploy/eligibility-service deploy/web

for d in postgres kafka eligibility-service web; do
  kubectl -n eligibility rollout status deploy/$d --timeout=5m
done

echo
echo "Ready: http://localhost:8081"
