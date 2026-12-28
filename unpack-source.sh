#!/usr/bin/env bash
# Reconstruct the verified source from the repository's checkpoint.
# This script never pushes, changes GitHub permissions, or overwrites local files.
set -euo pipefail
cd "$(dirname "$0")"
archive=Employee-Management-and-Payroll-Checkpoint-04.zip
expected=5cf8bf469900ab058c0ea84701be027cac7a2765c2a0506aadb7130a0f5e71f3
if command -v sha256sum >/dev/null; then
  actual=$(sha256sum "$archive" | awk '{print $1}')
elif command -v shasum >/dev/null; then
  actual=$(shasum -a 256 "$archive" | awk '{print $1}')
else
  echo 'Install sha256sum or shasum first.' >&2; exit 1
fi
[[ "$actual" == "$expected" ]] || { echo 'Checkpoint checksum mismatch.' >&2; exit 1; }
if [[ -f backend/pom.xml ]]; then
  echo 'Source already exists. Nothing overwritten.'; exit 0
fi
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
unzip -q "$archive" -d "$tmp"
source="$tmp/Employee-Management-and-Payroll-System"
test -f "$source/backend/pom.xml"
test -f "$source/infrastructure/mysql/init.sql"
cp -an "$source/." .
echo 'Source, MySQL initialization, and all service configurations extracted.'
echo 'See README.md for environment setup and startup commands.'
