#!/usr/bin/env bash

set -euo pipefail

cd "$(dirname "$0")"

echo "======================================"
echo " C++ Cross Platform Jenkins Lab"
echo "======================================"

if [ ! -f .env ]; then
    echo "ERROR: .env does not exist."
    echo "Create it using: cp .env.example .env"
    exit 1
fi

mkdir -p ssh

if [ ! -f ssh/agent_key ]; then
    echo "Generating SSH key pair..."

    ssh-keygen \
        -t ed25519 \
        -N "" \
        -f ssh/agent_key \
        -C "jenkins-agent-key"
fi

chmod 600 ssh/agent_key
chmod 644 ssh/agent_key.pub

echo "Building and starting Jenkins infrastructure..."

docker compose up -d --build

echo
echo "Waiting for containers..."

sleep 10

docker compose ps

echo
echo "Jenkins URL: http://localhost:8080"
echo
echo "Check logs using:"
echo "docker compose logs -f jenkins"
