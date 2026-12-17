#!/usr/bin/env bash
# PostToolUse: after an edit under animation/ or render/, compile both packages
# for Java 8, the target tools/test.py and tools/build.py use. These packages have
# no Android dependency, so this works without ANDROID_HOME. Exit 2 shows the
# compiler errors to Claude.
file=$(python3 -c 'import json, sys; print(json.load(sys.stdin).get("tool_input", {}).get("file_path", ""))')
case "$file" in
  */src/io/github/thomasschulze/nabucasa/animation/*.java|*/src/io/github/thomasschulze/nabucasa/render/*.java) ;;
  *) exit 0 ;;
esac
base="${CLAUDE_PROJECT_DIR:-$(pwd)}/src/io/github/thomasschulze/nabucasa"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
if ! errors=$(find "$base/animation" "$base/render" -name '*.java' -print0 \
    | xargs -0 javac -Xlint:-options -encoding UTF-8 --release 8 -d "$out" 2>&1); then
  printf 'Java 8 compile of animation/ and render/ failed:\n%s\n' "$errors" >&2
  exit 2
fi
