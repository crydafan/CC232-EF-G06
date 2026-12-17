#!/usr/bin/env bash

set -euo pipefail

rm -rf out/main
mkdir -p out/main
sources=()
while IFS= read -r f; do
  sources+=("$f")
done < <(find src/main/java -name '*.java')
javac --release 17 -d out/main "${sources[@]}"
java -Xmx512m -cp out/main edu.cc232.g06.cli.Main benchmark --out "${1:-results/raw}"
