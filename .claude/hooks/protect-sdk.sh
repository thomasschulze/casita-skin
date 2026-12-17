#!/usr/bin/env bash
# PreToolUse: sdk/ is a byte-for-byte copy of Kiosk Satellite's plugin SDK
# (checked by tools/check-sdk.py). Block edits; exit 2 tells Claude why.
file=$(python3 -c 'import json, sys; print(json.load(sys.stdin).get("tool_input", {}).get("file_path", ""))')
root="${CLAUDE_PROJECT_DIR:-$(pwd)}"
case "$file" in
  "$root"/sdk/*|sdk/*)
    echo "sdk/ is vendored from Kiosk Satellite and must match it byte for byte (tools/check-sdk.py). Change the SDK upstream, not here." >&2
    exit 2 ;;
esac
exit 0
