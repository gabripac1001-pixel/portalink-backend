#!/bin/sh
# ---------------------------------------------------------------------------
# Wrapper minimo de Maven para Portalink (version shell / git-bash).
# La primera vez descarga Apache Maven desde Maven Central y lo deja en .maven/.
# ---------------------------------------------------------------------------
set -e

DIR="$(cd "$(dirname "$0")" && pwd)"
WRAPPER_DIR="$DIR/.maven"
MVN_VERSION="3.9.9"
MVN_HOME="$WRAPPER_DIR/apache-maven-$MVN_VERSION"
MVN_CMD="$MVN_HOME/bin/mvn"
MVN_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MVN_VERSION/apache-maven-$MVN_VERSION-bin.zip"

if [ ! -x "$MVN_CMD" ]; then
  echo "[portalink] Descargando Apache Maven $MVN_VERSION ..."
  mkdir -p "$WRAPPER_DIR"
  curl -fsSL -o "$WRAPPER_DIR/maven.zip" "$MVN_URL"
  if command -v unzip >/dev/null 2>&1; then
    unzip -q "$WRAPPER_DIR/maven.zip" -d "$WRAPPER_DIR"
  else
    tar -xf "$WRAPPER_DIR/maven.zip" -C "$WRAPPER_DIR"
  fi
  rm -f "$WRAPPER_DIR/maven.zip"
  echo "[portalink] Maven instalado en $MVN_HOME"
fi

if [ -z "${JAVA_HOME:-}" ]; then
  export JAVA_HOME="/c/Program Files/Amazon Corretto/jdk17.0.18_9"
fi

exec "$MVN_CMD" "$@"
