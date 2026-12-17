#!/usr/bin/env bash
# PreToolUse: sdk/ is a byte-for-byte copy of Kiosk Satellite's plugin SDK
# (checked by tools/check-sdk.py). Block edits; exit 2 tells Claude why.
# The path is resolved first, so ./sdk/..., ../ detours and symlinks into sdk/ are caught as well.
# Fails closed: if the path cannot be worked out, the edit is blocked too.
root="${CLAUDE_PROJECT_DIR:-$(pwd)}"
inside=$(ROOT="$root" python3 -c '
import json, os, sys
tool_input = json.load(sys.stdin).get("tool_input", {})
path = tool_input.get("file_path") or tool_input.get("notebook_path") or ""
root = os.environ["ROOT"]
sdk = os.path.realpath(os.path.join(root, "sdk"))
target = os.path.realpath(os.path.join(root, path)) if path else ""
print("yes" if target == sdk or target.startswith(sdk + os.sep) else "no")
' 2>/dev/null)
case "$inside" in
  no) exit 0 ;;
  yes)
    echo "sdk/ is vendored from Kiosk Satellite and must match it byte for byte (tools/check-sdk.py). Change the SDK upstream, not here." >&2
    exit 2 ;;
  *)
    echo "protect-sdk.sh could not tell whether this edit touches sdk/, so it is blocked. Check the hook's input and python3." >&2
    exit 2 ;;
esac
