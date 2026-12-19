#!/usr/bin/env bash
# PreToolUse: sdk/ is a byte-for-byte copy of Kiosk Satellite's plugin SDK
# (checked by tools/check-sdk.py). Block edits; exit 2 tells Claude why.
# The path is resolved first, so ./sdk/..., ../ detours and symlinks into sdk/ are caught as well.
# Fails closed: if the path cannot be worked out, the edit is blocked too.
# On Windows python3 can be the Microsoft Store stub, which only fails; python is the real one there.
python=python3
"$python" -c '' </dev/null >/dev/null 2>&1 || python=python
root="${CLAUDE_PROJECT_DIR:-$(pwd)}"
inside=$(ROOT="$root" "$python" -c '
import json, os, re, sys
tool_input = json.load(sys.stdin.buffer).get("tool_input", {})
path = tool_input.get("file_path") or tool_input.get("notebook_path") or ""
root = os.environ["ROOT"]
if os.name == "nt":  # Git Bash spells C:/ as /c/
    root, path = (re.sub(r"^/([A-Za-z])(?=/|$)", r"\1:", p) for p in (root, path))
sdk = os.path.normcase(os.path.realpath(os.path.join(root, "sdk")))
target = os.path.normcase(os.path.realpath(os.path.join(root, path))) if path else ""
print("yes" if target == sdk or target.startswith(sdk + os.sep) else "no", end="")
' 2>/dev/null)
case "$inside" in
  no) exit 0 ;;
  yes)
    echo "sdk/ is vendored from Kiosk Satellite and must match it byte for byte (tools/check-sdk.py). Change the SDK upstream, not here." >&2
    exit 2 ;;
  *)
    echo "protect-sdk.sh could not tell whether this edit touches sdk/, so it is blocked. Check the hook's input and Python." >&2
    exit 2 ;;
esac
