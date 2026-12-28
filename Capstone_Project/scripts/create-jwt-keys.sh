#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
umask 077
mkdir -p keys
if [[ -e keys/private.pem || -e keys/public.pem ]]; then echo "Keys already exist; refusing to replace."; exit 1; fi
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out keys/private.pem
openssl pkey -in keys/private.pem -pubout -out keys/public.pem
echo "Local signing keys created. Keep keys/private.pem private."
