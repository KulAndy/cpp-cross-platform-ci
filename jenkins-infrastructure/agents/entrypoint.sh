#!/bin/sh

set -eu

SSH_DIR="/home/jenkins/.ssh"
PUBLIC_KEY="/run/keys/agent_key.pub"

if [ ! -f "$PUBLIC_KEY" ]; then
    echo "ERROR: SSH public key not found: $PUBLIC_KEY"
    exit 1
fi

mkdir -p "$SSH_DIR"
mkdir -p /home/jenkins/agent
mkdir -p /run/sshd

cp "$PUBLIC_KEY" "$SSH_DIR/authorized_keys"

chown -R jenkins:jenkins /home/jenkins

chmod 700 "$SSH_DIR"
chmod 600 "$SSH_DIR/authorized_keys"

ssh-keygen -A

echo "Starting SSH server..."

exec /usr/sbin/sshd -D -e \
    -o PasswordAuthentication=no \
    -o KbdInteractiveAuthentication=no \
    -o PubkeyAuthentication=yes \
    -o PermitRootLogin=no \
    -o AllowUsers=jenkins \
    -o AuthorizedKeysFile=.ssh/authorized_keys
