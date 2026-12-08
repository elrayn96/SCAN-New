#!/usr/bin/env bash
set -u
scratch="$(mktemp -d)"
trap 'rm -rf -- "$scratch"' EXIT

probe() {
    local label="$1" url="$2" transport=0
    shift 2
    rm -f -- "$scratch/body" "$scratch/headers"
    curl -sSL --max-time 20 --max-filesize 4096 \
        -H 'Range: bytes=0-15' -H 'Accept-Encoding: identity' "$@" \
        -D "$scratch/headers" -o "$scratch/body" "$url" || transport=$?
    printf '%s curl_exit=%s\n' "$label" "$transport"
    if [[ -e "$scratch/headers" ]]; then
        awk 'tolower($0) ~ /^(http\/|content-range:|accept-ranges:|content-length:)/' "$scratch/headers"
    fi
    if [[ -e "$scratch/body" ]]; then
        printf 'body_bytes=%s\n' "$(wc -c < "$scratch/body")"
    fi
}

probe browser_url 'https://github.com/jqlang/jq/releases/download/jq-1.7.1/jq-linux-amd64'
probe api_asset 'https://api.github.com/repos/jqlang/jq/releases/assets/140520984' \
    -H 'Accept: application/octet-stream'
