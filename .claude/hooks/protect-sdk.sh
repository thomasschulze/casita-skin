#!/usr/bin/env bash
# PreToolUse: sdk/ is a byte-for-byte copy of Kiosk Satellite's plugin SDK
# (checked by tools/check-sdk.py). Block edits; exit 2 tells Claude why.
# It covers the sdk/ of every checkout, a worktree included: a folder sdk beside a tools/check-sdk.py.
# The path is resolved first, so ./sdk/..., ../ detours and symlinks into sdk/ are caught as well.
# Fails closed: if the path is missing or cannot be worked out, the edit is blocked too.
# On Windows python3 can be the Microsoft Store stub, which only fails; python is the real one there.
python=python3
"$python" -c '' </dev/null >/dev/null 2>&1 || python=python
inside=$(PROJECT="${CLAUDE_PROJECT_DIR:-$(pwd)}" "$python" -c '
import json, os, re, sys
from pathlib import Path
call = json.load(sys.stdin.buffer)
path = call["tool_input"].get("file_path") or call["tool_input"]["notebook_path"]
start = call.get("cwd") or os.environ["PROJECT"]  # where a relative path begins
if os.name == "nt":  # Git Bash spells C:/ as /c/
    start, path = (re.sub(r"^/([A-Za-z])(?=/|$)", r"\1:", p) for p in (start, path))
target = Path(os.path.realpath(os.path.join(start, path)))
vendored = any(os.path.normcase(folder.name) == "sdk" and (folder.parent / "tools/check-sdk.py").is_file()
               for folder in (target, *target.parents))
print("yes" if vendored else "no", end="")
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
