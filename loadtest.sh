#!/usr/bin/env bash
set -euo pipefail
id="${1:?Usage: ./loadtest.sh BOOK_ID REQUESTS}"
n="${2:-50}"
dir=$(mktemp -d)
trap 'rm -rf "$dir"' EXIT
export id dir
seq 0 $((n-1)) | xargs -P 20 -I '{}' bash -c '
ports=(8081 8083 8084)
i="$1"; port="${ports[$((i%3))]}"
curl -sS -o "$dir/$i.json" -w "%{http_code}\n" -X POST "http://localhost:$port/api/books/$id/borrow" > "$dir/$i.status"
' _ '{}'
cat "$dir"/*.status | sort | uniq -c
curl -fsS "http://localhost:8081/api/books/$id"; echo