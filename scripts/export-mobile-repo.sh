#!/usr/bin/env bash
# Builds a clean copy of the two native apps for GitHub (ohiomagician/CreativeMovieStudio-mobile).
# Excludes: .rork/ (Rork project state/history), .env*, Rork-generated Config files (they can contain
# the toolkit secret key), build outputs and caches. Never includes the Supabase service-role key:
# it lives only in this project's server environment, never in tracked source.
set -eu
DEST="${1:?usage: export-mobile-repo.sh <destination-dir>}"
mkdir -p "$DEST"
git ls-files ios android docs rork.json .gitignore | while read -r f; do
  case "$f" in
    */Config.swift|*/Config.kt) echo "skip (generated config): $f" >&2; continue ;;
    */build/*|*/.gradle/*|*/DerivedData/*) continue ;;
  esac
  mkdir -p "$DEST/$(dirname "$f")"
  cp "$f" "$DEST/$f"
done
