#!/usr/bin/env bash
# PostToolUse: after an edit under animation/ or render/, compile both packages
# for Java 8, the target tools/test.py and tools/build.py use. It compiles the checkout
# the edited file is in, which may be a worktree and not the project the session runs in.
# These packages have no Android dependency, so this works without ANDROID_HOME. Exit 2
# shows the compiler errors to Claude.
# On Windows python3 can be the Microsoft Store stub, which only fails; python is the real one there.
python=python3
"$python" -c '' </dev/null >/dev/null 2>&1 || python=python
# The path goes out as UTF-8 bytes: print would write Windows' code page, and a path with an umlaut would name no folder.
file=$("$python" -c 'import json, sys; sys.stdout.buffer.write(json.load(sys.stdin.buffer).get("tool_input", {}).get("file_path", "").replace("\\", "/").encode())')
code=src/io/github/thomasschulze/casita
case "$file" in
  */$code/animation/*.java|*/$code/render/*.java) ;;
  *) exit 0 ;;
esac
base="${file%/$code/*}/$code"
# JAVA_HOME first, then the PATH, then the JDK that Android Studio brings on Windows.
javac=javac
studio="${PROGRAMFILES:-}/Android/Android Studio/jbr"
if [ -n "${JAVA_HOME:-}" ]; then
  javac="$JAVA_HOME/bin/javac"
elif ! command -v javac >/dev/null && [ -x "$studio/bin/javac" ]; then
  javac="$studio/bin/javac"
fi
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
# javac reads the sources from a file, one quoted path a line: on the command line a deep checkout passes Windows'
# limit. The paths are relative to $base, so a Windows javac reads them without Git Bash converting them. The file is
# UTF-8, which javac's JVM takes by default only from JDK 18 on.
if ! cd "$base" 2>/dev/null; then
  echo "compile-pure-java.sh could not enter $base, so nothing was compiled. Check the edited file's path." >&2
  exit 2
fi
find animation render -name '*.java' | sed 's/.*/"&"/' >"$out/sources"
if ! errors=$("$javac" -J-Dfile.encoding=UTF-8 -Xlint:-options -encoding UTF-8 --release 8 -d "$out" "@$out/sources" 2>&1); then
  printf 'Java 8 compile of animation/ and render/ failed:\n%s\n' "$errors" >&2
  exit 2
fi
