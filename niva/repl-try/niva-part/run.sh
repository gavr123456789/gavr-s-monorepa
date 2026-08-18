#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
rm -f .niva_clj/main.clj
java -jar main.jar build main.niva --backend clojure --debug
test -f .niva_clj/main.clj

runtime="${1:-bb}"
case "$runtime" in
  bb)
    exec bb -cp .niva_clj -m main
    ;;
  clojure)
    exec clojure -Sdeps '{:paths [".niva_clj"]}' -M -m main
    ;;
  *)
    echo "Usage: ./run.sh [bb|clojure]" >&2
    exit 2
    ;;
esac
