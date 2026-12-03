#!/bin/sh
# Lightweight Maven launcher for this project; downloads the pinned Maven distribution.
set -eu
cd "$(dirname "$0")"
url=$(sed -n 's/^distributionUrl=//p' .mvn/wrapper/maven-wrapper.properties | tr -d '\r')
name=$(basename "$url" -bin.zip)
cache="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists/$name"
case "$(uname -s)" in
  MINGW*|MSYS*|CYGWIN*) exec env MSYS2_ARG_CONV_EXCL="*" cmd.exe /c mvnw.cmd "$@" ;;
esac
if [ ! -x "$cache/bin/mvn" ]; then
  tmp=$(mktemp -d)
  trap 'rm -rf "$tmp"' EXIT HUP INT TERM
  curl -fLsS "$url" -o "$tmp/maven.zip"
  unzip -q "$tmp/maven.zip" -d "$tmp"
  mkdir -p "$(dirname "$cache")"
  mv "$tmp/$name" "$cache"
fi
exec "$cache/bin/mvn" "$@"
